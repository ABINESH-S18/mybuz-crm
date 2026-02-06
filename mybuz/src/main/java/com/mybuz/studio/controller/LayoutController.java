package com.mybuz.studio.controller;

import com.mybuz.studio.dto.LayoutDTO;
import com.mybuz.studio.model.Layout;
import com.mybuz.studio.service.LayoutService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/studio/layouts")
//@CrossOrigin(origins = "*")
public class LayoutController {
    
    @Autowired
    private LayoutService layoutService;
    
    @GetMapping("/entity/{entityType}/view/{viewType}")
    public ResponseEntity<List<LayoutDTO>> getLayoutsByEntityAndView(
            @PathVariable String entityType,
            @PathVariable String viewType,
            @RequestParam(required = false) String userId) {
        return ResponseEntity.ok(layoutService.getLayoutsByEntityAndView(
            entityType, Layout.ViewType.valueOf(viewType), userId));
    }
    
    @GetMapping("/entity/{entityType}/view/{viewType}/default")
    public ResponseEntity<LayoutDTO> getDefaultLayout(
            @PathVariable String entityType,
            @PathVariable String viewType,
            @RequestParam(required = false) String userId) {
        LayoutDTO layout = layoutService.getDefaultLayout(
            entityType, Layout.ViewType.valueOf(viewType), userId);
        if (layout != null) {
            return ResponseEntity.ok(layout);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<LayoutDTO> createLayout(@Valid @RequestBody LayoutDTO dto) {
        LayoutDTO created = layoutService.createLayout(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LayoutDTO> updateLayout(
            @PathVariable UUID id,
            @Valid @RequestBody LayoutDTO dto) {
        LayoutDTO updated = layoutService.updateLayout(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLayout(@PathVariable UUID id) {
        layoutService.deleteLayout(id);
        return ResponseEntity.noContent().build();
    }
}

