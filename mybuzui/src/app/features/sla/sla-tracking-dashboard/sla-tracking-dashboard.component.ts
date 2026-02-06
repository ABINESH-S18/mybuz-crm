import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SlaService } from '../../../core/services/sla.service';
import { SlaTracking, ENTITY_TYPES, RESPONSE_STATUSES } from '../../../core/models/sla.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { SelectModule } from 'primeng/select';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-sla-tracking-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    ButtonModule,
    TableModule,
    SelectModule,
    TabsModule,
    TagModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './sla-tracking-dashboard.component.html',
  styleUrls: ['./sla-tracking-dashboard.component.scss']
})
export class SlaTrackingDashboardComponent implements OnInit {
  selectedEntityType = 'Case';
  breachedSlas: SlaTracking[] = [];
  overdueFirstResponse: SlaTracking[] = [];
  overdueResolution: SlaTracking[] = [];
  loading = false;

  entityTypeOptions = ENTITY_TYPES.map(t => ({ label: t, value: t }));

  constructor(
    private slaService: SlaService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  onEntityTypeChange(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    
    // Load breached SLAs
    this.slaService.getBreachedSlas(this.selectedEntityType).subscribe({
      next: (trackings) => {
        this.breachedSlas = trackings;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load breached SLAs'
        });
      }
    });

    // Load overdue first response
    this.slaService.getOverdueFirstResponse(this.selectedEntityType).subscribe({
      next: (trackings) => {
        this.overdueFirstResponse = trackings;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load overdue first responses'
        });
      }
    });

    // Load overdue resolution
    this.slaService.getOverdueResolution(this.selectedEntityType).subscribe({
      next: (trackings) => {
        this.overdueResolution = trackings;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load overdue resolutions'
        });
      }
    });
  }

  getStatusSeverity(status?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (status === 'Met') return 'success';
    if (status === 'Breached') return 'danger';
    return 'warn';
  }

  formatMinutes(minutes?: number): string {
    if (!minutes) return '-';
    if (minutes < 60) return `${minutes} min`;
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;
    return mins > 0 ? `${hours}h ${mins}m` : `${hours}h`;
  }
}


