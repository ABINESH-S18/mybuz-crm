package com.mybuz.studio.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.studio.dto.WidgetDTO;
import com.mybuz.studio.model.Widget;
import com.mybuz.studio.repository.WidgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class WidgetService {
    
    @Autowired
    private WidgetRepository widgetRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<WidgetDTO> getAllWidgets() {
        return widgetRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<WidgetDTO> getActiveWidgets() {
        return widgetRepository.findByIsActiveTrueOrderByDisplayNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<WidgetDTO> getWidgetsByType(Widget.WidgetType widgetType) {
        return widgetRepository.findByWidgetType(widgetType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public WidgetDTO getWidgetById(UUID id) {
        return widgetRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public WidgetDTO createWidget(WidgetDTO dto) {
        Widget widget = toEntity(dto);
        widget = widgetRepository.save(widget);
        return toDTO(widget);
    }
    
    public WidgetDTO updateWidget(UUID id, WidgetDTO dto) {
        return widgetRepository.findById(id).map(existing -> {
            if (existing.getIsSystem() && dto.getIsSystem() != null && !dto.getIsSystem()) {
                throw new RuntimeException("Cannot change system widget status");
            }
            
            existing.setDisplayName(dto.getDisplayName());
            existing.setDescription(dto.getDescription());
            existing.setWidgetType(dto.getWidgetType());
            existing.setComponentPath(dto.getComponentPath());
            existing.setIsActive(dto.getIsActive());
            existing.setIcon(dto.getIcon());
            try {
                if (dto.getWidgetConfig() != null) {
                    existing.setWidgetConfig(objectMapper.writeValueAsString(dto.getWidgetConfig()));
                }
            } catch (Exception e) {
                // Ignore
            }
            
            existing = widgetRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteWidget(UUID id) {
        widgetRepository.findById(id).ifPresent(widget -> {
            if (widget.getIsSystem()) {
                throw new RuntimeException("Cannot delete system widget");
            }
            widgetRepository.deleteById(id);
        });
    }
    
    private WidgetDTO toDTO(Widget widget) {
        WidgetDTO dto = new WidgetDTO();
        dto.setId(widget.getId());
        dto.setWidgetName(widget.getWidgetName());
        dto.setDisplayName(widget.getDisplayName());
        dto.setDescription(widget.getDescription());
        dto.setWidgetType(widget.getWidgetType());
        dto.setComponentPath(widget.getComponentPath());
        dto.setIsSystem(widget.getIsSystem());
        dto.setIsActive(widget.getIsActive());
        dto.setIcon(widget.getIcon());
        try {
            if (widget.getWidgetConfig() != null) {
                dto.setWidgetConfig(objectMapper.readValue(widget.getWidgetConfig(), Object.class));
            }
        } catch (Exception e) {
            // Ignore
        }
        dto.setCreatedBy(widget.getCreatedBy());
        dto.setCreatedAt(widget.getCreatedAt());
        dto.setUpdatedAt(widget.getUpdatedAt());
        return dto;
    }
    
    private Widget toEntity(WidgetDTO dto) {
        Widget widget = new Widget();
        widget.setWidgetName(dto.getWidgetName());
        widget.setDisplayName(dto.getDisplayName());
        widget.setDescription(dto.getDescription());
        widget.setWidgetType(dto.getWidgetType());
        widget.setComponentPath(dto.getComponentPath());
        widget.setIsSystem(dto.getIsSystem() != null ? dto.getIsSystem() : false);
        widget.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        widget.setIcon(dto.getIcon());
        try {
            if (dto.getWidgetConfig() != null) {
                widget.setWidgetConfig(objectMapper.writeValueAsString(dto.getWidgetConfig()));
            }
        } catch (Exception e) {
            // Ignore
        }
        widget.setCreatedBy(dto.getCreatedBy());
        return widget;
    }
}

