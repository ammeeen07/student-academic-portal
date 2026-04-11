package com.student.attendance.portal.identity.dto;

import com.student.attendance.portal.identity.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @Size(min = 8, message = "The password must be at least 8 characters")
    @NotBlank(message = "Password is created")
    private String password;

    @NotNull(message = "Role is required")
    private Role role;

    @NotNull(message = "Department ID is required")
    private Long departmentId;

}
