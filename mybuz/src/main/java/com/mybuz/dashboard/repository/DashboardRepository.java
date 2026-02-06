package com.mybuz.dashboard.repository;

import com.mybuz.dashboard.model.Dashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DashboardRepository extends JpaRepository<Dashboard, UUID> {
    
    List<Dashboard> findByUserIdAndIsActiveTrueOrderByIsDefaultDescCreatedAtDesc(String userId);
    
    List<Dashboard> findByIsSharedTrueAndIsActiveTrueOrderByDashboardNameAsc();
    
    Optional<Dashboard> findByUserIdAndIsDefaultTrueAndIsActiveTrue(String userId);
    
    @Modifying
    @Query("UPDATE Dashboard d SET d.isDefault = false WHERE d.userId = :userId")
    void clearDefaultForUser(@Param("userId") String userId);
}

