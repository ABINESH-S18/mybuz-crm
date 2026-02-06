package com.mybuz.surveys.repository;

import com.mybuz.surveys.model.Survey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, UUID> {
    
    List<Survey> findByCreatedByOrderByCreatedAtDesc(String createdBy);
    
    List<Survey> findByStatus(Survey.SurveyStatus status);
    
    @Query("SELECT s FROM Survey s WHERE s.status = :status AND (s.startDate IS NULL OR s.startDate <= CURRENT_TIMESTAMP) AND (s.endDate IS NULL OR s.endDate >= CURRENT_TIMESTAMP)")
    List<Survey> findActiveSurveys(@Param("status") Survey.SurveyStatus status);
}

