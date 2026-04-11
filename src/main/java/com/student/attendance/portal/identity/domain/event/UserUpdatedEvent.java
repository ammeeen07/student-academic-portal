package com.student.attendance.portal.identity.domain.event;

import com.student.attendance.portal.shared.event.DomainEvent;
import lombok.Getter;

import java.util.List;

@Getter
public class UserUpdatedEvent extends DomainEvent {

    private final Long userId;
    private final List<String> changedFields;

    public UserUpdatedEvent(Long userId, List<String> changedFields) {
        super();
        this.userId = userId;
        this.changedFields = changedFields;
    }
}
