package com.mybuz.surveys.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.surveys.dto.QuestionDTO;
import com.mybuz.surveys.dto.SurveyDTO;
import com.mybuz.surveys.model.Question;
import com.mybuz.surveys.model.Survey;
import com.mybuz.surveys.repository.QuestionRepository;
import com.mybuz.surveys.repository.SurveyRepository;
import com.mybuz.surveys.repository.SurveyResponseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SurveyService {
    
    @Autowired
    private SurveyRepository surveyRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private SurveyResponseRepository surveyResponseRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<SurveyDTO> getAllSurveys() {
        return surveyRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<SurveyDTO> getSurveysByCreator(String createdBy) {
        return surveyRepository.findByCreatedByOrderByCreatedAtDesc(createdBy)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<SurveyDTO> getActiveSurveys() {
        return surveyRepository.findActiveSurveys(Survey.SurveyStatus.ACTIVE)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public SurveyDTO getSurveyById(UUID id) {
        return surveyRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public SurveyDTO createSurvey(SurveyDTO dto) {
        Survey survey = toEntity(dto);
        surveyRepository.save(survey);
        
        // Save questions if provided
        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            List<Question> questions = dto.getQuestions().stream()
                    .map(qDto -> toQuestionEntity(qDto, survey.getId()))
                    .collect(Collectors.toList());
            questionRepository.saveAll(questions);
        }
        
        return toDTO(survey);
    }
    
    public SurveyDTO updateSurvey(UUID id, SurveyDTO dto) {
        return surveyRepository.findById(id).map(existing -> {
            existing.setTitle(dto.getTitle());
            existing.setDescription(dto.getDescription());
            existing.setStatus(dto.getStatus());
            existing.setIsAnonymous(dto.getIsAnonymous());
            existing.setAllowMultipleResponses(dto.getAllowMultipleResponses());
            existing.setStartDate(dto.getStartDate());
            existing.setEndDate(dto.getEndDate());
            existing.setThankYouMessage(dto.getThankYouMessage());
            existing.setRedirectUrl(dto.getRedirectUrl());
            
            existing = surveyRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteSurvey(UUID id) {
        questionRepository.deleteBySurveyId(id);
        surveyRepository.deleteById(id);
    }
    
    private SurveyDTO toDTO(Survey survey) {
        SurveyDTO dto = new SurveyDTO();
        dto.setId(survey.getId());
        dto.setTitle(survey.getTitle());
        dto.setDescription(survey.getDescription());
        dto.setStatus(survey.getStatus());
        dto.setIsAnonymous(survey.getIsAnonymous());
        dto.setAllowMultipleResponses(survey.getAllowMultipleResponses());
        dto.setStartDate(survey.getStartDate());
        dto.setEndDate(survey.getEndDate());
        dto.setThankYouMessage(survey.getThankYouMessage());
        dto.setRedirectUrl(survey.getRedirectUrl());
        dto.setCreatedBy(survey.getCreatedBy());
        dto.setCreatedAt(survey.getCreatedAt());
        dto.setUpdatedAt(survey.getUpdatedAt());
        
        // Load questions
        List<Question> questions = questionRepository.findBySurveyIdOrderByDisplayOrderAsc(survey.getId());
        dto.setQuestions(questions.stream()
                .map(this::questionToDTO)
                .collect(Collectors.toList()));
        
        // Load response counts
        dto.setResponseCount(surveyResponseRepository.countBySurveyId(survey.getId()));
        dto.setCompleteResponseCount(surveyResponseRepository.countCompleteBySurveyId(survey.getId()));
        
        return dto;
    }
    
    private Survey toEntity(SurveyDTO dto) {
        Survey survey = new Survey();
        survey.setTitle(dto.getTitle());
        survey.setDescription(dto.getDescription());
        survey.setStatus(dto.getStatus() != null ? dto.getStatus() : Survey.SurveyStatus.DRAFT);
        survey.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : false);
        survey.setAllowMultipleResponses(dto.getAllowMultipleResponses() != null ? dto.getAllowMultipleResponses() : false);
        survey.setStartDate(dto.getStartDate());
        survey.setEndDate(dto.getEndDate());
        survey.setThankYouMessage(dto.getThankYouMessage());
        survey.setRedirectUrl(dto.getRedirectUrl());
        survey.setCreatedBy(dto.getCreatedBy());
        return survey;
    }
    
    private QuestionDTO questionToDTO(Question question) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setSurveyId(question.getSurveyId());
        dto.setQuestionText(question.getQuestionText());
        dto.setQuestionType(question.getQuestionType());
        dto.setIsRequired(question.getIsRequired());
        dto.setDisplayOrder(question.getDisplayOrder());
        try {
            if (question.getOptions() != null) {
                dto.setOptions(objectMapper.readValue(question.getOptions(), new TypeReference<List<String>>() {}));
            }
            if (question.getValidationRules() != null) {
                dto.setValidationRules(objectMapper.readValue(question.getValidationRules(), Object.class));
            }
        } catch (Exception e) {
            // Ignore
        }
        return dto;
    }
    
    private Question toQuestionEntity(QuestionDTO dto, UUID surveyId) {
        Question question = new Question();
        question.setSurveyId(surveyId);
        question.setQuestionText(dto.getQuestionText());
        question.setQuestionType(dto.getQuestionType());
        question.setIsRequired(dto.getIsRequired() != null ? dto.getIsRequired() : false);
        question.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        try {
            if (dto.getOptions() != null) {
                question.setOptions(objectMapper.writeValueAsString(dto.getOptions()));
            }
            if (dto.getValidationRules() != null) {
                question.setValidationRules(objectMapper.writeValueAsString(dto.getValidationRules()));
            }
        } catch (Exception e) {
            // Ignore
        }
        return question;
    }
}

