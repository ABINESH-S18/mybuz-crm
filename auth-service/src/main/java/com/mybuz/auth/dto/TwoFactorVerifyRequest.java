package com.mybuz.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class TwoFactorVerifyRequest {
    
    @NotBlank
    private String code; // TOTP code or backup code
    
    // Getters and Setters
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
}

