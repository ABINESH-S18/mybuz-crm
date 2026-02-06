package com.mybuz.i18n.controller;

import com.mybuz.i18n.dto.TranslationBundleDTO;
import com.mybuz.i18n.dto.TranslationDTO;
import com.mybuz.i18n.service.TranslationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/i18n/translations")
//@CrossOrigin(origins = "*")
public class TranslationController {
    
    @Autowired
    private TranslationService translationService;
    
    @GetMapping("/bundle/{languageCode}")
    public ResponseEntity<TranslationBundleDTO> getTranslationBundle(@PathVariable String languageCode) {
        TranslationBundleDTO bundle = translationService.getTranslationBundle(languageCode);
        return ResponseEntity.ok(bundle);
    }
    
    @GetMapping("/bundle/{languageCode}/module/{module}")
    public ResponseEntity<TranslationBundleDTO> getTranslationBundleByModule(
            @PathVariable String languageCode,
            @PathVariable String module) {
        TranslationBundleDTO bundle = translationService.getTranslationBundleByModule(languageCode, module);
        return ResponseEntity.ok(bundle);
    }
    
    @GetMapping("/language/{languageCode}")
    public ResponseEntity<List<TranslationDTO>> getTranslationsByLanguage(@PathVariable String languageCode) {
        return ResponseEntity.ok(translationService.getTranslationsByLanguage(languageCode));
    }
    
    @GetMapping("/language/{languageCode}/module/{module}")
    public ResponseEntity<List<TranslationDTO>> getTranslationsByLanguageAndModule(
            @PathVariable String languageCode,
            @PathVariable String module) {
        return ResponseEntity.ok(translationService.getTranslationsByLanguageAndModule(languageCode, module));
    }
    
    @GetMapping("/language/{languageCode}/key/{translationKey}")
    public ResponseEntity<TranslationDTO> getTranslation(
            @PathVariable String languageCode,
            @PathVariable String translationKey) {
        TranslationDTO translation = translationService.getTranslation(languageCode, translationKey);
        if (translation != null) {
            return ResponseEntity.ok(translation);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<TranslationDTO> createTranslation(@Valid @RequestBody TranslationDTO dto) {
        TranslationDTO created = translationService.createTranslation(dto);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TranslationDTO> updateTranslation(
            @PathVariable UUID id,
            @Valid @RequestBody TranslationDTO dto) {
        TranslationDTO updated = translationService.updateTranslation(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTranslation(@PathVariable UUID id) {
        translationService.deleteTranslation(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/bulk/{languageCode}")
    public ResponseEntity<Void> bulkCreateTranslations(
            @PathVariable String languageCode,
            @RequestParam(required = false) String module,
            @RequestBody Map<String, String> translations) {
        translationService.bulkCreateTranslations(languageCode, translations, module);
        return ResponseEntity.ok().build();
    }
}

