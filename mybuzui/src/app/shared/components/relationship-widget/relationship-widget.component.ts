import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { CheckboxModule } from 'primeng/checkbox';
import { TooltipModule } from 'primeng/tooltip';
import { RelationshipService } from '../../../core/services/relationship.service';
import { Relationship, RelationshipStrength } from '../../../core/models/relationship.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-relationship-widget',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    TableModule,
    TagModule,
    CheckboxModule,
    TooltipModule
  ],
  templateUrl: './relationship-widget.component.html',
  styleUrls: ['./relationship-widget.component.scss']
})
export class RelationshipWidgetComponent implements OnInit {
  @Input() entityType: string = '';
  @Input() entityId: string = '';
  @Input() entityName?: string;

  relationships: Relationship[] = [];
  loading = false;
  displayDialog = false;
  
  newRelationship: Relationship = {
    sourceEntityType: '',
    sourceEntityId: '',
    relationshipType: '',
    strength: RelationshipStrength.MEDIUM,
    isBidirectional: false
  };

  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice'];
  relationshipTypes: string[] = ['parent', 'child', 'related', 'partner', 'competitor', 'supplier', 'customer', 'manager', 'reports_to'];
  strengths = Object.values(RelationshipStrength);

  constructor(
    private relationshipService: RelationshipService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.newRelationship.sourceEntityType = this.entityType;
    this.newRelationship.sourceEntityId = this.entityId;
    this.newRelationship.sourceEntityName = this.entityName;
    this.loadRelationships();
  }

  loadRelationships(): void {
    if (!this.entityType || !this.entityId) return;
    
    this.loading = true;
    this.relationshipService.getRelationshipsByEntity(this.entityType, this.entityId).subscribe({
      next: (relationships) => {
        this.relationships = relationships;
        this.loading = false;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load relationships'
        });
        this.loading = false;
      }
    });
  }

  showAddDialog(): void {
    this.newRelationship = {
      sourceEntityType: this.entityType,
      sourceEntityId: this.entityId,
      sourceEntityName: this.entityName,
      relationshipType: '',
      strength: RelationshipStrength.MEDIUM,
      isBidirectional: false
    };
    this.displayDialog = true;
  }

  saveRelationship(): void {
    if (!this.newRelationship.targetEntityType || !this.newRelationship.targetEntityId || !this.newRelationship.relationshipType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill all required fields'
      });
      return;
    }

    this.newRelationship.createdBy = localStorage.getItem('userId') || '';
    
    this.relationshipService.createRelationship(this.newRelationship).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Relationship added successfully'
        });
        this.displayDialog = false;
        this.loadRelationships();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to add relationship'
        });
      }
    });
  }

  deleteRelationship(relationship: Relationship): void {
    if (confirm(`Delete relationship "${relationship.relationshipType}"?`)) {
      this.relationshipService.deleteRelationship(relationship.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Relationship deleted'
          });
          this.loadRelationships();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete relationship'
          });
        }
      });
    }
  }

  getStrengthSeverity(strength?: RelationshipStrength): string {
    switch (strength) {
      case RelationshipStrength.STRONG:
        return 'success';
      case RelationshipStrength.MEDIUM:
        return 'warning';
      case RelationshipStrength.WEAK:
        return 'secondary';
      default:
        return 'secondary';
    }
  }

  resetForm(): void {
    this.newRelationship = {
      sourceEntityType: this.entityType,
      sourceEntityId: this.entityId,
      sourceEntityName: this.entityName,
      relationshipType: '',
      strength: RelationshipStrength.MEDIUM,
      isBidirectional: false
    };
  }
}
