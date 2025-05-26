package com.inventra.inventorymanagement.controller;

import com.inventra.inventorymanagement.dto.SignupRequest;
import com.inventra.inventorymanagement.dto.UpdateAccountRequest;
import com.inventra.inventorymanagement.model.*;
import com.inventra.inventorymanagement.repository.LoginHistoryRepository;
import com.inventra.inventorymanagement.repository.UserRepository;
import com.inventra.inventorymanagement.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final LoginHistoryRepository loginHistoryRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .username(request.getUsername())
                .hash_password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .role(request.getRole())
                .build();

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthenticationRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getHash_password())) {
            return ResponseEntity.badRequest().body("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getUsername());

        LoginHistory history = LoginHistory.builder()
                .user(user)
                .loginTime(LocalDateTime.now())
                .build();
        loginHistoryRepository.save(history);

        return ResponseEntity.ok(new AuthenticationResponse(token));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LoginHistory latest = loginHistoryRepository
                .findTopByUserOrderByLoginTimeDesc(user)
                .orElse(null);

        if (latest != null && latest.getLogoutTime() == null) {
            latest.setLogoutTime(LocalDateTime.now());
            loginHistoryRepository.save(latest);
        }

        return ResponseEntity.ok("Logged out successfully");
    }


    @PutMapping("/update")
    public ResponseEntity<?> updateAccount(@RequestBody UpdateAccountRequest request, Principal principal) {
        String username = principal.getName();

        User existingUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Split and assign name
        if (request.getName() != null && !request.getName().isBlank()) {
            String[] parts = request.getName().trim().split("\\s+", 2);
            existingUser.setFirstName(parts[0]);
            existingUser.setLastName(parts.length > 1 ? parts[1] : "");
        }

        // ✅ Update email
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            existingUser.setEmail(request.getEmail());
        }

        // ✅ Update password
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            existingUser.setHash_password(passwordEncoder.encode(request.getPassword()));
        }

        userRepository.save(existingUser);
        return ResponseEntity.ok("Account updated successfully");
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteAccount(Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);
        return ResponseEntity.ok("Account deleted successfully");
    }


    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }
}
