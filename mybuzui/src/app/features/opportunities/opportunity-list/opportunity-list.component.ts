import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { OpportunityService } from '../../../core/services/opportunity.service';
import { Opportunity, SALES_STAGES } from '../../../core/models/opportunity.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { OpportunityFormComponent } from '../opportunity-form/opportunity-form.component';
import { TooltipModule } from 'primeng/tooltip';
import { TagModule } from 'primeng/tag';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-opportunity-list',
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
    ConfirmDialogModule,
    OpportunityFormComponent,
    TooltipModule,
    TagModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './opportunity-list.component.html',
  styleUrls: ['./opportunity-list.component.scss']
})
export class OpportunityListComponent implements OnInit {
  opportunities: Opportunity[] = [];
  loading = false;
  searchTerm = '';
  selectedStage: string | null = null;
  showCreateDialog = false;
  selectedOpportunity: Opportunity | null = null;

  stageOptions = SALES_STAGES.map(stage => ({ label: stage, value: stage }));

  constructor(
    private opportunityService: OpportunityService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadOpportunities();
  }

  loadOpportunities(): void {
    this.loading = true;
    this.opportunityService.getAllOpportunities().subscribe({
      next: (opportunities) => {
        this.opportunities = opportunities;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load opportunities'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.opportunityService.getAllOpportunities(this.searchTerm).subscribe({
        next: (opportunities) => {
          this.opportunities = opportunities;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onStageFilter(): void {
    this.loading = true;
    this.opportunityService.getAllOpportunities(undefined, this.selectedStage || undefined).subscribe({
      next: (opportunities) => {
        this.opportunities = opportunities;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editOpportunity(opportunity: Opportunity): void {
    this.selectedOpportunity = opportunity;
    this.showCreateDialog = true;
  }

  confirmDelete(opportunity: Opportunity): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${opportunity.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteOpportunity(opportunity);
      }
    });
  }

  deleteOpportunity(opportunity: Opportunity): void {
    if (opportunity.id) {
      this.opportunityService.deleteOpportunity(opportunity.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Opportunity deleted successfully'
          });
          this.loadOpportunities();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete opportunity'
          });
        }
      });
    }
  }

  onOpportunitySaved(): void {
    this.showCreateDialog = false;
    this.loadOpportunities();
  }

  resetForm(): void {
    this.selectedOpportunity = null;
  }

  getStageSeverity(stage: string): TagSeverity {
    if (stage === 'Closed Won') return 'success';
    if (stage === 'Closed Lost') return 'danger';
    if (stage.includes('Proposal') || stage.includes('Negotiation')) return 'warn';
    return 'info';
  }
}


