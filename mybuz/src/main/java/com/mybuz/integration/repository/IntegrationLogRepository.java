package com.mybuz.integration.repository;

import com.mybuz.integration.model.IntegrationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface IntegrationLogRepository extends JpaRepository<IntegrationLog, UUID> {
    
    List<IntegrationLog> findByIntegrationIdOrderByCreatedAtDesc(UUID integrationId);
    
    @Query("SELECT l FROM IntegrationLog l WHERE l.integrationId = :integrationId AND l.logType = :logType ORDER BY l.createdAt DESC")
    List<IntegrationLog> findByIntegrationIdAndLogType(@Param("integrationId") UUID integrationId, 
                                                         @Param("logType") String logType);
    
    @Query("SELECT l FROM IntegrationLog l WHERE l.integrationId = :integrationId AND l.createdAt >= :since ORDER BY l.createdAt DESC")
    List<IntegrationLog> findByIntegrationIdSince(@Param("integrationId") UUID integrationId, 
                                                    @Param("since") LocalDateTime since);
}

