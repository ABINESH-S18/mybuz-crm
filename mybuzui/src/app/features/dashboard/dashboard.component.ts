import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { USE_MOCK_DATA } from '../../core/mocks/mock.config';
import { mockOpportunities, mockCases, mockInvoices, mockActivities } from '../../core/mocks/mock-data';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, CardModule, ButtonModule, TableModule, TagModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  metrics: { label: string; value: string; sub?: string; change: number | null; icon: string }[] = [];
  openOpps: any[] = [];
  dueInvoices: any[] = [];
  todaysActivities: any[] = [];
  openCases: any[] = [];

  ngOnInit(): void {
    if (USE_MOCK_DATA) {
      this.hydrateFromMock();
    } else {
      this.metrics = [];
      this.openOpps = [];
      this.dueInvoices = [];
      this.todaysActivities = [];
      this.openCases = [];
    }
  }

  private hydrateFromMock(): void {
    const totalPipeline = mockOpportunities.reduce((sum, o) => sum + (o.amount || 0), 0);
    const openDeals = mockOpportunities.length;
    const winRate = 32;
    const arr = 1240000;
    const openCasesCount = mockCases.length;
    const invoicesDue = mockInvoices.filter(i => (i.status || '').toLowerCase() !== 'paid');

    this.metrics = [
      { label: 'ARR', value: `$${(arr / 1000000).toFixed(2)}M`, sub: 'Annual recurring', change: 8.4, icon: 'pi pi-wallet' },
      { label: 'Open Opportunities', value: `${openDeals}`, sub: `Total ${this.formatNumber(totalPipeline)} in pipeline`, change: 4.2, icon: 'pi pi-briefcase' },
      { label: 'Pipeline', value: `$${this.formatNumber(totalPipeline)}`, sub: 'All open stages', change: 4.2, icon: 'pi pi-chart-line' },
      { label: 'Win Rate', value: `${winRate}%`, sub: 'Last 90 days', change: 2.1, icon: 'pi pi-percentage' },
      { label: 'Open Cases', value: `${openCasesCount}`, sub: 'Service workload', change: null, icon: 'pi pi-headset' }
    ];

    this.openOpps = mockOpportunities.slice(0, 5);
    this.dueInvoices = invoicesDue.slice(0, 5);
    const today = new Date().toDateString();
    this.todaysActivities = mockActivities.filter(a => new Date(a.dueDate || a.startDate || Date.now()).toDateString() === today).slice(0, 5);
    this.openCases = mockCases.slice(0, 5);
  }

  private formatNumber(n: number): string {
    return n.toLocaleString();
  }
}
