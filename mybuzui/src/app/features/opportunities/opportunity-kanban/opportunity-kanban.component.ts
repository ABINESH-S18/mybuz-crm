import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { OpportunityService } from '../../../core/services/opportunity.service';
import { KanbanBoard, KanbanColumn, Opportunity, UpdateStageRequest } from '../../../core/models/opportunity.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { DialogModule } from 'primeng/dialog';
import { DragDropModule } from 'primeng/dragdrop';
import { FormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-opportunity-kanban',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    ButtonModule,
    ToastModule,
    ProgressSpinnerModule,
    TagModule,
    TooltipModule,
    DialogModule,
    DragDropModule,
    InputTextModule,
    SelectModule
  ],
  providers: [MessageService],
  templateUrl: './opportunity-kanban.component.html',
  styleUrls: ['./opportunity-kanban.component.scss']
})
export class OpportunityKanbanComponent implements OnInit {
  kanbanBoard: KanbanBoard | null = null;
  loading = false;

  constructor(
    private opportunityService: OpportunityService,
    private router: Router,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadKanbanBoard();
  }

  loadKanbanBoard(): void {
    this.loading = true;
    this.opportunityService.getKanbanBoard().subscribe({
      next: (board) => {
        this.kanbanBoard = board;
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

  onDrop(event: any): void {
    // Handle drop on board level if needed
  }

  onCardDrop(event: any, targetStage: string): void {
    // PrimeNG drag-drop event structure
    const opportunityId = event.dragData || event.data;
    if (!opportunityId) {
      return;
    }

    // Find the opportunity being moved
    let opportunity: Opportunity | null = null;
    for (const column of this.kanbanBoard!.columns) {
      const opp = column.opportunities.find(o => o.id === opportunityId);
      if (opp) {
        opportunity = opp;
        break;
      }
    }

    if (!opportunity || opportunity.salesStage === targetStage) {
      return;
    }

    // Update the stage
    const updateStage: UpdateStageRequest = {
      salesStage: targetStage,
      probability: this.getDefaultProbability(targetStage)
    };

    this.opportunityService.updateStage(opportunityId, updateStage).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Opportunity stage updated'
        });
        // Reload the board
        this.loadKanbanBoard();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to update opportunity stage'
        });
        // Reload to reset
        this.loadKanbanBoard();
      }
    });
  }

  getDefaultProbability(stage: string): number {
    const stageProbabilities: Record<string, number> = {
      'Prospecting': 10,
      'Qualification': 20,
      'Needs Analysis': 30,
      'Value Proposition': 40,
      'Id. Decision Makers': 50,
      'Perception Analysis': 60,
      'Proposal/Price Quote': 70,
      'Negotiation/Review': 80,
      'Closed Won': 100,
      'Closed Lost': 0
    };
    return stageProbabilities[stage] || 10;
  }

  getProbabilitySeverity(probability: number): TagSeverity {
    if (probability >= 80) return 'success';
    if (probability >= 50) return 'info';
    if (probability >= 25) return 'warn';
    return 'danger';
  }

  viewOpportunity(id: string): void {
    this.router.navigate(['/opportunities', id]);
  }

  navigateToList(): void {
    this.router.navigate(['/opportunities']);
  }
}


