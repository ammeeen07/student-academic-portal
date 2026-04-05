package com.student.attendance.portal.shared.event;

import lombok.Getter;

import java.util.Date;

@Getter
public class DomainEvent {

    private Date occurredAt;
    private String eventType;

    public DomainEvent() {
        this.occurredAt = new Date();
        //TODO: to understand default eventType.
    }
}
