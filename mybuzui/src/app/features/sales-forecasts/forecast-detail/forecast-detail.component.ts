import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { SalesForecastService } from '../../../core/services/sales-forecast.service';
import { SalesForecast, ForecastLineItem, ForecastSummary } from '../../../core/models/sales-forecast.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { TextareaModule } from 'primeng/textarea';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';

@Component({
  selector: 'app-forecast-detail',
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
    InputNumberModule,
    TextareaModule,
    ToastModule,
    TagModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './forecast-detail.component.html',
  styleUrls: ['./forecast-detail.component.scss']
})
export class ForecastDetailComponent implements OnInit {
  forecast: SalesForecast | null = null;
  summary: ForecastSummary | null = null;
  loading = false;
  showLineItemDialog = false;
  lineItemForm: Partial<ForecastLineItem> = {};

  constructor(
    private route: ActivatedRoute,
    private forecastService: SalesForecastService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadForecast(id);
      this.loadSummary(id);
    }
  }

  loadForecast(id: string): void {
    this.loading = true;
    this.forecastService.getForecastById(id).subscribe({
      next: (forecast) => {
        this.forecast = forecast;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load forecast'
        });
      }
    });
  }

  loadSummary(id: string): void {
    this.forecastService.getForecastSummary(id).subscribe({
      next: (summary) => {
        this.summary = summary;
      },
      error: () => {
        // Summary might not be available for all forecasts
      }
    });
  }

  calculateForecast(): void {
    if (this.forecast?.id) {
      this.forecastService.calculateForecast(this.forecast.id).subscribe({
        next: (forecast) => {
          this.forecast = forecast;
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Forecast calculated successfully'
          });
          if (this.forecast.id) {
            this.loadSummary(this.forecast.id);
          }
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to calculate forecast'
          });
        }
      });
    }
  }

  addLineItem(): void {
    this.lineItemForm = {
      quantity: 1,
      unitPrice: 0,
      totalAmount: 0,
      probability: 50
    };
    this.showLineItemDialog = true;
  }

  saveLineItem(): void {
    // Line items are typically managed through the forecast update
    // This is a simplified implementation
    this.showLineItemDialog = false;
    this.messageService.add({
      severity: 'info',
      summary: 'Info',
      detail: 'Line items should be managed through forecast update'
    });
  }

  getTypeSeverity(type?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (type === 'Opportunity-Based') return 'success';
    if (type === 'Historical') return 'info';
    if (type === 'Pipeline') return 'warn';
    return 'secondary';
  }

  getStatusSeverity(status?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (status === 'Active') return 'success';
    if (status === 'Draft') return 'secondary';
    if (status === 'Closed') return 'info';
    if (status === 'Cancelled') return 'danger';
    return 'warn';
  }
}


