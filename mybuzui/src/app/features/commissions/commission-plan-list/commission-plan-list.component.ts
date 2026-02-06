import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CommissionService } from '../../../core/services/commission.service';
import { CommissionPlan, COMMISSION_PLAN_TYPES } from '../../../core/models/commission.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TagModule } from 'primeng/tag';
import { CommissionPlanFormComponent } from '../commission-plan-form/commission-plan-form.component';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-commission-plan-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    TagModule,
    CommissionPlanFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './commission-plan-list.component.html',
  styleUrls: ['./commission-plan-list.component.scss']
})
export class CommissionPlanListComponent implements OnInit {
  plans: CommissionPlan[] = [];
  loading = false;
  showCreateDialog = false;
  selectedPlan: CommissionPlan | null = null;

  constructor(
    private commissionService: CommissionService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadPlans();
  }

  loadPlans(): void {
    this.loading = true;
    this.commissionService.getAllPlans().subscribe({
      next: (plans) => {
        this.plans = plans;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load commission plans'
        });
      }
    });
  }

  editPlan(plan: CommissionPlan): void {
    this.selectedPlan = plan;
    this.showCreateDialog = true;
  }

  onPlanSaved(): void {
    this.showCreateDialog = false;
    this.loadPlans();
  }

  resetForm(): void {
    this.selectedPlan = null;
  }

  getPlanTypeSeverity(type?: string): TagSeverity {
    if (type === 'Tiered') return 'info';
    if (type === 'Quota-Based') return 'warn';
    return 'success';
  }
}


