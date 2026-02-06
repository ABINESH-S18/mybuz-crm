import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReportService } from '../../../core/services/report.service';
import { Report, ReportType, ChartType } from '../../../core/models/report.model';
import { MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-report-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    CheckboxModule,
    ToastModule
  ],
  templateUrl: './report-list.component.html',
  styleUrls: ['./report-list.component.scss'],
  providers: [MessageService]
})
export class ReportListComponent implements OnInit {
  reports: Report[] = [];
  loading = false;
  selectedEntityType: string = '';
  entityTypes: string[] = ['', 'Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  entityTypeOptions = this.entityTypes.filter(e => e).map(value => ({ label: value, value }));
  reportTypeOptions = Object.values(ReportType).map(value => ({ label: value, value }));
  chartTypeOptions = Object.values(ChartType).map(value => ({ label: value, value }));
  
  displayDialog = false;
  selectedReport?: Report;
  reportTypes = Object.values(ReportType);
  chartTypes = Object.values(ChartType);

  constructor(
    private reportService: ReportService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadReports();
  }

  loadReports(): void {
    this.loading = true;
    const observable = this.selectedEntityType 
      ? this.reportService.getReportsByEntityType(this.selectedEntityType)
      : this.reportService.getSharedReports();
    
    observable.subscribe({
      next: (reports) => {
        this.reports = reports;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load reports'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadReports();
  }

  createReport(): void {
    this.selectedReport = {
      reportName: '',
      entityType: this.selectedEntityType || 'Account',
      reportType: ReportType.TABLE,
      queryConfig: '{"fields": []}',
      isActive: true,
      isShared: false,
      isScheduled: false
    };
    this.displayDialog = true;
  }

  editReport(report: Report): void {
    this.selectedReport = { ...report };
    this.displayDialog = true;
  }

  deleteReport(report: Report): void {
    if (!report.id) return;
    
    if (confirm(`Are you sure you want to delete the report "${report.reportName}"?`)) {
      this.reportService.deleteReport(report.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Report deleted successfully'
          });
          this.loadReports();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete report'
          });
        }
      });
    }
  }

  executeReport(report: Report): void {
    if (!report.id) return;
    
    this.reportService.executeReport(report.id, {
      outputFormat: 'JSON'
    }).subscribe({
      next: (data) => {
        // Navigate to report viewer
        // this.router.navigate(['/reports', report.id, 'view']);
        this.messageService.add({
          severity: 'info',
          summary: 'Report Executed',
          detail: `Report executed successfully. ${data.totalRecords} records found.`
        });
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to execute report'
        });
      }
    });
  }

  saveReport(): void {
    if (!this.selectedReport) return;

    const report = { ...this.selectedReport };
    
    if (report.id) {
      this.reportService.updateReport(report.id, report).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Report updated successfully'
          });
          this.displayDialog = false;
          this.loadReports();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update report'
          });
        }
      });
    } else {
      this.reportService.createReport(report).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Report created successfully'
          });
          this.displayDialog = false;
          this.loadReports();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create report'
          });
        }
      });
    }
  }

  getReportTypeLabel(type: ReportType): string {
    return type.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase());
  }
}


