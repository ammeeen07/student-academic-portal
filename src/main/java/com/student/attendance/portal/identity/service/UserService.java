package com.student.attendance.portal.identity.service;

import com.student.attendance.portal.identity.domain.Department;
import com.student.attendance.portal.identity.domain.User;
import com.student.attendance.portal.identity.domain.event.UserCreatedEvent;
import com.student.attendance.portal.identity.domain.event.UserUpdatedEvent;
import com.student.attendance.portal.identity.dto.CreateUserRequest;
import com.student.attendance.portal.identity.dto.UpdateUserRequest;
import com.student.attendance.portal.identity.dto.UserResponse;
import com.student.attendance.portal.identity.repository.DepartmentRepository;
import com.student.attendance.portal.identity.repository.UserRepository;
import com.student.attendance.portal.shared.exception.ConflictException;
import com.student.attendance.portal.shared.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .departmentId(request.getDepartmentId())
                .build();

        user = userRepository.save(user);

        eventPublisher.publishEvent(
                new UserCreatedEvent(user.getId(), user.getName(), user.getRole().name(), user.getDepartmentId())
        );

        return toResponse(user, department.getName());
    }

    @Transactional
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> toResponse(user, null)).toList();
    }

    @Transactional
    public UserResponse userUpdate(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        userRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Email already registered");
                });
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        List<String> changedFields = new ArrayList<>();

        if (!user.getName().equals(request.getName())) {
            changedFields.add("name");
            user.setName(request.getName());
        }

        if (!user.getEmail().equals(request.getEmail())) {
            changedFields.add("email");
            user.setEmail(request.getEmail());
        }

        if (!user.getDepartmentId().equals(request.getDepartmentId())) {
            changedFields.add("departmentId");
            user.setDepartmentId(request.getDepartmentId());
        }

        if (!user.getIsActive().equals(request.getIsActive())) {
            changedFields.add("isActive");
            user.setIsActive(request.getIsActive());
        }

        user = userRepository.save(user);

        if (!changedFields.isEmpty()) {
            eventPublisher.publishEvent(
                    new UserUpdatedEvent(user.getId(), changedFields)
            );
        }

        return toResponse(user, department.getName());
    }

    private UserResponse toResponse(User user, String departmentName) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .departmentName(departmentName)
                .isActive(user.getIsActive())
                .build();

    }
}
