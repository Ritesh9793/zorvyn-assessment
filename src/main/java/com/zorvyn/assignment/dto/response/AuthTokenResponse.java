package com.zorvyn.assignment.dto.response;

import java.time.LocalDateTime;

public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        LocalDateTime expiresAt,
        UserResponse user
) {
}
