package com.mybuz.studio.controller;

import com.mybuz.studio.dto.WidgetDTO;
import com.mybuz.studio.model.Widget;
import com.mybuz.studio.service.WidgetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/studio/widgets")
//@CrossOrigin(origins = "*")
public class WidgetController {
    
    @Autowired
    private WidgetService widgetService;
    
    @GetMapping
    public ResponseEntity<List<WidgetDTO>> getAllWidgets() {
        return ResponseEntity.ok(widgetService.getAllWidgets());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<WidgetDTO>> getActiveWidgets() {
        return ResponseEntity.ok(widgetService.getActiveWidgets());
    }
    
    @GetMapping("/type/{widgetType}")
    public ResponseEntity<List<WidgetDTO>> getWidgetsByType(@PathVariable String widgetType) {
        return ResponseEntity.ok(widgetService.getWidgetsByType(Widget.WidgetType.valueOf(widgetType)));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WidgetDTO> getWidgetById(@PathVariable UUID id) {
        WidgetDTO widget = widgetService.getWidgetById(id);
        if (widget != null) {
            return ResponseEntity.ok(widget);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<WidgetDTO> createWidget(@Valid @RequestBody WidgetDTO dto) {
        WidgetDTO created = widgetService.createWidget(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<WidgetDTO> updateWidget(
            @PathVariable UUID id,
            @Valid @RequestBody WidgetDTO dto) {
        try {
            WidgetDTO updated = widgetService.updateWidget(id, dto);
            if (updated != null) {
                return ResponseEntity.ok(updated);
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWidget(@PathVariable UUID id) {
        try {
            widgetService.deleteWidget(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}

