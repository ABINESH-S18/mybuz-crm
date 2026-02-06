import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { SecurityService } from '../../../core/services/security.service';
import { AuthService } from '../../../core/services/auth.service';
import { UserSecurity, PasswordPolicy } from '../../../core/models/security.model';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';

@Component({
  selector: 'app-security-settings',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    ButtonModule,
    InputTextModule
  ],
  templateUrl: './security-settings.component.html',
  styleUrls: ['./security-settings.component.scss'],
  providers: [MessageService, DatePipe]
})
export class SecuritySettingsComponent implements OnInit {
  userSecurity?: UserSecurity;
  passwordPolicy?: PasswordPolicy;
  loading = false;
  userId: string = '';

  // Password change
  currentPassword: string = '';
  newPassword: string = '';
  confirmPassword: string = '';
  changingPassword = false;

  // 2FA disable
  disable2FACode: string = '';
  disabling2FA = false;

  constructor(
    private securityService: SecurityService,
    private authService: AuthService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (user) {
      this.userId = user.userId;
      this.loadSecuritySettings();
      this.loadPasswordPolicy();
    }
  }

  loadSecuritySettings(): void {
    if (!this.userId) return;
    
    this.loading = true;
    this.securityService.getUserSecurity(this.userId).subscribe({
      next: (security) => {
        this.userSecurity = security;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load security settings'
        });
        this.loading = false;
      }
    });
  }

  loadPasswordPolicy(): void {
    this.securityService.getDefaultPasswordPolicy().subscribe({
      next: (policy) => {
        this.passwordPolicy = policy;
      },
      error: (err) => {
        // Ignore error - policy might not be set
      }
    });
  }

  changePassword(): void {
    if (this.newPassword !== this.confirmPassword) {
      this.messageService.add({
        severity: 'error',
        summary: 'Error',
        detail: 'New passwords do not match'
      });
      return;
    }

    if (!this.userId) return;

    this.changingPassword = true;
    this.securityService.changePassword(this.userId, {
      currentPassword: this.currentPassword,
      newPassword: this.newPassword
    }).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Password changed successfully'
        });
        this.currentPassword = '';
        this.newPassword = '';
        this.confirmPassword = '';
        this.changingPassword = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err.error?.message || 'Failed to change password'
        });
        this.changingPassword = false;
      }
    });
  }

  disableTwoFactor(): void {
    if (!this.disable2FACode || this.disable2FACode.length !== 6) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Invalid Code',
        detail: 'Please enter a valid 6-digit code'
      });
      return;
    }

    if (!this.userId) return;

    this.disabling2FA = true;
    this.securityService.disableTwoFactor(this.userId, this.disable2FACode).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Two-factor authentication has been disabled'
        });
        this.disable2FACode = '';
        this.loadSecuritySettings();
        this.disabling2FA = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err.error?.message || 'Failed to disable 2FA'
        });
        this.disabling2FA = false;
      }
    });
  }

  getPasswordRequirements(): string[] {
    if (!this.passwordPolicy) return [];
    
    const requirements: string[] = [];
    requirements.push(`Minimum ${this.passwordPolicy.minLength} characters`);
    if (this.passwordPolicy.requireUppercase) requirements.push('At least one uppercase letter');
    if (this.passwordPolicy.requireLowercase) requirements.push('At least one lowercase letter');
    if (this.passwordPolicy.requireNumbers) requirements.push('At least one number');
    if (this.passwordPolicy.requireSpecialChars) requirements.push('At least one special character');
    
    return requirements;
  }
}


