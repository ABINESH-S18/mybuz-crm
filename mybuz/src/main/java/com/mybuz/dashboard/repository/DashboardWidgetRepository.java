package com.mybuz.dashboard.repository;

import com.mybuz.dashboard.model.DashboardWidget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DashboardWidgetRepository extends JpaRepository<DashboardWidget, UUID> {
    
    List<DashboardWidget> findByDashboardIdOrderByDisplayOrderAsc(UUID dashboardId);
    
    void deleteByDashboardId(UUID dashboardId);
}

