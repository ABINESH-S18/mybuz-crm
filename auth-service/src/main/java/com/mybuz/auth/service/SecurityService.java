package com.mybuz.auth.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.auth.dto.TwoFactorSetupDTO;
import com.mybuz.auth.model.User;
import com.mybuz.auth.model.UserSecurity;
import com.mybuz.auth.repository.UserRepository;
import com.mybuz.auth.repository.UserSecurityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class SecurityService {
    
    @Autowired
    private UserSecurityRepository userSecurityRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TwoFactorService twoFactorService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public TwoFactorSetupDTO setupTwoFactor(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        String secret = twoFactorService.generateSecret();
        String qrCodeDataUri = twoFactorService.generateQrCodeDataUri(secret, user.getEmail());
        List<String> backupCodes = twoFactorService.generateBackupCodes(10);
        
        // Save secret (but don't enable yet - user needs to verify first)
        UserSecurity security = userSecurityRepository.findByUserId(userId).orElse(new UserSecurity());
        security.setUserId(userId);
        security.setTwoFactorSecret(secret);
        security.setTwoFactorMethod("TOTP");
        try {
            security.setBackupCodes(objectMapper.writeValueAsString(backupCodes));
        } catch (Exception e) {
            // Ignore
        }
        userSecurityRepository.save(security);
        
        TwoFactorSetupDTO setup = new TwoFactorSetupDTO();
        setup.setSecret(secret);
        setup.setQrCodeUrl(qrCodeDataUri);
        setup.setManualEntryKey(secret);
        setup.setBackupCodes(backupCodes.toArray(new String[0]));
        
        return setup;
    }
    
    public boolean enableTwoFactor(UUID userId, String verificationCode) {
        UserSecurity security = userSecurityRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User security not found"));
        
        if (security.getTwoFactorSecret() == null) {
            throw new IllegalStateException("2FA not set up. Please set up 2FA first.");
        }
        
        // Verify the code
        if (!twoFactorService.verifyCode(security.getTwoFactorSecret(), verificationCode)) {
            return false;
        }
        
        // Enable 2FA
        security.setTwoFactorEnabled(true);
        userSecurityRepository.save(security);
        
        return true;
    }
    
    public boolean disableTwoFactor(UUID userId, String verificationCode) {
        UserSecurity security = userSecurityRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User security not found"));
        
        if (!security.getTwoFactorEnabled()) {
            return false;
        }
        
        // Verify the code before disabling
        if (security.getTwoFactorSecret() != null && 
            !twoFactorService.verifyCode(security.getTwoFactorSecret(), verificationCode)) {
            return false;
        }
        
        // Disable 2FA
        security.setTwoFactorEnabled(false);
        security.setTwoFactorSecret(null);
        security.setBackupCodes(null);
        userSecurityRepository.save(security);
        
        return true;
    }
    
    public Optional<UserSecurity> getUserSecurity(UUID userId) {
        return userSecurityRepository.findByUserId(userId);
    }
    
    public UserSecurity saveUserSecurity(UserSecurity security) {
        return userSecurityRepository.save(security);
    }
}

