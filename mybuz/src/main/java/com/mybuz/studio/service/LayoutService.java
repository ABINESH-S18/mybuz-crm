package com.mybuz.studio.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.studio.dto.LayoutDTO;
import com.mybuz.studio.model.Layout;
import com.mybuz.studio.repository.LayoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class LayoutService {
    
    @Autowired
    private LayoutRepository layoutRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<LayoutDTO> getLayoutsByEntityAndView(String entityType, Layout.ViewType viewType, String userId) {
        return layoutRepository.findByEntityTypeAndViewTypeAndUser(entityType, viewType, userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public LayoutDTO getDefaultLayout(String entityType, Layout.ViewType viewType, String userId) {
        // Try user-specific default first
        if (userId != null) {
            return layoutRepository.findByEntityTypeAndViewTypeAndUserIdAndIsDefaultTrue(entityType, viewType, userId)
                    .map(this::toDTO)
                    .orElseGet(() -> 
                        layoutRepository.findByEntityTypeAndViewTypeAndIsDefaultTrue(entityType, viewType)
                                .map(this::toDTO)
                                .orElse(null)
                    );
        }
        
        return layoutRepository.findByEntityTypeAndViewTypeAndIsDefaultTrue(entityType, viewType)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public LayoutDTO createLayout(LayoutDTO dto) {
        // If setting as default, unset other defaults
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            if (dto.getUserId() != null) {
                layoutRepository.findByEntityTypeAndViewTypeAndUserIdAndIsDefaultTrue(
                    dto.getEntityType(), dto.getViewType(), dto.getUserId())
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        layoutRepository.save(existing);
                    });
            } else {
                layoutRepository.findByEntityTypeAndViewTypeAndIsDefaultTrue(
                    dto.getEntityType(), dto.getViewType())
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        layoutRepository.save(existing);
                    });
            }
        }
        
        Layout layout = toEntity(dto);
        layout = layoutRepository.save(layout);
        return toDTO(layout);
    }
    
    public LayoutDTO updateLayout(UUID id, LayoutDTO dto) {
        return layoutRepository.findById(id).map(existing -> {
            // If setting as default, unset other defaults
            if (dto.getIsDefault() != null && dto.getIsDefault() && !existing.getIsDefault()) {
                if (existing.getUserId() != null) {
                    layoutRepository.findByEntityTypeAndViewTypeAndUserIdAndIsDefaultTrue(
                        existing.getEntityType(), existing.getViewType(), existing.getUserId())
                        .ifPresent(other -> {
                            other.setIsDefault(false);
                            layoutRepository.save(other);
                        });
                } else {
                    layoutRepository.findByEntityTypeAndViewTypeAndIsDefaultTrue(
                        existing.getEntityType(), existing.getViewType())
                        .ifPresent(other -> {
                            other.setIsDefault(false);
                            layoutRepository.save(other);
                        });
                }
            }
            
            existing.setLayoutName(dto.getLayoutName());
            existing.setIsDefault(dto.getIsDefault());
            existing.setIsActive(dto.getIsActive());
            try {
                if (dto.getLayoutConfig() != null) {
                    existing.setLayoutConfig(objectMapper.writeValueAsString(dto.getLayoutConfig()));
                }
            } catch (Exception e) {
                // Ignore
            }
            
            existing = layoutRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteLayout(UUID id) {
        layoutRepository.deleteById(id);
    }
    
    private LayoutDTO toDTO(Layout layout) {
        LayoutDTO dto = new LayoutDTO();
        dto.setId(layout.getId());
        dto.setEntityType(layout.getEntityType());
        dto.setViewType(layout.getViewType());
        dto.setUserId(layout.getUserId());
        dto.setLayoutName(layout.getLayoutName());
        try {
            if (layout.getLayoutConfig() != null) {
                dto.setLayoutConfig(objectMapper.readValue(layout.getLayoutConfig(), Object.class));
            }
        } catch (Exception e) {
            // Ignore
        }
        dto.setIsDefault(layout.getIsDefault());
        dto.setIsActive(layout.getIsActive());
        dto.setCreatedBy(layout.getCreatedBy());
        dto.setCreatedAt(layout.getCreatedAt());
        dto.setUpdatedAt(layout.getUpdatedAt());
        return dto;
    }
    
    private Layout toEntity(LayoutDTO dto) {
        Layout layout = new Layout();
        layout.setEntityType(dto.getEntityType());
        layout.setViewType(dto.getViewType());
        layout.setUserId(dto.getUserId());
        layout.setLayoutName(dto.getLayoutName());
        layout.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false);
        layout.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        try {
            if (dto.getLayoutConfig() != null) {
                layout.setLayoutConfig(objectMapper.writeValueAsString(dto.getLayoutConfig()));
            }
        } catch (Exception e) {
            // Ignore
        }
        layout.setCreatedBy(dto.getCreatedBy());
        return layout;
    }
}

