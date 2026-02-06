import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SalesForecast, FORECAST_TYPES, FORECAST_PERIODS, FORECAST_STATUSES } from '../../../core/models/sales-forecast.model';
import { SalesForecastService } from '../../../core/services/sales-forecast.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-forecast-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    DatePickerModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './forecast-form.component.html',
  styleUrls: ['./forecast-form.component.scss']
})
export class ForecastFormComponent implements OnInit {
  @Input() forecast: SalesForecast | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  forecastForm: Partial<SalesForecast> = {};
  startDate: Date | null = null;
  endDate: Date | null = null;

  typeOptions = FORECAST_TYPES.map(t => ({ label: t, value: t }));
  periodOptions = FORECAST_PERIODS.map(p => ({ label: p, value: p }));
  statusOptions = FORECAST_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private forecastService: SalesForecastService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.forecast) {
      this.forecastForm = { ...this.forecast };
      if (this.forecast.startDate) this.startDate = new Date(this.forecast.startDate);
      if (this.forecast.endDate) this.endDate = new Date(this.forecast.endDate);
    } else {
      this.forecastForm = {
        status: 'Draft',
        forecastType: 'Opportunity-Based',
        forecastPeriod: 'Monthly'
      };
      const today = new Date();
      this.startDate = new Date(today.getFullYear(), today.getMonth(), 1);
      this.endDate = new Date(today.getFullYear(), today.getMonth() + 1, 0);
    }
  }

  save(): void {
    if (!this.forecastForm.name || !this.forecastForm.forecastType || !this.startDate || !this.endDate) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    const forecastToSave: SalesForecast = {
      ...this.forecastForm,
      startDate: this.startDate!.toISOString().split('T')[0],
      endDate: this.endDate!.toISOString().split('T')[0]
    } as SalesForecast;

    if (this.forecast?.id) {
      this.forecastService.updateForecast(this.forecast.id, forecastToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Forecast updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update forecast'
          });
        }
      });
    } else {
      this.forecastService.createForecast(forecastToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Forecast created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create forecast'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


