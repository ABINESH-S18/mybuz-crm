package com.mybuz.auth.service;

import com.mybuz.auth.model.PasswordPolicy;
import com.mybuz.auth.repository.PasswordPolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@Transactional
public class PasswordPolicyService {
    
    @Autowired
    private PasswordPolicyRepository passwordPolicyRepository;
    
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile(".*[A-Z].*");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile(".*[a-z].*");
    private static final Pattern NUMBER_PATTERN = Pattern.compile(".*[0-9].*");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
    
    public Optional<PasswordPolicy> getDefaultPolicy() {
        return passwordPolicyRepository.findByIsDefaultTrueAndIsActiveTrue();
    }
    
    public List<PasswordPolicy> getAllPolicies() {
        return passwordPolicyRepository.findByIsActiveTrue();
    }
    
    public Optional<PasswordPolicy> getPolicyById(UUID id) {
        return passwordPolicyRepository.findById(id);
    }
    
    public PasswordPolicy createPolicy(PasswordPolicy policy) {
        // If this is set as default, unset other defaults
        if (policy.getIsDefault() != null && policy.getIsDefault()) {
            passwordPolicyRepository.findByIsDefaultTrueAndIsActiveTrue()
                    .ifPresent(existingDefault -> {
                        existingDefault.setIsDefault(false);
                        passwordPolicyRepository.save(existingDefault);
                    });
        }
        return passwordPolicyRepository.save(policy);
    }
    
    public Optional<PasswordPolicy> updatePolicy(UUID id, PasswordPolicy policy) {
        return passwordPolicyRepository.findById(id).map(existing -> {
            existing.setPolicyName(policy.getPolicyName());
            existing.setMinLength(policy.getMinLength());
            existing.setRequireUppercase(policy.getRequireUppercase());
            existing.setRequireLowercase(policy.getRequireLowercase());
            existing.setRequireNumbers(policy.getRequireNumbers());
            existing.setRequireSpecialChars(policy.getRequireSpecialChars());
            existing.setPasswordExpiryDays(policy.getPasswordExpiryDays());
            existing.setPasswordHistoryCount(policy.getPasswordHistoryCount());
            existing.setMaxLoginAttempts(policy.getMaxLoginAttempts());
            existing.setLockoutDurationMinutes(policy.getLockoutDurationMinutes());
            existing.setIsActive(policy.getIsActive());
            
            // If this is set as default, unset other defaults
            if (policy.getIsDefault() != null && policy.getIsDefault()) {
                passwordPolicyRepository.findByIsDefaultTrueAndIsActiveTrue()
                        .ifPresent(existingDefault -> {
                            if (!existingDefault.getId().equals(existing.getId())) {
                                existingDefault.setIsDefault(false);
                                passwordPolicyRepository.save(existingDefault);
                            }
                        });
                existing.setIsDefault(true);
            }
            
            return passwordPolicyRepository.save(existing);
        });
    }
    
    public boolean validatePassword(String password, PasswordPolicy policy) {
        if (password == null || policy == null) {
            return false;
        }
        
        // Check minimum length
        if (password.length() < policy.getMinLength()) {
            return false;
        }
        
        // Check uppercase requirement
        if (policy.getRequireUppercase() && !UPPERCASE_PATTERN.matcher(password).matches()) {
            return false;
        }
        
        // Check lowercase requirement
        if (policy.getRequireLowercase() && !LOWERCASE_PATTERN.matcher(password).matches()) {
            return false;
        }
        
        // Check numbers requirement
        if (policy.getRequireNumbers() && !NUMBER_PATTERN.matcher(password).matches()) {
            return false;
        }
        
        // Check special characters requirement
        if (policy.getRequireSpecialChars() && !SPECIAL_CHAR_PATTERN.matcher(password).matches()) {
            return false;
        }
        
        return true;
    }
    
    public String getPasswordValidationMessage(String password, PasswordPolicy policy) {
        if (password == null || policy == null) {
            return "Password is required";
        }
        
        if (password.length() < policy.getMinLength()) {
            return "Password must be at least " + policy.getMinLength() + " characters long";
        }
        
        if (policy.getRequireUppercase() && !UPPERCASE_PATTERN.matcher(password).matches()) {
            return "Password must contain at least one uppercase letter";
        }
        
        if (policy.getRequireLowercase() && !LOWERCASE_PATTERN.matcher(password).matches()) {
            return "Password must contain at least one lowercase letter";
        }
        
        if (policy.getRequireNumbers() && !NUMBER_PATTERN.matcher(password).matches()) {
            return "Password must contain at least one number";
        }
        
        if (policy.getRequireSpecialChars() && !SPECIAL_CHAR_PATTERN.matcher(password).matches()) {
            return "Password must contain at least one special character";
        }
        
        return null; // Valid
    }
}

