package com.mybuz.surveys.controller;

import com.mybuz.surveys.dto.QuestionDTO;
import com.mybuz.surveys.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/surveys/{surveyId}/questions")
//@CrossOrigin(origins = "*")
public class QuestionController {
    
    @Autowired
    private QuestionService questionService;
    
    @GetMapping
    public ResponseEntity<List<QuestionDTO>> getQuestionsBySurvey(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(questionService.getQuestionsBySurvey(surveyId));
    }
    
    @PostMapping
    public ResponseEntity<QuestionDTO> createQuestion(
            @PathVariable UUID surveyId,
            @Valid @RequestBody QuestionDTO dto) {
        dto.setSurveyId(surveyId);
        QuestionDTO created = questionService.createQuestion(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<QuestionDTO> updateQuestion(
            @PathVariable UUID surveyId,
            @PathVariable UUID id,
            @Valid @RequestBody QuestionDTO dto) {
        dto.setSurveyId(surveyId);
        QuestionDTO updated = questionService.updateQuestion(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
}

