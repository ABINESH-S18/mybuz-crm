package com.mybuz.theme.controller;

import com.mybuz.theme.dto.ThemeDTO;
import com.mybuz.theme.dto.UserThemeDTO;
import com.mybuz.theme.service.ThemeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/themes")
//@CrossOrigin(origins = "*")
public class ThemeController {
    
    @Autowired
    private ThemeService themeService;
    
    @GetMapping
    public ResponseEntity<List<ThemeDTO>> getAllThemes() {
        return ResponseEntity.ok(themeService.getAllThemes());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<ThemeDTO>> getActiveThemes() {
        return ResponseEntity.ok(themeService.getActiveThemes());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ThemeDTO> getThemeById(@PathVariable UUID id) {
        ThemeDTO theme = themeService.getThemeById(id);
        if (theme != null) {
            return ResponseEntity.ok(theme);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<ThemeDTO> createTheme(@Valid @RequestBody ThemeDTO dto) {
        ThemeDTO created = themeService.createTheme(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ThemeDTO> updateTheme(
            @PathVariable UUID id,
            @Valid @RequestBody ThemeDTO dto) {
        try {
            ThemeDTO updated = themeService.updateTheme(id, dto);
            if (updated != null) {
                return ResponseEntity.ok(updated);
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTheme(@PathVariable UUID id) {
        try {
            themeService.deleteTheme(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<UserThemeDTO> getUserTheme(@PathVariable String userId) {
        UserThemeDTO userTheme = themeService.getUserTheme(userId);
        if (userTheme != null) {
            return ResponseEntity.ok(userTheme);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/user/{userId}")
    public ResponseEntity<UserThemeDTO> setUserTheme(
            @PathVariable String userId,
            @RequestParam UUID themeId,
            @RequestBody(required = false) Map<String, Object> customOverrides) {
        UserThemeDTO userTheme = themeService.setUserTheme(userId, themeId, customOverrides);
        return ResponseEntity.ok(userTheme);
    }
}

