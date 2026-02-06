package com.mybuz.sla.repository;

import com.mybuz.sla.model.SlaEscalationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SlaEscalationHistoryRepository extends JpaRepository<SlaEscalationHistory, UUID> {
    
    List<SlaEscalationHistory> findByEntityIdOrderByEscalationTimeDesc(UUID entityId);
}

