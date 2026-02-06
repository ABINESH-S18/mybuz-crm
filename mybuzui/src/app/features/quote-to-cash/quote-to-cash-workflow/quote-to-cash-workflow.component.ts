import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QuoteToCashService } from '../../../core/services/quote-to-cash.service';
import { ConvertQuoteToOrderRequest, ConvertOrderToInvoiceRequest, ConversionResponse } from '../../../core/models/quote-to-cash.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { StepsModule } from 'primeng/steps';
import { TabsModule } from 'primeng/tabs';

@Component({
  selector: 'app-quote-to-cash-workflow',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ToastModule,
    DialogModule,
    StepsModule,
    TabsModule
  ],
  providers: [MessageService],
  templateUrl: './quote-to-cash-workflow.component.html',
  styleUrls: ['./quote-to-cash-workflow.component.scss']
})
export class QuoteToCashWorkflowComponent implements OnInit {
  activeIndex = 0;
  
  // Quote to Order
  quoteId = '';
  shippingMethod = '';
  paymentMethod = '';
  showQuoteToOrderDialog = false;
  
  // Order to Invoice
  orderId = '';
  paymentTerms = '';
  showOrderToInvoiceDialog = false;
  
  // Quote to Invoice
  quoteToInvoiceId = '';
  showQuoteToInvoiceDialog = false;
  
  conversionHistory: ConversionResponse[] = [];

  shippingMethods = [
    { label: 'Standard Shipping', value: 'Standard' },
    { label: 'Express Shipping', value: 'Express' },
    { label: 'Overnight', value: 'Overnight' },
    { label: 'Pickup', value: 'Pickup' }
  ];

  paymentMethods = [
    { label: 'Credit Card', value: 'Credit Card' },
    { label: 'Bank Transfer', value: 'Bank Transfer' },
    { label: 'Check', value: 'Check' },
    { label: 'Cash', value: 'Cash' },
    { label: 'PayPal', value: 'PayPal' }
  ];

  paymentTermsOptions = [
    { label: 'Net 15', value: 'Net 15' },
    { label: 'Net 30', value: 'Net 30' },
    { label: 'Net 45', value: 'Net 45' },
    { label: 'Net 60', value: 'Net 60' },
    { label: 'Due on Receipt', value: 'Due on Receipt' }
  ];

  constructor(
    private quoteToCashService: QuoteToCashService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    // Initialize workflow
  }

  convertQuoteToOrder(): void {
    if (!this.quoteId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please enter a Quote ID'
      });
      return;
    }

    const request: ConvertQuoteToOrderRequest = {
      quoteId: this.quoteId,
      shippingMethod: this.shippingMethod || undefined,
      paymentMethod: this.paymentMethod || undefined
    };

    this.quoteToCashService.convertQuoteToOrder(request).subscribe({
      next: (response) => {
        if (response.success) {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: response.message || 'Quote converted to order successfully'
          });
          this.conversionHistory.push(response);
          this.showQuoteToOrderDialog = false;
          this.resetQuoteToOrderForm();
        } else {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: response.message || 'Failed to convert quote to order'
          });
        }
      },
      error: (error) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to convert quote to order'
        });
      }
    });
  }

  convertOrderToInvoice(): void {
    if (!this.orderId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please enter an Order ID'
      });
      return;
    }

    const request: ConvertOrderToInvoiceRequest = {
      orderId: this.orderId,
      paymentTerms: this.paymentTerms || undefined
    };

    this.quoteToCashService.convertOrderToInvoice(request).subscribe({
      next: (response) => {
        if (response.success) {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: response.message || 'Order converted to invoice successfully'
          });
          this.conversionHistory.push(response);
          this.showOrderToInvoiceDialog = false;
          this.resetOrderToInvoiceForm();
        } else {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: response.message || 'Failed to convert order to invoice'
          });
        }
      },
      error: (error) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to convert order to invoice'
        });
      }
    });
  }

  convertQuoteToInvoice(): void {
    if (!this.quoteToInvoiceId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please enter a Quote ID'
      });
      return;
    }

    const request: ConvertOrderToInvoiceRequest = {
      orderId: '', // Not needed for direct conversion
      paymentTerms: this.paymentTerms || undefined
    };

    this.quoteToCashService.convertQuoteToInvoice(this.quoteToInvoiceId, request).subscribe({
      next: (response) => {
        if (response.success) {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: response.message || 'Quote converted to invoice successfully'
          });
          this.conversionHistory.push(response);
          this.showQuoteToInvoiceDialog = false;
          this.resetQuoteToInvoiceForm();
        } else {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: response.message || 'Failed to convert quote to invoice'
          });
        }
      },
      error: (error) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to convert quote to invoice'
        });
      }
    });
  }

  resetQuoteToOrderForm(): void {
    this.quoteId = '';
    this.shippingMethod = '';
    this.paymentMethod = '';
  }

  resetOrderToInvoiceForm(): void {
    this.orderId = '';
    this.paymentTerms = '';
  }

  resetQuoteToInvoiceForm(): void {
    this.quoteToInvoiceId = '';
    this.paymentTerms = '';
  }
}


