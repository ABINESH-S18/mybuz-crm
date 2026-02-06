package com.mybuz.surveys.repository;

import com.mybuz.surveys.model.SurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, UUID> {
    
    List<SurveyResponse> findBySurveyIdOrderBySubmittedAtDesc(UUID surveyId);
    
    List<SurveyResponse> findBySurveyIdAndIsCompleteTrueOrderBySubmittedAtDesc(UUID surveyId);
    
    @Query("SELECT COUNT(r) FROM SurveyResponse r WHERE r.surveyId = :surveyId")
    Long countBySurveyId(@Param("surveyId") UUID surveyId);
    
    @Query("SELECT COUNT(r) FROM SurveyResponse r WHERE r.surveyId = :surveyId AND r.isComplete = true")
    Long countCompleteBySurveyId(@Param("surveyId") UUID surveyId);
    
    @Query("SELECT COUNT(r) FROM SurveyResponse r WHERE r.surveyId = :surveyId AND r.respondentId = :respondentId")
    Long countBySurveyIdAndRespondentId(@Param("surveyId") UUID surveyId, @Param("respondentId") String respondentId);
}

