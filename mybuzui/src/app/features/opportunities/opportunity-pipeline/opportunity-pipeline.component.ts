import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { OpportunityService } from '../../../core/services/opportunity.service';
import { Opportunity, SALES_STAGES } from '../../../core/models/opportunity.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { OpportunityFormComponent } from '../opportunity-form/opportunity-form.component';

@Component({
  selector: 'app-opportunity-pipeline',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TagModule,
    ToastModule,
    DialogModule,
    OpportunityFormComponent
  ],
  providers: [MessageService],
  templateUrl: './opportunity-pipeline.component.html',
  styleUrls: ['./opportunity-pipeline.component.scss']
})
export class OpportunityPipelineComponent implements OnInit {
  opportunities: Opportunity[] = [];
  loading = false;
  showCreateDialog = false;
  salesStages = SALES_STAGES;

  constructor(
    private opportunityService: OpportunityService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadPipeline();
  }

  loadPipeline(): void {
    this.loading = true;
    this.opportunityService.getPipeline().subscribe({
      next: (opportunities) => {
        this.opportunities = opportunities;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load pipeline'
        });
      }
    });
  }

  getOpportunitiesByStage(stage: string): Opportunity[] {
    return this.opportunities.filter(opp => opp.salesStage === stage);
  }

  getStageCount(stage: string): number {
    return this.getOpportunitiesByStage(stage).length;
  }

  viewOpportunity(opportunity: Opportunity): void {
    if (opportunity.id) {
      window.location.href = `/opportunities/${opportunity.id}`;
    }
  }

  onOpportunitySaved(): void {
    this.showCreateDialog = false;
    this.loadPipeline();
  }

  resetForm(): void {
    // Reset form if needed
  }
}
