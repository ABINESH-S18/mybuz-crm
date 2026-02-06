import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Payment, PaymentCreateRequest, PAYMENT_METHODS, PAYMENT_TYPES, PAYMENT_STATUSES } from '../../../core/models/payment.model';
import { PaymentService } from '../../../core/services/payment.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-payment-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    InputNumberModule,
    DatePickerModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './payment-form.component.html',
  styleUrls: ['./payment-form.component.scss']
})
export class PaymentFormComponent implements OnInit {
  @Input() payment: Payment | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  paymentForm: Partial<Payment> = {};
  paymentDate: Date = new Date();

  methodOptions = PAYMENT_METHODS.map(m => ({ label: m, value: m }));
  typeOptions = PAYMENT_TYPES.map(t => ({ label: t, value: t }));
  statusOptions = PAYMENT_STATUSES.map(s => ({ label: s, value: s }));

  showCreditCardFields = false;
  showCheckFields = false;
  showBankFields = false;

  constructor(
    private paymentService: PaymentService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.payment) {
      this.paymentForm = { ...this.payment };
      this.paymentDate = this.payment.paymentDate ? new Date(this.payment.paymentDate) : new Date();
    } else {
      this.paymentForm = {
        status: 'Pending',
        paymentType: 'Full',
        paymentDate: new Date().toISOString().split('T')[0]
      };
      this.paymentDate = new Date();
    }
    this.updateFieldVisibility();
  }

  onMethodChange(): void {
    this.updateFieldVisibility();
    // Clear method-specific fields when method changes
    if (this.paymentForm.paymentMethod !== 'Credit Card') {
      this.paymentForm.creditCardLast4 = undefined;
      this.paymentForm.creditCardType = undefined;
    }
    if (this.paymentForm.paymentMethod !== 'Check') {
      this.paymentForm.checkNumber = undefined;
    }
    if (this.paymentForm.paymentMethod !== 'Bank Transfer' && this.paymentForm.paymentMethod !== 'Wire Transfer') {
      this.paymentForm.bankName = undefined;
    }
  }

  updateFieldVisibility(): void {
    this.showCreditCardFields = this.paymentForm.paymentMethod === 'Credit Card';
    this.showCheckFields = this.paymentForm.paymentMethod === 'Check';
    this.showBankFields = this.paymentForm.paymentMethod === 'Bank Transfer' || 
                         this.paymentForm.paymentMethod === 'Wire Transfer';
  }

  save(): void {
    if (!this.paymentForm.invoiceId || !this.paymentForm.amount || !this.paymentForm.paymentMethod) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    const paymentRequest: PaymentCreateRequest = {
      invoiceId: this.paymentForm.invoiceId,
      orderId: this.paymentForm.orderId,
      accountId: this.paymentForm.accountId,
      contactId: this.paymentForm.contactId,
      amount: this.paymentForm.amount,
      currencyId: this.paymentForm.currencyId,
      paymentDate: this.paymentDate.toISOString().split('T')[0],
      paymentMethod: this.paymentForm.paymentMethod,
      paymentType: this.paymentForm.paymentType,
      referenceNumber: this.paymentForm.referenceNumber,
      bankName: this.paymentForm.bankName,
      checkNumber: this.paymentForm.checkNumber,
      creditCardLast4: this.paymentForm.creditCardLast4,
      creditCardType: this.paymentForm.creditCardType,
      transactionId: this.paymentForm.transactionId,
      notes: this.paymentForm.notes,
      assignedUserId: this.paymentForm.assignedUserId
    };

    if (this.payment?.id) {
      this.paymentService.updatePayment(this.payment.id, this.paymentForm).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Payment updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update payment'
          });
        }
      });
    } else {
      this.paymentService.createPayment(paymentRequest).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Payment created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create payment'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


