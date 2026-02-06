package com.mybuz.auth.dto;

public class TwoFactorSetupDTO {
    private String secret;
    private String qrCodeUrl;
    private String manualEntryKey;
    private String[] backupCodes;
    
    // Getters and Setters
    public String getSecret() {
        return secret;
    }
    
    public void setSecret(String secret) {
        this.secret = secret;
    }
    
    public String getQrCodeUrl() {
        return qrCodeUrl;
    }
    
    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }
    
    public String getManualEntryKey() {
        return manualEntryKey;
    }
    
    public void setManualEntryKey(String manualEntryKey) {
        this.manualEntryKey = manualEntryKey;
    }
    
    public String[] getBackupCodes() {
        return backupCodes;
    }
    
    public void setBackupCodes(String[] backupCodes) {
        this.backupCodes = backupCodes;
    }
}

