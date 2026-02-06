package com.mybuz.i18n.controller;

import com.mybuz.i18n.dto.LanguageDTO;
import com.mybuz.i18n.service.LanguageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/i18n/languages")
//@CrossOrigin(origins = "*")
public class LanguageController {
    
    @Autowired
    private LanguageService languageService;
    
    @GetMapping
    public ResponseEntity<List<LanguageDTO>> getAllLanguages() {
        return ResponseEntity.ok(languageService.getAllLanguages());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<LanguageDTO>> getActiveLanguages() {
        return ResponseEntity.ok(languageService.getActiveLanguages());
    }
    
    @GetMapping("/default")
    public ResponseEntity<LanguageDTO> getDefaultLanguage() {
        LanguageDTO language = languageService.getDefaultLanguage();
        if (language != null) {
            return ResponseEntity.ok(language);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/code/{code}")
    public ResponseEntity<LanguageDTO> getLanguageByCode(@PathVariable String code) {
        LanguageDTO language = languageService.getLanguageByCode(code);
        if (language != null) {
            return ResponseEntity.ok(language);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<LanguageDTO> createLanguage(@Valid @RequestBody LanguageDTO dto) {
        LanguageDTO created = languageService.createLanguage(dto);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LanguageDTO> updateLanguage(
            @PathVariable UUID id,
            @Valid @RequestBody LanguageDTO dto) {
        LanguageDTO updated = languageService.updateLanguage(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLanguage(@PathVariable UUID id) {
        languageService.deleteLanguage(id);
        return ResponseEntity.noContent().build();
    }
}

