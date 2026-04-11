package com.student.attendance.portal.identity.domain.event;

import com.student.attendance.portal.shared.event.DomainEvent;
import lombok.Getter;

@Getter
public class UserCreatedEvent extends DomainEvent {

    private final Long userId;
    private final String name;
    private final String role;
    private final Long departmentId;

    public UserCreatedEvent(Long userId, String name, String role, Long departmentId) {
        super();
        this.userId = userId;
        this.name = name;
        this.role = role;
        this.departmentId = departmentId;
    }
}
