import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SalesForecastService } from '../../../core/services/sales-forecast.service';
import { SalesForecast, FORECAST_TYPES, FORECAST_STATUSES } from '../../../core/models/sales-forecast.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { ForecastFormComponent } from '../forecast-form/forecast-form.component';

@Component({
  selector: 'app-forecast-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    DatePickerModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    TagModule,
    TooltipModule,
    ForecastFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './forecast-list.component.html',
  styleUrls: ['./forecast-list.component.scss']
})
export class ForecastListComponent implements OnInit {
  forecasts: SalesForecast[] = [];
  loading = false;
  searchTerm = '';
  selectedType: string | null = null;
  selectedStatus: string | null = null;
  showCreateDialog = false;
  selectedForecast: SalesForecast | null = null;

  typeOptions = FORECAST_TYPES.map(t => ({ label: t, value: t }));
  statusOptions = FORECAST_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private forecastService: SalesForecastService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadForecasts();
  }

  loadForecasts(): void {
    this.loading = true;
    this.forecastService.getAllForecasts(
      this.selectedType || undefined,
      this.selectedStatus || undefined
    ).subscribe({
      next: (forecasts) => {
        this.forecasts = forecasts;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load forecasts'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loadForecasts();
    }
  }

  onTypeFilter(): void {
    this.loadForecasts();
  }

  onStatusFilter(): void {
    this.loadForecasts();
  }

  editForecast(forecast: SalesForecast): void {
    this.selectedForecast = forecast;
    this.showCreateDialog = true;
  }

  confirmDelete(forecast: SalesForecast): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete forecast "${forecast.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteForecast(forecast);
      }
    });
  }

  deleteForecast(forecast: SalesForecast): void {
    if (forecast.id) {
      this.forecastService.deleteForecast(forecast.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Forecast deleted successfully'
          });
          this.loadForecasts();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete forecast'
          });
        }
      });
    }
  }

  onForecastSaved(): void {
    this.showCreateDialog = false;
    this.loadForecasts();
  }

  resetForm(): void {
    this.selectedForecast = null;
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


