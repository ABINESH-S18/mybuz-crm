import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { ContractService } from '../../../core/services/contract.service';
import { Contract } from '../../../core/models/contract.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { PdfTemplateService } from '../../../core/services/pdf-template.service';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-contract-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TagModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './contract-detail.component.html',
  styleUrls: ['./contract-detail.component.scss']
})
export class ContractDetailComponent implements OnInit {
  contract: Contract | null = null;
  loading = false;

  constructor(
    private route: ActivatedRoute,
    private contractService: ContractService,
    private pdfTemplateService: PdfTemplateService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadContract(id);
    }
  }

  loadContract(id: string): void {
    this.loading = true;
    this.contractService.getContractById(id).subscribe({
      next: (contract) => {
        this.contract = contract;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load contract'
        });
      }
    });
  }

  generatePdf(): void {
    if (!this.contract || !this.contract.id) return;

    const request = {
      moduleName: 'Contract',
      recordId: this.contract.id,
      data: this.contract
    };

    this.pdfTemplateService.generatePdf(request).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `contract-${this.contract?.contractNumber}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'PDF generated successfully'
        });
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to generate PDF'
        });
      }
    });
  }

  renewContract(): void {
    // TODO: Implement renew dialog
    this.messageService.add({
      severity: 'info',
      summary: 'Renew Contract',
      detail: 'Renewal functionality will be implemented'
    });
  }

  getStatusSeverity(status?: string): TagSeverity {
    switch (status) {
      case 'Active':
        return 'success';
      case 'Expired':
        return 'danger';
      case 'Cancelled':
        return 'secondary';
      case 'Renewed':
        return 'info';
      default:
        return 'warn';
    }
  }
}
