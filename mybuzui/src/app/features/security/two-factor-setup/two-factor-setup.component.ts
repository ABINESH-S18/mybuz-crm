import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { SecurityService } from '../../../core/services/security.service';
import { TwoFactorSetup } from '../../../core/models/security.model';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';

@Component({
  selector: 'app-two-factor-setup',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule
  ],
  templateUrl: './two-factor-setup.component.html',
  styleUrls: ['./two-factor-setup.component.scss'],
  providers: [MessageService]
})
export class TwoFactorSetupComponent implements OnInit {
  userId: string = '';
  setup?: TwoFactorSetup;
  verificationCode: string = '';
  loading = false;
  step: 'setup' | 'verify' | 'complete' = 'setup';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private securityService: SecurityService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = this.route.snapshot.params['userId'] || 
                  localStorage.getItem('userId') || '';
    
    if (this.userId) {
      this.loadSetup();
    }
  }

  loadSetup(): void {
    this.loading = true;
    this.securityService.setupTwoFactor(this.userId).subscribe({
      next: (setup) => {
        this.setup = setup;
        this.step = 'verify';
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to setup 2FA. Please try again.'
        });
        this.loading = false;
      }
    });
  }

  verifyAndEnable(): void {
    if (!this.verificationCode || this.verificationCode.length !== 6) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Invalid Code',
        detail: 'Please enter a valid 6-digit code'
      });
      return;
    }

    this.loading = true;
    this.securityService.enableTwoFactor(this.userId, this.verificationCode).subscribe({
      next: () => {
        this.step = 'complete';
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Two-factor authentication has been enabled'
        });
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Verification Failed',
          detail: 'Invalid verification code. Please try again.'
        });
        this.loading = false;
      }
    });
  }

  downloadBackupCodes(): void {
    if (!this.setup?.backupCodes) return;
    
    const content = this.setup.backupCodes.join('\n');
    const blob = new Blob([content], { type: 'text/plain' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'mybuz-2fa-backup-codes.txt';
    link.click();
    window.URL.revokeObjectURL(url);
  }

  goBack(): void {
    this.router.navigate(['/settings/security']);
  }
}


