package com.mybuz.surveys.controller;

import com.mybuz.surveys.dto.SurveyResponseDTO;
import com.mybuz.surveys.service.SurveyResponseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/surveys/{surveyId}/responses")
//@CrossOrigin(origins = "*")
public class SurveyResponseController {
    
    @Autowired
    private SurveyResponseService responseService;
    
    @GetMapping
    public ResponseEntity<List<SurveyResponseDTO>> getResponsesBySurvey(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(responseService.getResponsesBySurvey(surveyId));
    }
    
    @GetMapping("/complete")
    public ResponseEntity<List<SurveyResponseDTO>> getCompleteResponsesBySurvey(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(responseService.getCompleteResponsesBySurvey(surveyId));
    }
    
    @PostMapping
    public ResponseEntity<SurveyResponseDTO> submitResponse(
            @PathVariable UUID surveyId,
            @Valid @RequestBody SurveyResponseDTO dto,
            HttpServletRequest request) {
        dto.setSurveyId(surveyId);
        try {
            SurveyResponseDTO submitted = responseService.submitResponse(dto, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(submitted);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}

