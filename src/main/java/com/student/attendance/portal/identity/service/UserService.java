package com.student.attendance.portal.identity.service;

import com.student.attendance.portal.identity.domain.Department;
import com.student.attendance.portal.identity.domain.User;
import com.student.attendance.portal.identity.domain.event.UserCreatedEvent;
import com.student.attendance.portal.identity.dto.CreateUserRequest;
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

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public UserResponse createUser(CreateUserRequest request){
        if (userRepository.existsByEmail(request.getEmail())){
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
