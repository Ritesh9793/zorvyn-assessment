package com.zorvyn.assignment.dto.request;

import com.zorvyn.assignment.enums.Role;
import com.zorvyn.assignment.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotBlank @Size(max = 100) String fullName,
        @NotNull Role role,
        @NotNull UserStatus status
) {
}
