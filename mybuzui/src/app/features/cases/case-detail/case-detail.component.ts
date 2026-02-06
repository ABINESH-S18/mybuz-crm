import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { CaseService } from '../../../core/services/case.service';
import { Case } from '../../../core/models/case.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-case-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TagModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './case-detail.component.html',
  styleUrls: ['./case-detail.component.scss']
})
export class CaseDetailComponent implements OnInit {
  caseItem: Case | null = null;
  loading = false;

  constructor(
    private route: ActivatedRoute,
    private caseService: CaseService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadCase(id);
    }
  }

  loadCase(id: string): void {
    this.loading = true;
    this.caseService.getCaseById(id).subscribe({
      next: (caseItem) => {
        this.caseItem = caseItem;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load case'
        });
      }
    });
  }

  editCase(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit case:', this.caseItem);
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Closed' || status === 'Resolved') return 'success';
    if (status === 'In Progress') return 'info';
    if (status === 'Pending Input') return 'warn';
    if (status === 'Rejected') return 'danger';
    return 'secondary';
  }

  getPrioritySeverity(priority?: string): TagSeverity {
    if (priority === 'P1') return 'danger';
    if (priority === 'P2') return 'warn';
    if (priority === 'P3') return 'info';
    if (priority === 'P4') return 'secondary';
    return 'secondary';
  }
}


