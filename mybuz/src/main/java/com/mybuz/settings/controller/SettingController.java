package com.mybuz.settings.controller;

import com.mybuz.settings.dto.SettingDTO;
import com.mybuz.settings.service.SettingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/settings")
//@CrossOrigin(origins = "*")
public class SettingController {
    
    @Autowired
    private SettingService settingService;
    
    @GetMapping
    public ResponseEntity<List<SettingDTO>> getAllSettings(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String group) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(settingService.search(search));
        }
        
        if (category != null && !category.isEmpty()) {
            return ResponseEntity.ok(settingService.findByCategory(category));
        }
        
        if (group != null && !group.isEmpty()) {
            return ResponseEntity.ok(settingService.findByGroupName(group));
        }
        
        return ResponseEntity.ok(settingService.findAll());
    }
    
    @GetMapping("/public")
    public ResponseEntity<List<SettingDTO>> getPublicSettings() {
        return ResponseEntity.ok(settingService.findPublicSettings());
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(settingService.getCategories());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SettingDTO> getSettingById(@PathVariable UUID id) {
        return settingService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{category}/{key}")
    public ResponseEntity<SettingDTO> getSettingByCategoryAndKey(
            @PathVariable String category,
            @PathVariable String key) {
        return settingService.findByCategoryAndKey(category, key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{category}/map")
    public ResponseEntity<Map<String, String>> getSettingsMapByCategory(@PathVariable String category) {
        return ResponseEntity.ok(settingService.getSettingsByCategory(category));
    }
    
    @PostMapping
    public ResponseEntity<SettingDTO> createSetting(@Valid @RequestBody SettingDTO settingDTO) {
        SettingDTO created = settingService.create(settingDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SettingDTO> updateSetting(@PathVariable UUID id,
                                                       @Valid @RequestBody SettingDTO settingDTO) {
        return settingService.update(id, settingDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{category}/{key}")
    public ResponseEntity<SettingDTO> updateSettingByCategoryAndKey(
            @PathVariable String category,
            @PathVariable String key,
            @RequestBody Map<String, String> valueMap) {
        String value = valueMap.get("value");
        return settingService.updateByCategoryAndKey(category, key, value)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/bulk")
    public ResponseEntity<Void> bulkUpdate(@RequestBody Map<String, Map<String, String>> settingsByCategory) {
        settingService.bulkUpdate(settingsByCategory);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSetting(@PathVariable UUID id) {
        if (settingService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

