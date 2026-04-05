package com.student.attendance.portal.identity.domain.event;

import com.student.attendance.portal.shared.event.DomainEvent;
import lombok.Getter;

@Getter
public class DepartmentDeletedEvent extends DomainEvent {

    private Long departmentId;
    private String code;

    public DepartmentDeletedEvent(Long departmentId, String code) {
        super();
        this.departmentId = departmentId;
        this.code = code;
    }
}
