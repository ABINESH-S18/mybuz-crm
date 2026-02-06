import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { PwaService } from '../../../core/services/pwa.service';

@Component({
  selector: 'app-pwa-install-prompt',
  standalone: true,
  imports: [CommonModule, ButtonModule, DialogModule],
  templateUrl: './pwa-install-prompt.component.html',
  styleUrls: ['./pwa-install-prompt.component.scss']
})
export class PwaInstallPromptComponent implements OnInit, OnDestroy {
  showPrompt = false;
  private checkInterval: any;

  constructor(private pwaService: PwaService) {}

  ngOnInit(): void {
    // Check if app can be installed and is not already installed
    this.checkInstallability();
    
    // Check periodically
    this.checkInterval = setInterval(() => {
      this.checkInstallability();
    }, 5000);
  }

  ngOnDestroy(): void {
    if (this.checkInterval) {
      clearInterval(this.checkInterval);
    }
  }

  private checkInstallability(): void {
    if (this.pwaService.isInstalled()) {
      this.showPrompt = false;
      return;
    }

    if (this.pwaService.canInstall()) {
      this.showPrompt = true;
    }
  }

  async installApp(): Promise<void> {
    const installed = await this.pwaService.installApp();
    if (installed) {
      this.showPrompt = false;
    }
  }

  dismiss(): void {
    this.showPrompt = false;
    // Don't show again for this session
    sessionStorage.setItem('pwa-install-dismissed', 'true');
  }
}


