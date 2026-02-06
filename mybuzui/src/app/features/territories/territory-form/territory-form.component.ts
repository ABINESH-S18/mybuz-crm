import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Territory, TERRITORY_TYPES, TERRITORY_STATUSES } from '../../../core/models/territory.model';
import { TerritoryService } from '../../../core/services/territory.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-territory-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    InputNumberModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './territory-form.component.html',
  styleUrls: ['./territory-form.component.scss']
})
export class TerritoryFormComponent implements OnInit {
  @Input() territory: Territory | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  territoryForm: Partial<Territory> = {};

  typeOptions = TERRITORY_TYPES.map(t => ({ label: t, value: t }));
  statusOptions = TERRITORY_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private territoryService: TerritoryService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.territory) {
      this.territoryForm = { ...this.territory };
    } else {
      this.territoryForm = {
        status: 'Active',
        type: 'Geographic'
      };
    }
  }

  onTypeChange(): void {
    // Clear irrelevant fields when type changes
    if (this.territoryForm.type !== 'Geographic') {
      this.territoryForm.region = undefined;
      this.territoryForm.country = undefined;
      this.territoryForm.state = undefined;
      this.territoryForm.city = undefined;
      this.territoryForm.postalCode = undefined;
    }
    if (this.territoryForm.type !== 'Industry-Based') {
      this.territoryForm.industry = undefined;
    }
  }

  save(): void {
    if (!this.territoryForm.name || !this.territoryForm.type) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    if (this.territory?.id) {
      this.territoryService.updateTerritory(this.territory.id, this.territoryForm).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Territory updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update territory'
          });
        }
      });
    } else {
      this.territoryService.createTerritory(this.territoryForm as Territory).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Territory created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create territory'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


