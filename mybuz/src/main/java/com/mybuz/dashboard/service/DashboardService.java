package com.mybuz.dashboard.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.dashboard.dto.DashboardDTO;
import com.mybuz.dashboard.dto.WidgetDTO;
import com.mybuz.dashboard.model.Dashboard;
import com.mybuz.dashboard.model.DashboardWidget;
import com.mybuz.dashboard.repository.DashboardRepository;
import com.mybuz.dashboard.repository.DashboardWidgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DashboardService {
    
    @Autowired
    private DashboardRepository dashboardRepository;
    
    @Autowired
    private DashboardWidgetRepository widgetRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private WidgetDataService widgetDataService;
    
    public List<DashboardDTO> getUserDashboards(String userId) {
        return dashboardRepository.findByUserIdAndIsActiveTrueOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<DashboardDTO> getSharedDashboards() {
        return dashboardRepository.findByIsSharedTrueAndIsActiveTrueOrderByDashboardNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<DashboardDTO> getDashboardById(UUID id, String userId) {
        return dashboardRepository.findById(id)
                .filter(d -> d.getUserId().equals(userId) || d.getIsShared())
                .map(this::toDTOWithWidgets);
    }
    
    public Optional<DashboardDTO> getDefaultDashboard(String userId) {
        return dashboardRepository.findByUserIdAndIsDefaultTrueAndIsActiveTrue(userId)
                .map(this::toDTOWithWidgets);
    }
    
    public DashboardDTO createDashboard(DashboardDTO dto) {
        // If setting as default, clear other defaults for this user
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            dashboardRepository.clearDefaultForUser(dto.getUserId());
        }
        
        Dashboard dashboard = toEntity(dto);
        dashboard = dashboardRepository.save(dashboard);
        
        // Save widgets if provided
        if (dto.getWidgets() != null && !dto.getWidgets().isEmpty()) {
            saveWidgets(dashboard.getId(), dto.getWidgets());
        }
        
        return toDTOWithWidgets(dashboard);
    }
    
    public Optional<DashboardDTO> updateDashboard(UUID id, DashboardDTO dto, String userId) {
        return dashboardRepository.findById(id)
                .filter(d -> d.getUserId().equals(userId))
                .map(existing -> {
                    // If setting as default, clear other defaults
                    if (dto.getIsDefault() != null && dto.getIsDefault() && !existing.getIsDefault()) {
                        dashboardRepository.clearDefaultForUser(userId);
                    }
                    
                    existing.setDashboardName(dto.getDashboardName());
                    existing.setDescription(dto.getDescription());
                    existing.setLayoutConfig(dto.getLayoutConfig());
                    existing.setWidgetConfigs(dto.getWidgetConfigs());
                    existing.setRefreshInterval(dto.getRefreshInterval());
                    existing.setIsDefault(dto.getIsDefault());
                    existing.setIsShared(dto.getIsShared());
                    existing.setIsActive(dto.getIsActive());
                    
                    existing = dashboardRepository.save(existing);
                    
                    // Update widgets if provided
                    if (dto.getWidgets() != null) {
                        widgetRepository.deleteByDashboardId(id);
                        saveWidgets(id, dto.getWidgets());
                    }
                    
                    return toDTOWithWidgets(existing);
                });
    }
    
    public void deleteDashboard(UUID id, String userId) {
        dashboardRepository.findById(id)
                .filter(d -> d.getUserId().equals(userId))
                .ifPresent(dashboardRepository::delete);
    }
    
    public DashboardDTO refreshDashboard(UUID id, String userId) {
        DashboardDTO dashboard = getDashboardById(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Dashboard not found"));
        
        // Refresh widget data
        if (dashboard.getWidgets() != null) {
            for (WidgetDTO widget : dashboard.getWidgets()) {
                if (widget.getIsVisible()) {
                    widget.setData(widgetDataService.fetchWidgetData(widget));
                }
            }
        }
        
        return dashboard;
    }
    
    private void saveWidgets(UUID dashboardId, List<WidgetDTO> widgets) {
        for (WidgetDTO widgetDTO : widgets) {
            DashboardWidget widget = new DashboardWidget();
            widget.setDashboardId(dashboardId);
            widget.setWidgetType(widgetDTO.getWidgetType());
            widget.setWidgetTitle(widgetDTO.getWidgetTitle());
            widget.setPositionX(widgetDTO.getPositionX());
            widget.setPositionY(widgetDTO.getPositionY());
            widget.setWidth(widgetDTO.getWidth());
            widget.setHeight(widgetDTO.getHeight());
            widget.setDataSource(widgetDTO.getDataSource());
            widget.setDisplayConfig(widgetDTO.getDisplayConfig());
            widget.setFilterConfig(widgetDTO.getFilterConfig());
            widget.setRefreshInterval(widgetDTO.getRefreshInterval());
            widget.setDisplayOrder(widgetDTO.getDisplayOrder());
            widget.setIsVisible(widgetDTO.getIsVisible());
            widgetRepository.save(widget);
        }
    }
    
    private DashboardDTO toDTO(Dashboard dashboard) {
        DashboardDTO dto = new DashboardDTO();
        dto.setId(dashboard.getId());
        dto.setDashboardName(dashboard.getDashboardName());
        dto.setDescription(dashboard.getDescription());
        dto.setUserId(dashboard.getUserId());
        dto.setLayoutConfig(dashboard.getLayoutConfig());
        dto.setWidgetConfigs(dashboard.getWidgetConfigs());
        dto.setRefreshInterval(dashboard.getRefreshInterval());
        dto.setIsDefault(dashboard.getIsDefault());
        dto.setIsShared(dashboard.getIsShared());
        dto.setIsActive(dashboard.getIsActive());
        dto.setCreatedAt(dashboard.getCreatedAt());
        dto.setUpdatedAt(dashboard.getUpdatedAt());
        return dto;
    }
    
    private DashboardDTO toDTOWithWidgets(Dashboard dashboard) {
        DashboardDTO dto = toDTO(dashboard);
        
        List<DashboardWidget> widgets = widgetRepository.findByDashboardIdOrderByDisplayOrderAsc(dashboard.getId());
        List<WidgetDTO> widgetDTOs = widgets.stream()
                .map(this::widgetToDTO)
                .collect(Collectors.toList());
        
        dto.setWidgets(widgetDTOs);
        return dto;
    }
    
    private WidgetDTO widgetToDTO(DashboardWidget widget) {
        WidgetDTO dto = new WidgetDTO();
        dto.setId(widget.getId());
        dto.setDashboardId(widget.getDashboardId());
        dto.setWidgetType(widget.getWidgetType());
        dto.setWidgetTitle(widget.getWidgetTitle());
        dto.setPositionX(widget.getPositionX());
        dto.setPositionY(widget.getPositionY());
        dto.setWidth(widget.getWidth());
        dto.setHeight(widget.getHeight());
        dto.setDataSource(widget.getDataSource());
        dto.setDisplayConfig(widget.getDisplayConfig());
        dto.setFilterConfig(widget.getFilterConfig());
        dto.setRefreshInterval(widget.getRefreshInterval());
        dto.setDisplayOrder(widget.getDisplayOrder());
        dto.setIsVisible(widget.getIsVisible());
        dto.setCreatedAt(widget.getCreatedAt());
        dto.setUpdatedAt(widget.getUpdatedAt());
        return dto;
    }
    
    private Dashboard toEntity(DashboardDTO dto) {
        Dashboard dashboard = new Dashboard();
        dashboard.setDashboardName(dto.getDashboardName());
        dashboard.setDescription(dto.getDescription());
        dashboard.setUserId(dto.getUserId());
        dashboard.setLayoutConfig(dto.getLayoutConfig());
        dashboard.setWidgetConfigs(dto.getWidgetConfigs());
        dashboard.setRefreshInterval(dto.getRefreshInterval());
        dashboard.setIsDefault(dto.getIsDefault());
        dashboard.setIsShared(dto.getIsShared());
        dashboard.setIsActive(dto.getIsActive());
        return dashboard;
    }
}

