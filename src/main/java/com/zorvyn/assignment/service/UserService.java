package com.zorvyn.assignment.service;

import com.zorvyn.assignment.dto.request.CreateUserRequest;
import com.zorvyn.assignment.dto.request.UpdateUserRequest;
import com.zorvyn.assignment.dto.response.UserResponse;
import com.zorvyn.assignment.entity.AppUser;
import com.zorvyn.assignment.exception.DuplicateResourceException;
import com.zorvyn.assignment.exception.ResourceNotFoundException;
import com.zorvyn.assignment.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new DuplicateResourceException("Username already exists: " + request.username());
        }

        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setStatus(request.status());

        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return toResponse(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        return toResponse(getEntityByUsername(username));
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        AppUser user = getEntityById(id);
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setStatus(request.status());
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        return toResponse(userRepository.saveAndFlush(user));
    }

    public void deleteUser(Long id) {
        AppUser user = getEntityById(id);
        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public AppUser getEntityByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    @Transactional(readOnly = true)
    public AppUser getEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
