package com.auction.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.auction.dto.RegisterRequest;
import com.auction.dto.UserResponse;
import com.auction.entity.User;
import com.auction.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String register(RegisterRequest request) {
        if (repository.existsByUsername(request.getUsername())) {
            return "Username already exists";
        }

        if (repository.existsByEmail(request.getEmail())) {
            return "Email already exists";
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setName(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Use default BUYER role if none supplied or invalid
        String requestedRole = request.getRole() != null ? request.getRole().toUpperCase() : "BUYER";
        if (requestedRole.equals("BUYER") || requestedRole.equals("SELLER") || requestedRole.equals("ADMIN")) {
            user.setRole(requestedRole);
        } else {
            user.setRole("BUYER");
        }

        repository.save(user);
        return "User Registered Successfully";
    }

    public List<UserResponse> getAllUsers() {
        return repository.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole()))
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }

    public void deleteUser(Long id) {
        repository.deleteById(id);
    }
}
