package com.mybuz.surveys.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.surveys.dto.AnswerDTO;
import com.mybuz.surveys.dto.SurveyResponseDTO;
import com.mybuz.surveys.model.Answer;
import com.mybuz.surveys.model.Survey;
import com.mybuz.surveys.model.SurveyResponse;
import com.mybuz.surveys.repository.AnswerRepository;
import com.mybuz.surveys.repository.SurveyRepository;
import com.mybuz.surveys.repository.SurveyResponseRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SurveyResponseService {
    
    @Autowired
    private SurveyResponseRepository responseRepository;
    
    @Autowired
    private AnswerRepository answerRepository;
    
    @Autowired
    private SurveyRepository surveyRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<SurveyResponseDTO> getResponsesBySurvey(UUID surveyId) {
        return responseRepository.findBySurveyIdOrderBySubmittedAtDesc(surveyId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<SurveyResponseDTO> getCompleteResponsesBySurvey(UUID surveyId) {
        return responseRepository.findBySurveyIdAndIsCompleteTrueOrderBySubmittedAtDesc(surveyId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public SurveyResponseDTO submitResponse(SurveyResponseDTO dto, HttpServletRequest request) {
        // Check if survey allows multiple responses
        Survey survey = surveyRepository.findById(dto.getSurveyId()).orElse(null);
        if (survey == null) {
            throw new RuntimeException("Survey not found");
        }
        
        if (!survey.getAllowMultipleResponses() && dto.getRespondentId() != null) {
            Long existingCount = responseRepository.countBySurveyIdAndRespondentId(
                dto.getSurveyId(), dto.getRespondentId());
            if (existingCount > 0) {
                throw new RuntimeException("Multiple responses not allowed for this survey");
            }
        }
        
        SurveyResponse response = toEntity(dto);
        
        // Set request metadata
        if (request != null) {
            response.setIpAddress(getClientIpAddress(request));
            response.setUserAgent(request.getHeader("User-Agent"));
        }
        
        response.setIsComplete(true);
       responseRepository.save(response);
        
        // Save answers
        if (dto.getAnswers() != null) {
            List<Answer> answers = dto.getAnswers().stream()
                    .map(aDto -> toAnswerEntity(aDto, response.getId()))
                    .collect(Collectors.toList());
            answerRepository.saveAll(answers);
        }
        
        return toDTO(response);
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
    
    private SurveyResponseDTO toDTO(SurveyResponse response) {
        SurveyResponseDTO dto = new SurveyResponseDTO();
        dto.setId(response.getId());
        dto.setSurveyId(response.getSurveyId());
        dto.setRespondentId(response.getRespondentId());
        dto.setRespondentEmail(response.getRespondentEmail());
        dto.setRespondentName(response.getRespondentName());
        dto.setIsComplete(response.getIsComplete());
        dto.setSubmittedAt(response.getSubmittedAt());
        dto.setStartedAt(response.getStartedAt());
        dto.setCreatedAt(response.getCreatedAt());
        
        // Load answers
        List<Answer> answers = answerRepository.findByResponseId(response.getId());
        dto.setAnswers(answers.stream()
                .map(this::answerToDTO)
                .collect(Collectors.toList()));
        
        return dto;
    }
    
    private SurveyResponse toEntity(SurveyResponseDTO dto) {
        SurveyResponse response = new SurveyResponse();
        response.setSurveyId(dto.getSurveyId());
        response.setRespondentId(dto.getRespondentId());
        response.setRespondentEmail(dto.getRespondentEmail());
        response.setRespondentName(dto.getRespondentName());
        response.setIsComplete(dto.getIsComplete());
        return response;
    }
    
    private AnswerDTO answerToDTO(Answer answer) {
        AnswerDTO dto = new AnswerDTO();
        dto.setId(answer.getId());
        dto.setResponseId(answer.getResponseId());
        dto.setQuestionId(answer.getQuestionId());
        dto.setAnswerText(answer.getAnswerText());
        try {
            if (answer.getAnswerValue() != null) {
                dto.setAnswerValue(objectMapper.readValue(answer.getAnswerValue(), Object.class));
            }
        } catch (Exception e) {
            // Ignore
        }
        return dto;
    }
    
    private Answer toAnswerEntity(AnswerDTO dto, UUID responseId) {
        Answer answer = new Answer();
        answer.setResponseId(responseId);
        answer.setQuestionId(dto.getQuestionId());
        answer.setAnswerText(dto.getAnswerText());
        try {
            if (dto.getAnswerValue() != null) {
                answer.setAnswerValue(objectMapper.writeValueAsString(dto.getAnswerValue()));
            }
        } catch (Exception e) {
            // Ignore
        }
        return answer;
    }
}

