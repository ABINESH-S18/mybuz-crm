import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { SurveyService } from '../../../core/services/survey.service';
import { Survey, Question, SurveyStatus, QuestionType } from '../../../core/models/survey.model';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ToggleSwitchModule } from 'primeng/toggleswitch';
import { DatePickerModule } from 'primeng/datepicker';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-survey-builder',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ToggleSwitchModule,
    DatePickerModule,
    ToastModule
  ],
  templateUrl: './survey-builder.component.html',
  styleUrls: ['./survey-builder.component.scss'],
  providers: [MessageService]
})
export class SurveyBuilderComponent implements OnInit {
  survey: Survey = {
    title: '',
    status: SurveyStatus.DRAFT,
    isAnonymous: false,
    allowMultipleResponses: false,
    questions: []
  };
  
  questions: Question[] = [];
  loading = false;
  saving = false;
  surveyId?: string;
  userId: string = '';
  
  questionTypes = Object.values(QuestionType);
  
  displayQuestionDialog = false;
  selectedQuestion?: Question;
  questionIndex = -1;

  constructor(
    private surveyService: SurveyService,
    private route: ActivatedRoute,
    private router: Router,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.survey.createdBy = this.userId;
    
    this.route.params.subscribe(params => {
      this.surveyId = params['id'];
      if (this.surveyId) {
        this.loadSurvey();
      }
    });
  }

  loadSurvey(): void {
    if (!this.surveyId) return;
    
    this.loading = true;
    this.surveyService.getSurveyById(this.surveyId).subscribe({
      next: (survey) => {
        this.survey = survey;
        this.questions = survey.questions || [];
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load survey'
        });
        this.loading = false;
      }
    });
  }

  addQuestion(): void {
    this.selectedQuestion = {
      surveyId: this.surveyId || '',
      questionText: '',
      questionType: QuestionType.TEXT,
      isRequired: false,
      displayOrder: this.questions.length,
      options: []
    };
    this.questionIndex = -1;
    this.displayQuestionDialog = true;
  }

  editQuestion(question: Question, index: number): void {
    this.selectedQuestion = { ...question };
    this.questionIndex = index;
    this.displayQuestionDialog = true;
  }

  deleteQuestion(index: number): void {
    if (confirm('Delete this question?')) {
      this.questions.splice(index, 1);
      // Update display orders
      this.questions.forEach((q, i) => q.displayOrder = i);
    }
  }

  moveQuestionUp(index: number): void {
    if (index > 0) {
      [this.questions[index], this.questions[index - 1]] = 
        [this.questions[index - 1], this.questions[index]];
      this.questions.forEach((q, i) => q.displayOrder = i);
    }
  }

  moveQuestionDown(index: number): void {
    if (index < this.questions.length - 1) {
      [this.questions[index], this.questions[index + 1]] = 
        [this.questions[index + 1], this.questions[index]];
      this.questions.forEach((q, i) => q.displayOrder = i);
    }
  }

  saveQuestion(): void {
    if (!this.selectedQuestion) return;
    
    if (this.questionIndex >= 0) {
      this.questions[this.questionIndex] = { ...this.selectedQuestion };
    } else {
      this.selectedQuestion.displayOrder = this.questions.length;
      this.questions.push({ ...this.selectedQuestion });
    }
    
    this.displayQuestionDialog = false;
    this.selectedQuestion = undefined;
  }

  saveSurvey(): void {
    if (!this.survey.title) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Survey title is required'
      });
      return;
    }
    
    this.saving = true;
    this.survey.questions = this.questions;
    
    const observable = this.surveyId
      ? this.surveyService.updateSurvey(this.surveyId, this.survey)
      : this.surveyService.createSurvey(this.survey);
    
    observable.subscribe({
      next: (saved) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Survey saved successfully'
        });
        this.surveyId = saved.id;
        this.survey = saved;
        this.saving = false;
        if (!this.surveyId) {
          this.router.navigate(['/surveys', saved.id, 'edit']);
        }
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save survey'
        });
        this.saving = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/surveys']);
  }
}


