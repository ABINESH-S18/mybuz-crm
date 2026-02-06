package com.mybuz.surveys.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.surveys.dto.QuestionDTO;
import com.mybuz.surveys.model.Question;
import com.mybuz.surveys.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionService {
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<QuestionDTO> getQuestionsBySurvey(UUID surveyId) {
        return questionRepository.findBySurveyIdOrderByDisplayOrderAsc(surveyId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public QuestionDTO createQuestion(QuestionDTO dto) {
        Question question = toEntity(dto);
        question = questionRepository.save(question);
        return toDTO(question);
    }
    
    public QuestionDTO updateQuestion(UUID id, QuestionDTO dto) {
        return questionRepository.findById(id).map(existing -> {
            existing.setQuestionText(dto.getQuestionText());
            existing.setQuestionType(dto.getQuestionType());
            existing.setIsRequired(dto.getIsRequired());
            existing.setDisplayOrder(dto.getDisplayOrder());
            try {
                if (dto.getOptions() != null) {
                    existing.setOptions(objectMapper.writeValueAsString(dto.getOptions()));
                }
                if (dto.getValidationRules() != null) {
                    existing.setValidationRules(objectMapper.writeValueAsString(dto.getValidationRules()));
                }
            } catch (Exception e) {
                // Ignore
            }
            existing = questionRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteQuestion(UUID id) {
        questionRepository.deleteById(id);
    }
    
    private QuestionDTO toDTO(Question question) {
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
    
    private Question toEntity(QuestionDTO dto) {
        Question question = new Question();
        question.setSurveyId(dto.getSurveyId());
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

