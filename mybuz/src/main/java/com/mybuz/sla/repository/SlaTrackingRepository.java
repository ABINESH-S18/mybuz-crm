package com.mybuz.sla.repository;

import com.mybuz.sla.model.SlaTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SlaTrackingRepository extends JpaRepository<SlaTracking, UUID> {
    
    Optional<SlaTracking> findById(UUID id);
    
    Optional<SlaTracking> findByEntityIdAndEntityType(UUID entityId, String entityType);
    
    @Query("SELECT st FROM SlaTracking st WHERE st.isBreached = true " +
           "AND st.entityType = :entityType")
    List<SlaTracking> findBreachedSlas(@Param("entityType") String entityType);
    
    @Query("SELECT st FROM SlaTracking st WHERE st.firstResponseStatus = 'Pending' " +
           "AND st.firstResponseDeadline <= :now " +
           "AND st.entityType = :entityType")
    List<SlaTracking> findOverdueFirstResponse(@Param("now") LocalDateTime now, 
                                               @Param("entityType") String entityType);
    
    @Query("SELECT st FROM SlaTracking st WHERE st.resolutionStatus = 'Pending' " +
           "AND st.resolutionDeadline <= :now " +
           "AND st.entityType = :entityType")
    List<SlaTracking> findOverdueResolution(@Param("now") LocalDateTime now, 
                                            @Param("entityType") String entityType);
    
    @Query("SELECT st FROM SlaTracking st WHERE st.firstResponseDeadline BETWEEN :start AND :end " +
           "AND st.entityType = :entityType")
    List<SlaTracking> findUpcomingDeadlines(@Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end,
                                            @Param("entityType") String entityType);
}

