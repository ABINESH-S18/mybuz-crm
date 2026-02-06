package com.mybuz.auth.controller;

import com.mybuz.auth.dto.LoginRequest;
import com.mybuz.auth.dto.LoginResponse;
import com.mybuz.auth.dto.PasswordChangeRequest;
import com.mybuz.auth.dto.RegisterRequest;
import com.mybuz.auth.dto.RegisterResponse;
import com.mybuz.auth.dto.TwoFactorVerifyRequest;
import com.mybuz.auth.model.User;
import com.mybuz.auth.repository.UserRepository;
import com.mybuz.auth.service.AuthService;
import com.mybuz.auth.service.SecurityService;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
//@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private SecurityService securityService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Optional<User> userOpt = authService.authenticate(request.getUsername(), request.getPassword());
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                // Check if 2FA is required
                boolean requires2FA = authService.requiresTwoFactor(user.getId());
                
                LoginResponse response = new LoginResponse();
                response.setUserId(user.getId().toString());
                response.setUsername(user.getUsername());
                response.setEmail(user.getEmail());
                response.setFirstName(user.getFirstName());
                response.setLastName(user.getLastName());
                response.setRequiresTwoFactor(requires2FA);
                
                if (requires2FA) {
                    // Don't generate token yet - wait for 2FA verification
                    response.setToken(null);
                    response.setTokenType(null);
                    return ResponseEntity.ok(response);
                } else {
                    // Generate token immediately
                    String token = authService.generateToken(user);
                    response.setToken(token);
                    response.setTokenType("Bearer");
                    return ResponseEntity.ok(response);
                }
            }
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid username or password"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/verify-2fa")
    public ResponseEntity<?> verifyTwoFactor(@Valid @RequestBody TwoFactorVerifyRequest request,
                                             @RequestParam String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            boolean isValid = authService.verifyTwoFactor(userUuid, request.getCode());
            
            if (isValid) {
                User user = userRepository.findById(userUuid)
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));
                
                String token = authService.generateToken(user);
                
                LoginResponse response = new LoginResponse();
                response.setToken(token);
                response.setTokenType("Bearer");
                response.setUserId(user.getId().toString());
                response.setUsername(user.getUsername());
                response.setEmail(user.getEmail());
                response.setFirstName(user.getFirstName());
                response.setLastName(user.getLastName());
                response.setRequiresTwoFactor(false);
                
                return ResponseEntity.ok(response);
            }
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid verification code"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Username already exists"));
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Email already exists"));
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setStatus(User.UserStatus.ACTIVE);
        
        user = userRepository.save(user);
        
        RegisterResponse response = new RegisterResponse();
        response.setUserId(user.getId().toString());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setMessage("User registered successfully");
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestBody TokenValidationRequest request) {
        boolean isValid = authService.validateToken(request.getToken());
        return ResponseEntity.ok(new TokenValidationResponse(isValid));
    }
    
    @PostMapping("/change-password/{userId}")
    public ResponseEntity<?> changePassword(@PathVariable String userId,
                                           @Valid @RequestBody PasswordChangeRequest request) {
        try {
            UUID userUuid = UUID.fromString(userId);
            boolean changed = authService.changePassword(userUuid, request.getCurrentPassword(), request.getNewPassword());
            
            if (changed) {
                return ResponseEntity.ok().build();
            }
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Invalid current password or password does not meet policy requirements"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to change password"));
        }
    }
    
    // DTOs
    public static class ErrorResponse {
        private String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
    
    public static class TokenValidationRequest {
        private String token;
        
        public String getToken() {
            return token;
        }
        
        public void setToken(String token) {
            this.token = token;
        }
    }
    
    public static class TokenValidationResponse {
        private boolean valid;
        
        public TokenValidationResponse(boolean valid) {
            this.valid = valid;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public void setValid(boolean valid) {
            this.valid = valid;
        }
    }
}