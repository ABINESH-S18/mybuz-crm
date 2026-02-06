package com.mybuz.auth.controller;

import com.mybuz.auth.dto.TwoFactorSetupDTO;
import com.mybuz.auth.dto.TwoFactorVerifyRequest;
import com.mybuz.auth.model.PasswordPolicy;
import com.mybuz.auth.model.UserSecurity;
import com.mybuz.auth.service.PasswordPolicyService;
import com.mybuz.auth.service.SecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/security")
//@CrossOrigin(origins = "*")
public class SecurityController {
    
    @Autowired
    private SecurityService securityService;
    
    @Autowired
    private PasswordPolicyService passwordPolicyService;
    
    // 2FA Endpoints
    @PostMapping("/2fa/setup/{userId}")
    public ResponseEntity<TwoFactorSetupDTO> setupTwoFactor(@PathVariable UUID userId) {
        try {
            TwoFactorSetupDTO setup = securityService.setupTwoFactor(userId);
            return ResponseEntity.ok(setup);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/2fa/enable/{userId}")
    public ResponseEntity<?> enableTwoFactor(@PathVariable UUID userId,
                                             @Valid @RequestBody TwoFactorVerifyRequest request) {
        try {
            boolean enabled = securityService.enableTwoFactor(userId, request.getCode());
            if (enabled) {
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Invalid verification code"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/2fa/disable/{userId}")
    public ResponseEntity<?> disableTwoFactor(@PathVariable UUID userId,
                                              @Valid @RequestBody TwoFactorVerifyRequest request) {
        try {
            boolean disabled = securityService.disableTwoFactor(userId, request.getCode());
            if (disabled) {
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Invalid verification code or 2FA not enabled"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/2fa/status/{userId}")
    public ResponseEntity<TwoFactorStatusResponse> getTwoFactorStatus(@PathVariable UUID userId) {
        UserSecurity security = securityService.getUserSecurity(userId).orElse(null);
        TwoFactorStatusResponse response = new TwoFactorStatusResponse();
        response.setEnabled(security != null && security.getTwoFactorEnabled() != null && security.getTwoFactorEnabled());
        response.setMethod(security != null ? security.getTwoFactorMethod() : null);
        return ResponseEntity.ok(response);
    }
    
    // Password Policy Endpoints
    @GetMapping("/password-policies")
    public ResponseEntity<List<PasswordPolicy>> getAllPolicies() {
        return ResponseEntity.ok(passwordPolicyService.getAllPolicies());
    }
    
    @GetMapping("/password-policies/default")
    public ResponseEntity<PasswordPolicy> getDefaultPolicy() {
        return passwordPolicyService.getDefaultPolicy()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/password-policies")
    public ResponseEntity<PasswordPolicy> createPolicy(@Valid @RequestBody PasswordPolicy policy) {
        PasswordPolicy created = passwordPolicyService.createPolicy(policy);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/password-policies/{id}")
    public ResponseEntity<PasswordPolicy> updatePolicy(@PathVariable UUID id,
                                                       @Valid @RequestBody PasswordPolicy policy) {
        return passwordPolicyService.updatePolicy(id, policy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // User Security Endpoints
    @GetMapping("/user/{userId}")
    public ResponseEntity<UserSecurity> getUserSecurity(@PathVariable UUID userId) {
        return securityService.getUserSecurity(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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
    
    public static class TwoFactorStatusResponse {
        private Boolean enabled;
        private String method;
        
        public Boolean getEnabled() {
            return enabled;
        }
        
        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
        
        public String getMethod() {
            return method;
        }
        
        public void setMethod(String method) {
            this.method = method;
        }
    }
}

