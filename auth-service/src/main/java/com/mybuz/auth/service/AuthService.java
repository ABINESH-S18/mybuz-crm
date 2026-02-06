package com.mybuz.auth.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.auth.model.PasswordPolicy;
import com.mybuz.auth.model.User;
import com.mybuz.auth.model.UserSecurity;
import com.mybuz.auth.repository.PasswordPolicyRepository;
import com.mybuz.auth.repository.UserRepository;
import com.mybuz.auth.repository.UserSecurityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserSecurityRepository userSecurityRepository;
    
    @Autowired
    private PasswordPolicyRepository passwordPolicyRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private TwoFactorService twoFactorService;
    
    @Autowired
    private PasswordPolicyService passwordPolicyService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public Optional<User> authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsernameAndDeletedAtIsNull(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Check account lockout
            UserSecurity security = userSecurityRepository.findByUserId(user.getId()).orElse(null);
            if (security != null && security.getAccountLockedUntil() != null) {
                if (security.getAccountLockedUntil().isAfter(LocalDateTime.now())) {
                    throw new RuntimeException("Account is locked. Try again later.");
                } else {
                    // Unlock account
                    security.setAccountLockedUntil(null);
                    security.setFailedLoginAttempts(0);
                    userSecurityRepository.save(security);
                }
            }
            
            if (passwordEncoder.matches(password, user.getPasswordHash()) 
                && user.getStatus() == User.UserStatus.ACTIVE) {
                
                // Reset failed login attempts
                if (security != null) {
                    security.setFailedLoginAttempts(0);
                    security.setLastLoginAt(LocalDateTime.now());
                    userSecurityRepository.save(security);
                }
                
                return Optional.of(user);
            } else {
                // Increment failed login attempts
                if (security != null) {
                    incrementFailedLoginAttempts(security);
                }
            }
        }
        
        return Optional.empty();
    }
    
    public boolean requiresTwoFactor(UUID userId) {
        UserSecurity security = userSecurityRepository.findByUserId(userId).orElse(null);
        return security != null && security.getTwoFactorEnabled() != null && security.getTwoFactorEnabled();
    }
    
    public boolean verifyTwoFactor(UUID userId, String code) {
        UserSecurity security = userSecurityRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User security not found"));
        
        if (security.getTwoFactorSecret() == null) {
            return false;
        }
        
        // Check if it's a backup code
        if (security.getBackupCodes() != null) {
            try {
                List<String> backupCodes = objectMapper.readValue(security.getBackupCodes(), 
                    new TypeReference<List<String>>() {});
                if (backupCodes.contains(code)) {
                    // Remove used backup code
                    backupCodes.remove(code);
                    security.setBackupCodes(objectMapper.writeValueAsString(backupCodes));
                    userSecurityRepository.save(security);
                    return true;
                }
            } catch (Exception e) {
                // Ignore
            }
        }
        
        // Verify TOTP code
        return twoFactorService.verifyCode(security.getTwoFactorSecret(), code);
    }
    
    private void incrementFailedLoginAttempts(UserSecurity security) {
        PasswordPolicy policy = passwordPolicyRepository.findByIsDefaultTrueAndIsActiveTrue()
                .orElseGet(() -> {
                    PasswordPolicy defaultPolicy = new PasswordPolicy();
                    defaultPolicy.setMaxLoginAttempts(5);
                    defaultPolicy.setLockoutDurationMinutes(30);
                    return defaultPolicy;
                });
        
        int attempts = security.getFailedLoginAttempts() + 1;
        security.setFailedLoginAttempts(attempts);
        
        if (attempts >= policy.getMaxLoginAttempts()) {
            security.setAccountLockedUntil(LocalDateTime.now().plusMinutes(policy.getLockoutDurationMinutes()));
        }
        
        userSecurityRepository.save(security);
    }
    
    public String generateToken(User user) {
        List<String> roles = new ArrayList<>(); // TODO: Fetch roles from user service
        roles.add("USER"); // Default role for now
        return jwtService.generateToken(user.getUsername(), user.getId().toString(), roles);
    }
    
    public boolean validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            Optional<User> user = userRepository.findByUsername(username);
            if (user.isPresent()) {
                return jwtService.validateToken(token, username);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean changePassword(UUID userId, String currentPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        
        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return false;
        }
        
        // Get password policy
        PasswordPolicy policy = passwordPolicyRepository.findByIsDefaultTrueAndIsActiveTrue()
                .orElse(null);
        
        // Validate new password
        if (policy != null && !passwordPolicyService.validatePassword(newPassword, policy)) {
            throw new IllegalArgumentException("Password does not meet policy requirements");
        }
        
        // Check password history
        UserSecurity security = userSecurityRepository.findByUserId(userId).orElse(null);
        if (security != null && security.getPasswordHistory() != null) {
            try {
                List<String> history = objectMapper.readValue(security.getPasswordHistory(), 
                    new TypeReference<List<String>>() {});
                String newPasswordHash = passwordEncoder.encode(newPassword);
                if (history.contains(newPasswordHash)) {
                    throw new IllegalArgumentException("Password was recently used");
                }
            } catch (Exception e) {
                // Ignore
            }
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Update password history
        if (security == null) {
            security = new UserSecurity();
            security.setUserId(userId);
        }
        
        try {
            List<String> history = security.getPasswordHistory() != null ?
                objectMapper.readValue(security.getPasswordHistory(), new TypeReference<List<String>>() {}) :
                new ArrayList<>();
            
            history.add(0, user.getPasswordHash());
            if (policy != null && policy.getPasswordHistoryCount() != null) {
                while (history.size() > policy.getPasswordHistoryCount()) {
                    history.remove(history.size() - 1);
                }
            }
            
            security.setPasswordHistory(objectMapper.writeValueAsString(history));
            security.setPasswordChangedAt(LocalDateTime.now());
            
            if (policy != null && policy.getPasswordExpiryDays() != null) {
                security.setPasswordExpiresAt(LocalDateTime.now().plusDays(policy.getPasswordExpiryDays()));
            }
            
            userSecurityRepository.save(security);
        } catch (Exception e) {
            // Ignore
        }
        
        return true;
    }
}

