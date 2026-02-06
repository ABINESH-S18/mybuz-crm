package com.mybuz.i18n.dto;

import java.util.Map;

public class TranslationBundleDTO {
    private String languageCode;
    private Map<String, String> translations; // Key-value pairs
    
    // Getters and Setters
    public String getLanguageCode() {
        return languageCode;
    }
    
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }
    
    public Map<String, String> getTranslations() {
        return translations;
    }
    
    public void setTranslations(Map<String, String> translations) {
        this.translations = translations;
    }
}

