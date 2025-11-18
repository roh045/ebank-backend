package com.ebank.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.ebank.app.model.User;
import com.ebank.app.payload.ChangePasswordRequest;
import com.ebank.app.payload.ForgotPasswordRequest;
import com.ebank.app.payload.SignupRequest;
import com.ebank.app.repo.UserRepository;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // ========== SIGNUP ==========
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already registered!");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole("USER");

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    // ========== LOGIN ==========
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody SignupRequest req) {

        User user = userRepository.findByEmail(req.getEmail())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body("Invalid email!");
        }

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid password!");
        }

        return ResponseEntity.ok("Login successful");
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logout successful");
    }
    // ========== CHANGE PASSWORD ==========
    @PostMapping("/change-password")
public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest req) {

    // Find user by email
    User user = userRepository.findByEmail(req.getEmail()).orElse(null);

    if (user == null) {
        return ResponseEntity.status(404).body("User not found!");
    }

    // Verify old password
    if (!encoder.matches(req.getOldPassword(), user.getPassword())) {
        return ResponseEntity.status(401).body("Old password is incorrect!");
    }
    // Update password
    user.setPassword(encoder.encode(req.getNewPassword()));
    userRepository.save(user);

    return ResponseEntity.ok("Password changed successfully");
}
    // ========== FORGOT PASSWORD ==========
@PostMapping("/forgot-password")
public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest req) {

    // Find user
    User user = userRepository.findByEmail(req.getEmail()).orElse(null);

    if (user == null) {
        return ResponseEntity.status(404).body("User not found!");
    }

    // Update password
    user.setPassword(encoder.encode(req.getNewPassword()));
    userRepository.save(user);

    return ResponseEntity.ok("Password reset successful");
}
}
