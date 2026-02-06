import { Component, OnInit, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { InvoiceService } from '../../../core/services/invoice.service';
import { Invoice, Payment, PAYMENT_METHODS } from '../../../core/models/invoice.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-invoice-detail',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TagModule,
    TableModule,
    DialogModule,
    InputNumberModule,
    DatePickerModule,
    SelectModule,
    InputTextModule,
    TextareaModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe, FormBuilder],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  templateUrl: './invoice-detail.component.html',
  styleUrls: ['./invoice-detail.component.scss']
})
export class InvoiceDetailComponent implements OnInit {
  invoice: Invoice | null = null;
  loading = false;
  showPaymentDialog = false;
  paymentLoading = false;
  paymentForm: FormGroup;

  paymentMethodOptions = PAYMENT_METHODS.map(method => ({ label: method, value: method }));

  constructor(
    private route: ActivatedRoute,
    private invoiceService: InvoiceService,
    private messageService: MessageService,
    private fb: FormBuilder
  ) {
    this.paymentForm = this.fb.group({
      amount: [null, [Validators.required, Validators.min(0.01)]],
      paymentDate: [new Date(), [Validators.required]],
      paymentMethod: [''],
      referenceNumber: [''],
      notes: ['']
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadInvoice(id);
    }
  }

  loadInvoice(id: string): void {
    this.loading = true;
    this.invoiceService.getInvoiceById(id).subscribe({
      next: (invoice) => {
        this.invoice = invoice;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load invoice'
        });
      }
    });
  }

  editInvoice(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit invoice:', this.invoice);
  }

  onPaymentSubmit(): void {
    if (this.paymentForm.valid && this.invoice?.id) {
      this.paymentLoading = true;
      const paymentData = {
        ...this.paymentForm.value,
        paymentDate: this.paymentForm.value.paymentDate.toISOString().split('T')[0]
      };

      this.invoiceService.addPayment(this.invoice.id, paymentData).subscribe({
        next: () => {
          this.paymentLoading = false;
          this.showPaymentDialog = false;
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Payment added successfully'
          });
          this.loadInvoice(this.invoice!.id!);
        },
        error: () => {
          this.paymentLoading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to add payment'
          });
        }
      });
    }
  }

  resetPaymentForm(): void {
    this.paymentForm.reset({
      amount: null,
      paymentDate: new Date(),
      paymentMethod: '',
      referenceNumber: '',
      notes: ''
    });
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Paid') return 'success';
    if (status === 'Sent' || status === 'Partially Paid') return 'info';
    if (status === 'Overdue') return 'danger';
    if (status === 'Cancelled') return 'secondary';
    return 'warn';
  }

  isOverdue(): boolean {
    if (this.invoice?.dueDate && this.invoice.status !== 'Paid' && this.invoice.status !== 'Cancelled') {
      const dueDate = new Date(this.invoice.dueDate);
      const today = new Date();
      return dueDate < today;
    }
    return false;
  }
}


