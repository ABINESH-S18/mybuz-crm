import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RevenueRecognitionService } from '../../../core/services/revenue-recognition.service';
import { RevenueRecognitionSchedule, RevenueSummary } from '../../../core/models/revenue-recognition.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { DatePickerModule } from 'primeng/datepicker';
import { InputTextModule } from 'primeng/inputtext';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-revenue-summary',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    ButtonModule,
    TableModule,
    DatePickerModule,
    InputTextModule,
    TagModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './revenue-summary.component.html',
  styleUrls: ['./revenue-summary.component.scss']
})
export class RevenueSummaryComponent implements OnInit {
  summary: RevenueSummary | null = null;
  loading = false;
  startDate: Date | null = null;
  endDate: Date | null = null;
  accountId = '';

  constructor(
    private revenueService: RevenueRecognitionService,
    private messageService: MessageService
  ) {
    const today = new Date();
    this.endDate = today;
    this.startDate = new Date(today.getFullYear(), today.getMonth() - 1, 1);
  }

  ngOnInit(): void {
    this.loadSummary();
  }

  loadSummary(): void {
    if (!this.startDate || !this.endDate) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please select start and end dates'
      });
      return;
    }

    this.loading = true;
    const startDateStr = this.startDate.toISOString().split('T')[0];
    const endDateStr = this.endDate.toISOString().split('T')[0];

    this.revenueService.getRevenueSummary(
      startDateStr,
      endDateStr,
      this.accountId || undefined
    ).subscribe({
      next: (summary) => {
        this.summary = summary;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load revenue summary'
        });
      }
    });
  }

  getRecognitionRate(): number {
    if (!this.summary || !this.summary.totalRevenue) return 0;
    return (this.summary.recognizedRevenue / this.summary.totalRevenue) * 100;
  }
}


