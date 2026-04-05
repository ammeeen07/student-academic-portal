package com.student.attendance.portal.identity.dto;

import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class DepartmentResponse {

    private long id;
    private String name;
    private String code;
}
