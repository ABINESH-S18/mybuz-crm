import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { Notification, NOTIFICATION_TYPES, NOTIFICATION_CHANNELS } from '../../../core/models/notification.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { BadgeModule } from 'primeng/badge';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { PopoverModule } from 'primeng/popover';
import { AuthService } from '../../../core/services/auth.service';
import { Subscription } from 'rxjs';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-notification-center',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    CardModule,
    ButtonModule,
    BadgeModule,
    SelectModule,
    InputTextModule,
    ToastModule,
    TagModule,
    TooltipModule,
    PopoverModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './notification-center.component.html',
  styleUrls: ['./notification-center.component.scss']
})
export class NotificationCenterComponent implements OnInit, OnDestroy {

  notifications: Notification[] = [];
  unreadCount = 0;
  loading = false;

  showFilters = false;
  selectedType: string | null = null;
  selectedChannel: string | null = null;
  unreadOnly = false;

  currentUserId: string | null = null;
  private unreadSub?: Subscription;

  typeOptions = NOTIFICATION_TYPES.map(t => ({ label: t, value: t }));
  channelOptions = NOTIFICATION_CHANNELS.map(c => ({ label: c, value: c }));

  constructor(
    private notificationService: NotificationService,
    private authService: AuthService,
    private messageService: MessageService,
    private router: Router
  ) {}

  // ✅ NO API CALL HERE
  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (!user || !(user as any).userId) return;

    this.currentUserId = (user as any).userId;

    // Subscribe ONLY to state
    this.unreadSub = this.notificationService.unreadCount$
      .subscribe(count => this.unreadCount = count);
  }

  ngOnDestroy(): void {
    this.unreadSub?.unsubscribe();
  }

  // 🔔 CALLED ONLY WHEN BELL IS CLICKED
  openNotifications(): void {
    if (!this.currentUserId) return;

    this.notificationService.updateUnreadCount(this.currentUserId);
    this.loadNotifications();
  }

  loadNotifications(): void {
    if (!this.currentUserId) return;

    this.loading = true;

    this.notificationService.getNotificationsByUser(
      this.currentUserId,
      this.selectedType || undefined,
      this.selectedChannel || undefined,
      this.unreadOnly
    ).subscribe({
      next: list => {
        this.notifications = list;
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  toggleUnreadOnly(): void {
    this.unreadOnly = !this.unreadOnly;
    this.loadNotifications();
  }

  markAsRead(notification: Notification): void {
    if (!notification.id) return;

    this.notificationService.markAsRead(notification.id).subscribe(() => {
      notification.isRead = true;
      if (this.currentUserId) {
        this.notificationService.updateUnreadCount(this.currentUserId);
      }
    });
  }

  markAllAsRead(): void {
  if (!this.currentUserId) return;

  const userId = this.currentUserId; 

  this.notificationService.markAllAsRead(userId).subscribe(() => {
    this.notifications.forEach(n => n.isRead = true);
    this.notificationService.updateUnreadCount(userId);
  });
}


  deleteNotification(notification: Notification): void {
    if (!notification.id) return;

    this.notificationService.deleteNotification(notification.id).subscribe(() => {
      this.notifications = this.notifications.filter(n => n.id !== notification.id);
      if (this.currentUserId) {
        this.notificationService.updateUnreadCount(this.currentUserId);
      }
    });
  }

  handleNotificationClick(notification: Notification): void {
    if (!notification.isRead) {
      this.markAsRead(notification);
    }

    if (notification.actionUrl) {
      this.router.navigateByUrl(
        notification.actionUrl.startsWith('/')
          ? notification.actionUrl
          : '/' + notification.actionUrl
      ).catch(() => console.error('Invalid route'));
    }
  }

  getIcon(type?: string): string {
    switch (type) {
      case 'Success': return 'pi pi-check-circle';
      case 'Warning': return 'pi pi-exclamation-triangle';
      case 'Error': return 'pi pi-times-circle';
      case 'Reminder': return 'pi pi-clock';
      case 'Assignment': return 'pi pi-user-plus';
      case 'Update': return 'pi pi-info-circle';
      case 'Alert': return 'pi pi-bell';
      default: return 'pi pi-info-circle';
    }
  }

  getTypeSeverity(type?: string): TagSeverity {
    switch (type) {
      case 'Success': return 'success';
      case 'Warning': return 'warn';
      case 'Error': return 'danger';
      case 'Alert': return 'danger';
      default: return 'info';
    }
  }
}
