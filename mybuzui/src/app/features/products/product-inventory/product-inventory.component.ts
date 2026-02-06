import { Component, Input, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductCatalogService } from '../../../core/services/product-catalog.service';
import { InventoryMovement, MOVEMENT_TYPES, REFERENCE_TYPES } from '../../../core/models/product-catalog.model';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { InputNumberModule } from 'primeng/inputnumber';
import { SelectModule } from 'primeng/select';
import { DialogModule } from 'primeng/dialog';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { TagModule } from 'primeng/tag';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-product-inventory',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    InputNumberModule,
    SelectModule,
    DialogModule,
    ToastModule,
    TagModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './product-inventory.component.html',
  styleUrls: ['./product-inventory.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductInventoryComponent implements OnInit {
  @Input() productId!: string;
  @Input() variantId?: string;

  movements: InventoryMovement[] = [];
  loading = false;
  showMovementDialog = false;
  movementForm: Partial<InventoryMovement> = {};

  movementTypeOptions = MOVEMENT_TYPES.map(t => ({ label: t, value: t }));
  referenceTypeOptions = REFERENCE_TYPES.map(t => ({ label: t, value: t }));

  constructor(
    private catalogService: ProductCatalogService,
    private messageService: MessageService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    if (this.productId) {
      this.loadInventoryHistory();
    }
  }

  loadInventoryHistory(): void {
    this.loading = true;
    this.catalogService.getInventoryHistory(this.productId, this.variantId).subscribe({
      next: (movements) => {
        this.movements = movements;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load inventory history'
        });
        this.cdr.markForCheck();
      }
    });
  }

  addMovement(): void {
    this.movementForm = {
      productId: this.productId,
      variantId: this.variantId,
      movementType: 'Adjustment',
      quantity: 0
    };
    this.showMovementDialog = true;
  }

  saveMovement(): void {
    if (!this.movementForm.movementType || !this.movementForm.quantity) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    this.catalogService.recordInventoryMovement(this.movementForm as InventoryMovement).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Inventory movement recorded successfully'
        });
        this.showMovementDialog = false;
        this.loadInventoryHistory();
        this.cdr.markForCheck();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to record inventory movement'
        });
        this.cdr.markForCheck();
      }
    });
  }

  getMovementTypeSeverity(type?: string): TagSeverity {
    if (type === 'In' || type === 'Return') return 'success';
    if (type === 'Out' || type === 'Transfer') return 'warn';
    if (type === 'Adjustment') return 'info';
    return 'secondary';
  }
}


