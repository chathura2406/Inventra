package com.sierra.inventra.controller;

import com.sierra.inventra.model.Role;
import com.sierra.inventra.model.User;
import com.sierra.inventra.repo.UserRepo;
import com.sierra.inventra.service.COOService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")
@RequiredArgsConstructor
public class COOController {

    private final COOService cooService;
    private final UserRepo userRepository;

    @GetMapping("/orders/validated")
    public List<Object> getValidatedOrders() {
        return cooService.getValidatedOrders();
    }

    @PutMapping("/{orderNumber}/confirm")
    public String confirmOrder(@PathVariable int orderNumber) {
        return cooService.confirmOrder(orderNumber);
    }

    @PutMapping("/{orderNumber}/reject")
    public String rejectOrder(@PathVariable int orderNumber) {
        return cooService.rejectOrder(orderNumber);
    }

    @GetMapping("/orders/{orderNumber}/decision")
    public ResponseEntity<String> getOrderDecision(@PathVariable int orderNumber) {
        String decision = cooService.getOrderDecision(orderNumber);
        return ResponseEntity.ok(decision);
    }

    // User Management Endpoints
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId, Principal principal) {
        // Get the current user (COO)
        User currentUser = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if the current user is COO
        if (currentUser.getRole() != Role.COO) {
            return ResponseEntity.badRequest().body("Only COO can delete users");
        }

        // Get the user to be deleted
        User userToDelete = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Prevent deleting COO users
        if (userToDelete.getRole() == Role.COO) {
            return ResponseEntity.badRequest().body("Cannot delete COO users");
        }

        // Delete the user
        userRepository.delete(userToDelete);
        return ResponseEntity.ok("User deleted successfully");
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(Principal principal) {
        // Get the current user (COO)
        User currentUser = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if the current user is COO
        if (currentUser.getRole() != Role.COO) {
            return ResponseEntity.badRequest().body("Only COO can view all users");
        }

        // Get all users except COO
        List<User> allUsers = userRepository.findAll();
        List<User> filteredUsers = allUsers.stream()
                .filter(user -> user.getRole() != Role.COO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(filteredUsers);
    }
}