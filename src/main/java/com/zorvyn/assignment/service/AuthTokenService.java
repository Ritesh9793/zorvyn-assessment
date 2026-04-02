package com.zorvyn.assignment.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthTokenService {

    private static final Duration TOKEN_TTL = Duration.ofHours(8);

    private final Map<String, StoredToken> tokens = new ConcurrentHashMap<>();

    public TokenDetails issueToken(String username) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plus(TOKEN_TTL);
        tokens.put(token, new StoredToken(username, expiresAt));
        return new TokenDetails(token, expiresAt);
    }

    public Optional<String> getUsernameIfValid(String token) {
        StoredToken storedToken = tokens.get(token);
        if (storedToken == null) {
            return Optional.empty();
        }
        if (storedToken.expiresAt().isBefore(LocalDateTime.now())) {
            tokens.remove(token);
            return Optional.empty();
        }
        return Optional.of(storedToken.username());
    }

    public record TokenDetails(String accessToken, LocalDateTime expiresAt) {
    }

    private record StoredToken(String username, LocalDateTime expiresAt) {
    }
}
