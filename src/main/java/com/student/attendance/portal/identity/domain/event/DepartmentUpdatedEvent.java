package com.student.attendance.portal.identity.domain.event;

import com.student.attendance.portal.shared.event.DomainEvent;
import lombok.Getter;

@Getter
public class DepartmentUpdatedEvent extends DomainEvent {

    private Long departmentId;
    private String name;
    private String code;

    public DepartmentUpdatedEvent(Long departmentId, String name, String code) {
        super();
        this.departmentId = departmentId;
        this.name = name;
        this.code = code;
    }
}
