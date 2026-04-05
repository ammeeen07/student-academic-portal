package com.student.attendance.portal.identity.service;


import com.student.attendance.portal.identity.domain.Department;
import com.student.attendance.portal.identity.domain.event.DepartmentCreatedEvent;
import com.student.attendance.portal.identity.domain.event.DepartmentDeletedEvent;
import com.student.attendance.portal.identity.domain.event.DepartmentUpdatedEvent;
import com.student.attendance.portal.identity.dto.DepartmentRequest;
import com.student.attendance.portal.identity.dto.DepartmentResponse;
import com.student.attendance.portal.identity.repository.DepartmentRepository;
import com.student.attendance.portal.shared.exception.ConflictException;
import com.student.attendance.portal.shared.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public DepartmentResponse createDepartment(@Valid DepartmentRequest request) {
        if (departmentRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Department already exists");
        }

        Department department = Department.builder()
                .name(request.getName())
                .code(request.getCode())
                .build();

        department = departmentRepository.save(department);

        eventPublisher.publishEvent(
                new DepartmentCreatedEvent(
                        department.getId(),
                        department.getName(),
                        department.getCode()));
        return toResponse(department);
    }

    @Transactional
    public List<DepartmentResponse> getAllDepartment() {
        return departmentRepository.findAll()
            .stream()
            .map(this ::toResponse)
            .toList();
    }

    @Transactional
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        return toResponse(department);
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long Id, DepartmentRequest request ) {
        Department department = departmentRepository.findById(Id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        departmentRepository.findByCode(request.getCode())
                .filter(existing -> !existing.getId().equals(Id))
                .ifPresent(existing -> {
                    throw new ConflictException("Department Code already exists");
                });

        department.setName(request.getName());
        department.setCode(request.getCode());
        department = departmentRepository.save(department);

        eventPublisher.publishEvent(
                new DepartmentUpdatedEvent(department.getId(), department.getName(), department.getCode())
        );

        return toResponse(department);
    }

    @Transactional
    public void  deleteDepartment (Long Id) {
        Department department = departmentRepository.findById(Id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        departmentRepository.delete(department);

        eventPublisher.publishEvent(
                new DepartmentDeletedEvent(department.getId(), department.getCode())
        );
    }

    private DepartmentResponse toResponse(Department department) {
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .code(department.getCode())
                .build();
    }
}


