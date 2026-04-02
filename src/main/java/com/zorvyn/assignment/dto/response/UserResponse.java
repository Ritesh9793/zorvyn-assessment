package com.zorvyn.assignment.dto.response;

import com.zorvyn.assignment.enums.Role;
import com.zorvyn.assignment.enums.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        Role role,
        UserStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
