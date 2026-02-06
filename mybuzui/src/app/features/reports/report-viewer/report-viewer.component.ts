import { Component, OnInit, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { ReportService } from '../../../core/services/report.service';
import { Report, ReportData, ReportExecutionRequest } from '../../../core/models/report.model';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { ChartModule } from 'primeng/chart';
import { ChartType } from 'chart.js';

@Component({
  selector: 'app-report-viewer',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    ButtonModule,
    TableModule,
    ChartModule
  ],
  templateUrl: './report-viewer.component.html',
  styleUrls: ['./report-viewer.component.scss'],
  providers: [MessageService]
})
export class ReportViewerComponent implements OnInit {
  @Input() reportId?: string;

  report?: Report;
  reportData?: ReportData;
  loading = false;
  executing = false;

  constructor(
    private route: ActivatedRoute,
    private reportService: ReportService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.reportId || this.route.snapshot.params['id'];
    if (id) {
      this.loadReport(id);
    }
  }

  loadReport(id: string): void {
    this.loading = true;
    this.reportService.getReportById(id).subscribe({
      next: (report) => {
        this.report = report;
        this.loading = false;
        this.executeReport();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load report'
        });
        this.loading = false;
      }
    });
  }

  executeReport(): void {
    if (!this.report?.id) return;
    
    this.executing = true;
    const request: ReportExecutionRequest = {
      outputFormat: 'JSON'
    };
    
    this.reportService.executeReport(this.report.id, request).subscribe({
      next: (data) => {
        this.reportData = data;
        this.executing = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to execute report'
        });
        this.executing = false;
      }
    });
  }

  exportReport(format: 'CSV' | 'PDF' | 'XLSX'): void {
    if (!this.report?.id) return;
    
    const request: ReportExecutionRequest = {
      outputFormat: format
    };
    
    this.reportService.executeReport(this.report.id, request).subscribe({
      next: (data) => {
        // Handle file download
        this.messageService.add({
          severity: 'info',
          summary: 'Export',
          detail: `Report exported as ${format}`
        });
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to export report'
        });
      }
    });
  }

  getChartType(chartType?: string): ChartType {
    const normalized = chartType?.toLowerCase() || '';
    switch (normalized) {
      case 'line':
        return 'line';
      case 'pie':
        return 'pie';
      case 'doughnut':
      case 'donut':
        return 'doughnut';
      case 'polar':
      case 'polararea':
        return 'polarArea';
      case 'radar':
        return 'radar';
      case 'bubble':
        return 'bubble';
      case 'scatter':
        return 'scatter';
      default:
        return 'bar';
    }
  }

  getChartData(reportData: ReportData): any {
    // Transform report data to chart format
    // This is a simplified version - would need proper transformation
    return {
      labels: reportData.data.map((row, index) => `Item ${index + 1}`),
      datasets: [{
        label: 'Data',
        data: reportData.data.map(row => Object.values(row)[0])
      }]
    };
  }

  chartOptions = {
    responsive: true,
    maintainAspectRatio: false
  };
}


