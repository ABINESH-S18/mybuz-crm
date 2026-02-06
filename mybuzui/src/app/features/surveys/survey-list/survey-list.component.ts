import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe, SlicePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ToastModule } from 'primeng/toast';
import { SurveyService } from '../../../core/services/survey.service';
import { Survey, SurveyStatus } from '../../../core/models/survey.model';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';

@Component({
  selector: 'app-survey-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    SelectModule,
    TableModule,
    TagModule,
    ToastModule,
    SlicePipe,
    DatePipe
  ],
  templateUrl: './survey-list.component.html',
  styleUrls: ['./survey-list.component.scss'],
  providers: [MessageService, DatePipe]
})
export class SurveyListComponent implements OnInit {
  surveys: Survey[] = [];
  loading = false;
  userId: string = '';
  selectedStatus: SurveyStatus | null = null;
  statusOptions = Object.values(SurveyStatus).map(status => ({ label: status, value: status }));

  constructor(
    private surveyService: SurveyService,
    private messageService: MessageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadSurveys();
  }

  loadSurveys(): void {
    this.loading = true;
    this.surveyService.getSurveysByCreator(this.userId).subscribe({
      next: (surveys) => {
        this.surveys = surveys;
        if (this.selectedStatus) {
          this.surveys = this.surveys.filter(s => s.status === this.selectedStatus);
        }
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load surveys'
        });
        this.loading = false;
      }
    });
  }

  onStatusChange(): void {
    this.loadSurveys();
  }

  createSurvey(): void {
    this.router.navigate(['/surveys/new']);
  }

  editSurvey(survey: Survey): void {
    this.router.navigate(['/surveys', survey.id, 'edit']);
  }

  viewSurvey(survey: Survey): void {
    this.router.navigate(['/surveys', survey.id]);
  }

  viewResponses(survey: Survey): void {
    this.router.navigate(['/surveys', survey.id, 'responses']);
  }

  deleteSurvey(survey: Survey): void {
    if (confirm(`Delete survey "${survey.title}"?`)) {
      this.surveyService.deleteSurvey(survey.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Survey deleted'
          });
          this.loadSurveys();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete survey'
          });
        }
      });
    }
  }

  getStatusSeverity(status?: SurveyStatus): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    switch (status) {
      case SurveyStatus.ACTIVE:
        return 'success';
      case SurveyStatus.DRAFT:
        return 'warn';
      case SurveyStatus.PAUSED:
        return 'info';
      case SurveyStatus.CLOSED:
        return 'secondary';
      default:
        return 'secondary';
    }
  }
}


