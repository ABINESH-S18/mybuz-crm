import { Component, OnInit } from '@angular/core';
import { Router, RouterOutlet, NavigationEnd } from '@angular/router';
import { CommonModule } from '@angular/common';
import { PwaInstallPromptComponent } from './shared/components/pwa-install-prompt/pwa-install-prompt.component';
import { OfflineIndicatorComponent } from './shared/components/offline-indicator/offline-indicator.component';
import { AppShellComponent } from './core/layout/app-shell.component';
import { StorageService } from './core/services/storage.service';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule, 
    RouterOutlet,
    PwaInstallPromptComponent,
    OfflineIndicatorComponent,
    AppShellComponent
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  title = 'MyBuz CRM';
  isAuthed = false;

  constructor(private router: Router, private storage: StorageService) {}

  ngOnInit(): void {
    this.refreshAuth();
    this.router.events.pipe(filter(event => event instanceof NavigationEnd)).subscribe(() => {
      this.refreshAuth();
    });
  }

  private refreshAuth(): void {
    this.isAuthed = !!this.storage.getToken();
  }
}
