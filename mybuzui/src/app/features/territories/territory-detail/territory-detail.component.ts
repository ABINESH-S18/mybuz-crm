import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { TerritoryService } from '../../../core/services/territory.service';
import { Territory, TerritoryAssignment, ASSIGNMENT_TYPES } from '../../../core/models/territory.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';

@Component({
  selector: 'app-territory-detail',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TableModule,
    DialogModule,
    InputTextModule,
    SelectModule,
    DatePickerModule,
    ToastModule,
    TagModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './territory-detail.component.html',
  styleUrls: ['./territory-detail.component.scss']
})
export class TerritoryDetailComponent implements OnInit {
  territory: Territory | null = null;
  assignments: TerritoryAssignment[] = [];
  childTerritories: Territory[] = [];
  loading = false;
  showAssignmentDialog = false;
  assignmentForm: Partial<TerritoryAssignment> = {};

  assignmentTypeOptions = ASSIGNMENT_TYPES.map(t => ({ label: t, value: t }));

  validFrom: Date | null = null;
  validTo: Date | null = null;

  constructor(
    private route: ActivatedRoute,
    private territoryService: TerritoryService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadTerritory(id);
      this.loadAssignments(id);
      this.loadChildTerritories(id);
    }
  }

  loadTerritory(id: string): void {
    this.loading = true;
    this.territoryService.getTerritoryById(id).subscribe({
      next: (territory) => {
        this.territory = territory;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load territory'
        });
      }
    });
  }

  loadAssignments(territoryId: string): void {
    this.territoryService.getTerritoryAssignments(territoryId).subscribe({
      next: (assignments) => {
        this.assignments = assignments;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load assignments'
        });
      }
    });
  }

  loadChildTerritories(territoryId: string): void {
    this.territoryService.getChildTerritories(territoryId).subscribe({
      next: (children) => {
        this.childTerritories = children;
      },
      error: () => {
        // Not all territories have children, so this is not always an error
      }
    });
  }

  addAssignment(): void {
    this.assignmentForm = {
      assignmentType: 'Primary'
    };
    this.validFrom = null;
    this.validTo = null;
    this.showAssignmentDialog = true;
  }

  saveAssignment(): void {
    if (!this.territory?.id || !this.assignmentForm.userId || !this.assignmentForm.assignmentType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    const assignmentToSave: TerritoryAssignment = {
      ...this.assignmentForm,
      validFrom: this.validFrom ? this.validFrom.toISOString().split('T')[0] : undefined,
      validTo: this.validTo ? this.validTo.toISOString().split('T')[0] : undefined
    } as TerritoryAssignment;

    this.territoryService.assignUser(this.territory.id, assignmentToSave).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'User assigned successfully'
        });
        this.showAssignmentDialog = false;
        this.loadAssignments(this.territory!.id!);
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to assign user'
        });
      }
    });
  }

  getTypeSeverity(type?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (type === 'Geographic') return 'info';
    if (type === 'Account-Based') return 'success';
    if (type === 'Industry-Based') return 'warn';
    return 'secondary';
  }
}


