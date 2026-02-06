package com.mybuz.studio.repository;

import com.mybuz.studio.model.Widget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WidgetRepository extends JpaRepository<Widget, UUID> {
    
    List<Widget> findByIsActiveTrueOrderByDisplayNameAsc();
    
    List<Widget> findByWidgetType(Widget.WidgetType widgetType);
    
    Optional<Widget> findByWidgetName(String widgetName);
}

