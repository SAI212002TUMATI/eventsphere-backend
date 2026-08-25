package com.example.eventsphere.controller;

import com.example.eventsphere.entity.User;
import com.example.eventsphere.repository.UserRepository;
import com.example.eventsphere.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<?> signup(@Valid @RequestBody User user, BindingResult result) {
        if (result.hasErrors()) {
            String errorMessage = result.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(", "));

            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", errorMessage);
            return ResponseEntity.badRequest().body(errorResponse);
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Email already exists!");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        // --- PASSWORD ENCODING ---
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // --- ROLE HANDLING ---
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }

        // --- FIX: Ensure username is set from the request ---
        // If the JSON payload has "username": "Sai", it maps to user.username.
        // We check if it's null and provide a fallback.
        if (user.getActualUsername() == null || user.getActualUsername().trim().isEmpty()) {
            user.setUsername(user.getEmail().split("@")[0]);
        }

        User savedUser = userRepository.saveAndFlush(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", savedUser.getId());
        response.put("role", user.getRole());

        // Use getActualUsername() to avoid getting the email
        response.put("username", savedUser.getActualUsername());
        response.put("message", "User registered successfully!");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        if (email == null || password == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Email and password required");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            String token = jwtService.generateToken(user.getEmail(), user.getRole());

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("id", user.getId());
            response.put("role", user.getRole());
            response.put("email", user.getEmail());

            // Use getActualUsername() here so React Navbar shows the name
            response.put("username", user.getActualUsername());

            return ResponseEntity.ok(response);
        } else {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid email or password");
            return ResponseEntity.status(401).body(errorResponse);
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<Object[]> results = userRepository.findAllUsersWithRegistrationCount();

        List<Map<String, Object>> userList = results.stream().map(result -> {
            User user = (User) result[0];
            Long regCount = (Long) result[1];

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());

            // IMPORTANT: Change user.getUsername() to user.getActualUsername()
            // This ensures the Admin Table shows the Name, not the Email
            String displayName = user.getActualUsername();
            userMap.put("username", displayName != null ? displayName : user.getEmail().split("@")[0]);

            userMap.put("email", user.getEmail());
            userMap.put("role", user.getRole());
            userMap.put("registrationCount", regCount);

            return userMap;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(userList);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getAdminStats() {
        long total = userRepository.countTotalUsers();
        long usersOnly = userRepository.countRegularUsers();
        long admins = total - usersOnly;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", total);
        stats.put("regularUsers", usersOnly);
        stats.put("admins", admins);

        return ResponseEntity.ok(stats);
    }
}