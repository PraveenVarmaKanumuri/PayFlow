package com.airtribe.payflow.controller;

import com.airtribe.payflow.entity.User;
import com.airtribe.payflow.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "Register and look up PayFlow users")
public class UserController {

    @Autowired
    private IUserService userService;

    @PostMapping
    @Operation(summary = "Register a new user")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        System.out.println("[DEBUG] Received user: " + user);
        return ResponseEntity.ok(userService.registerUser(user));
    }

    @GetMapping
    @Operation(summary = "List all users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user by their ID")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/upi/{upiId}")
    @Operation(summary = "Get a user by their UPI ID")
    public ResponseEntity<User> getUserByUpiId(@PathVariable String upiId) {
        return userService.findByUpiId(upiId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/balance/above/{minBalance}")
    @Operation(summary = "List all users whose balance is above a given amount")
    public ResponseEntity<List<User>> getUsersAboveBalance(@PathVariable Double minBalance) {
        return ResponseEntity.ok(userService.findUsersWithBalanceAbove(minBalance));
    }
}
