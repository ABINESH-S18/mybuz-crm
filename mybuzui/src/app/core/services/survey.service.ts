import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Survey, Question, SurveyResponse } from '../models/survey.model';

@Injectable({
  providedIn: 'root'
})
export class SurveyService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllSurveys(): Observable<Survey[]> {
    return this.http.get<Survey[]>(`${this.apiUrl}${API_CONFIG.endpoints.surveys.base}`);
  }

  getActiveSurveys(): Observable<Survey[]> {
    return this.http.get<Survey[]>(`${this.apiUrl}${API_CONFIG.endpoints.surveys.active}`);
  }

  getSurveysByCreator(createdBy: string): Observable<Survey[]> {
    return this.http.get<Survey[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.creator}/${createdBy}`
    );
  }

  getSurveyById(id: string): Observable<Survey> {
    return this.http.get<Survey>(`${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${id}`);
  }

  createSurvey(survey: Survey): Observable<Survey> {
    return this.http.post<Survey>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}`,
      survey
    );
  }

  updateSurvey(id: string, survey: Partial<Survey>): Observable<Survey> {
    return this.http.put<Survey>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${id}`,
      survey
    );
  }

  deleteSurvey(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${id}`
    );
  }

  getQuestionsBySurvey(surveyId: string): Observable<Question[]> {
    return this.http.get<Question[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/questions`
    );
  }

  createQuestion(surveyId: string, question: Question): Observable<Question> {
    return this.http.post<Question>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/questions`,
      question
    );
  }

  updateQuestion(surveyId: string, id: string, question: Partial<Question>): Observable<Question> {
    return this.http.put<Question>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/questions/${id}`,
      question
    );
  }

  deleteQuestion(surveyId: string, id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/questions/${id}`
    );
  }

  getResponsesBySurvey(surveyId: string): Observable<SurveyResponse[]> {
    return this.http.get<SurveyResponse[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/responses`
    );
  }

  getCompleteResponsesBySurvey(surveyId: string): Observable<SurveyResponse[]> {
    return this.http.get<SurveyResponse[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/responses/complete`
    );
  }

  submitResponse(surveyId: string, response: SurveyResponse): Observable<SurveyResponse> {
    return this.http.post<SurveyResponse>(
      `${this.apiUrl}${API_CONFIG.endpoints.surveys.base}/${surveyId}/responses`,
      response
    );
  }
}


