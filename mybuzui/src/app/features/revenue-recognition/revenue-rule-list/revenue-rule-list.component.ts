import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { RevenueRecognitionService } from '../../../core/services/revenue-recognition.service';
import { RevenueRecognitionRule } from '../../../core/models/revenue-recognition.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { RevenueRuleFormComponent } from '../revenue-rule-form/revenue-rule-form.component';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-revenue-rule-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    ToastModule,
    DialogModule,
    TagModule,
    TooltipModule,
    RevenueRuleFormComponent
  ],
  providers: [MessageService],
  templateUrl: './revenue-rule-list.component.html',
  styleUrls: ['./revenue-rule-list.component.scss']
})
export class RevenueRuleListComponent implements OnInit {
  rules: RevenueRecognitionRule[] = [];
  loading = false;
  searchTerm = '';
  showCreateDialog = false;
  selectedRule: RevenueRecognitionRule | null = null;

  constructor(
    private revenueService: RevenueRecognitionService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadRules();
  }

  loadRules(): void {
    this.loading = true;
    this.revenueService.getAllRules().subscribe({
      next: (rules) => {
        this.rules = rules;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load revenue recognition rules'
        });
      }
    });
  }

  editRule(rule: RevenueRecognitionRule): void {
    this.selectedRule = rule;
    this.showCreateDialog = true;
  }

  onRuleSaved(): void {
    this.showCreateDialog = false;
    this.loadRules();
  }

  resetForm(): void {
    this.selectedRule = null;
  }

  getRecognitionTypeSeverity(type?: string): TagSeverity {
    if (type === 'Immediate') return 'success';
    if (type === 'Time-Based') return 'info';
    if (type === 'Milestone-Based') return 'warn';
    if (type === 'Percentage-Based') return 'secondary';
    return 'secondary';
  }
}


