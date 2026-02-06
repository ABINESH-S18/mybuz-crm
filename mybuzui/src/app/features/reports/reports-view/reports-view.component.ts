import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReportService } from '../../../core/services/report.service';
import { CardModule } from 'primeng/card';
import { TabsModule } from 'primeng/tabs';
import { ChartModule } from 'primeng/chart';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type DashboardStats = {
  totalAccounts?: number;
  totalContacts?: number;
  totalLeads?: number;
  totalOpportunities?: number;
  totalCases?: number;
  totalActivities?: number;
  totalOpportunityValue?: number;
  wonOpportunityValue?: number;
  opportunitiesByStage?: Record<string, number>;
  casesByStatus?: Record<string, number>;
  activitiesByType?: Record<string, number>;
  revenueByMonth?: Record<string, number>;
};

@Component({
  selector: 'app-reports-view',
  standalone: true,
  imports: [
    CommonModule,
    CardModule,
    TabsModule,
    ChartModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './reports-view.component.html',
  styleUrls: ['./reports-view.component.scss']
})
export class ReportsViewComponent implements OnInit {
  stats: DashboardStats | null = null;
  loading = false;
  opportunityStageChartData: any = null;
  caseStatusChartData: any = null;
  activityTypeChartData: any = null;
  revenueChartData: any = null;

  chartOptions = {
    responsive: true,
    maintainAspectRatio: false
  };

  constructor(
    private reportService: ReportService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadDashboardStats();
  }

  loadDashboardStats(): void {
    this.loading = false;
    this.stats = {
      totalAccounts: 0,
      totalContacts: 0,
      totalLeads: 0,
      totalOpportunities: 0,
      totalCases: 0,
      totalActivities: 0,
      totalOpportunityValue: 0,
      wonOpportunityValue: 0,
      opportunitiesByStage: {
        Prospecting: 5,
        Qualification: 3,
        Proposal: 2,
        Negotiation: 1,
        Closed: 4
      },
      casesByStatus: {
        Open: 6,
        Pending: 3,
        Closed: 8
      },
      activitiesByType: {
        Call: 10,
        Email: 12,
        Meeting: 4
      },
      revenueByMonth: {
        Jan: 20000,
        Feb: 22000,
        Mar: 18000,
        Apr: 24000
      }
    };
    this.prepareCharts();
  }

  prepareCharts(): void {
    if (this.stats?.opportunitiesByStage) {
      const labels = Object.keys(this.stats.opportunitiesByStage);
      const data = Object.values(this.stats.opportunitiesByStage);
      this.opportunityStageChartData = {
        labels: labels,
        datasets: [{
          data: data,
          backgroundColor: [
            '#667eea',
            '#764ba2',
            '#f093fb',
            '#4facfe',
            '#00f2fe'
          ]
        }]
      };
    }

    if (this.stats?.casesByStatus) {
      const labels = Object.keys(this.stats.casesByStatus);
      const data = Object.values(this.stats.casesByStatus);
      this.caseStatusChartData = {
        labels: labels,
        datasets: [{
          label: 'Cases',
          data: data,
          backgroundColor: '#667eea'
        }]
      };
    }

    if (this.stats?.activitiesByType) {
      const labels = Object.keys(this.stats.activitiesByType);
      const data = Object.values(this.stats.activitiesByType);
      this.activityTypeChartData = {
        labels: labels,
        datasets: [{
          data: data,
          backgroundColor: [
            '#667eea',
            '#764ba2',
            '#f093fb'
          ]
        }]
      };
    }

    if (this.stats?.revenueByMonth) {
      const labels = Object.keys(this.stats.revenueByMonth);
      const data = Object.values(this.stats.revenueByMonth);
      this.revenueChartData = {
        labels: labels,
        datasets: [{
          label: 'Revenue',
          data: data,
          borderColor: '#667eea',
          backgroundColor: 'rgba(102, 126, 234, 0.1)',
          tension: 0.4
        }]
      };
    }
  }
}
