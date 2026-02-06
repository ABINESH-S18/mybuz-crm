package com.mybuz.surveys.controller;

import com.mybuz.surveys.dto.SurveyDTO;
import com.mybuz.surveys.service.SurveyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/surveys")
//@CrossOrigin(origins = "*")
public class SurveyController {
    
    @Autowired
    private SurveyService surveyService;
    
    @GetMapping
    public ResponseEntity<List<SurveyDTO>> getAllSurveys() {
        return ResponseEntity.ok(surveyService.getAllSurveys());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<SurveyDTO>> getActiveSurveys() {
        return ResponseEntity.ok(surveyService.getActiveSurveys());
    }
    
    @GetMapping("/creator/{createdBy}")
    public ResponseEntity<List<SurveyDTO>> getSurveysByCreator(@PathVariable String createdBy) {
        return ResponseEntity.ok(surveyService.getSurveysByCreator(createdBy));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SurveyDTO> getSurveyById(@PathVariable UUID id) {
        SurveyDTO survey = surveyService.getSurveyById(id);
        if (survey != null) {
            return ResponseEntity.ok(survey);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<SurveyDTO> createSurvey(@Valid @RequestBody SurveyDTO dto) {
        SurveyDTO created = surveyService.createSurvey(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SurveyDTO> updateSurvey(
            @PathVariable UUID id,
            @Valid @RequestBody SurveyDTO dto) {
        SurveyDTO updated = surveyService.updateSurvey(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSurvey(@PathVariable UUID id) {
        surveyService.deleteSurvey(id);
        return ResponseEntity.noContent().build();
    }
}

