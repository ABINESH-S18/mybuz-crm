package com.mybuz.surveys.repository;

import com.mybuz.surveys.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID> {
    
    List<Question> findBySurveyIdOrderByDisplayOrderAsc(UUID surveyId);
    
    void deleteBySurveyId(UUID surveyId);
}

