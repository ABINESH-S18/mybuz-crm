import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MenubarModule } from 'primeng/menubar';
import { ButtonModule } from 'primeng/button';
import { AvatarModule } from 'primeng/avatar';
import { TagModule } from 'primeng/tag';
import { USE_MOCK_DATA } from '../mocks/mock.config';
import { NotificationCenterComponent } from '../../features/notifications/notification-center/notification-center.component';

interface NavItem {
  label: string;
  icon?: string;
  routerLink?: string | any[];
  items?: NavItem[];
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    MenubarModule,
    ButtonModule,
    AvatarModule,
    TagModule,
    NotificationCenterComponent 
  ],
  templateUrl: './app-shell.component.html',
  styleUrls: ['./app-shell.component.scss']
})
export class AppShellComponent {
  useMock = USE_MOCK_DATA;
  currentYear = new Date().getFullYear();
toggleNotifications(event: Event) {
  // notification-center handles the popover internally
}
  menuItems: NavItem[] = [
    {
      label: 'Dashboards',
      icon: 'pi pi-th-large',
      items: [
        { label: 'Home', icon: 'pi pi-home', routerLink: '/dashboards' },
        { label: 'Reports', icon: 'pi pi-chart-line', routerLink: '/reports' },
        { label: 'Scheduled Reports', icon: 'pi pi-send', routerLink: '/scheduled-reports' }
      ]
    },
    {
      label: 'Sales',
      icon: 'pi pi-briefcase',
      items: [
        { label: 'Accounts', icon: 'pi pi-building', routerLink:'/accounts'},
        { label: 'Leads', icon: 'pi pi-user-plus', routerLink: '/leads' },
        { label: 'Opportunities', icon: 'pi pi-chart-line', routerLink: '/opportunities' },
        { label: 'Quotes', icon: 'pi pi-file-edit', routerLink: '/quotes' },
        { label: 'Orders', icon: 'pi pi-shopping-cart', routerLink: '/orders' },
        { label: 'Invoices', icon: 'pi pi-receipt', routerLink: '/invoices' },
        { label: 'Payments', icon: 'pi pi-credit-card', routerLink: '/payments' },
        { label: 'Contacts', icon: 'pi pi-users', routerLink:'/contacts'},
        { label: 'Quote to Cash', icon: 'pi pi-sync', routerLink:'/quote-to-cash'},
        { label: 'Revenue Recognition', icon: 'pi pi-money-bill', routerLink:'/revenue-recognition/rules'}
        
      ]
    },
    {
      label: 'Marketing',
      icon: 'pi pi-megaphone',
      items: [
        { label: 'Campaigns', icon: 'pi pi-megaphone', routerLink: '/campaigns' },
        { label: 'Products', icon: 'pi pi-box', routerLink: '/products' },
        { label: 'Price Books', icon: 'pi pi-tag', routerLink: '/pricebooks' }
      ]
    },
   {
  label: 'Service',
  icon: 'pi pi-shield',
  items: [
    { label: 'Cases', icon: 'pi pi-briefcase', routerLink: '/cases' },
    { label: 'SLAs', icon: 'pi pi-clock', routerLink: '/sla/definitions' },
    { label: 'Knowledge Base', icon: 'pi pi-book', routerLink: '/knowledge-base/articles' }
  ]
}
,
    {
      label: 'Productivity',
      icon: 'pi pi-calendar',
      items: [
        { label: 'Activities', icon: 'pi pi-check-square', routerLink: '/activities' },
        { label: 'Calendar', icon: 'pi pi-calendar', routerLink: '/calendar' },
        { label: 'Documents', icon: 'pi pi-file', routerLink: '/documents' },
        { label: 'Notifications', icon: 'pi pi-bell', routerLink: '/notifications' }
      ]
    },
    {
      label: 'Admin',
      icon: 'pi pi-cog',
      items: [
        { label: 'Users', icon: 'pi pi-users', routerLink: '/users' },
        { label: 'Security Groups', icon: 'pi pi-shield', routerLink: '/security-groups' },
        { label: 'Permissions', icon: 'pi pi-lock', routerLink: '/permissions' },
        { label: 'Workflows', icon: 'pi pi-sitemap', routerLink: '/workflows' },
        { label: 'Validation Rules', icon: 'pi pi-check-circle', routerLink: '/validation' },
        { label: 'Territories', icon: 'pi pi-globe', routerLink: '/territories' },
        { label: 'Import/Export', icon: 'pi pi-upload', routerLink: '/import-export' },
        { label: 'Settings', icon: 'pi pi-sliders-h', routerLink: '/settings' },
        { label: 'Favorites', icon: 'pi pi-star', routerLink: '/favorites' },
        { label: 'Dynamic Fields', icon: 'pi pi-sliders-h', routerLink: '/dynamic-fields' },
        { label: 'Duplicate Detection', icon: 'pi pi-clone', routerLink: '/duplicates' },
        { label: 'Custom Fields', icon: 'pi pi-cog', routerLink: '/custom-fields' },
        { label: 'Contracts', icon: 'pi pi-file', routerLink: '/contracts' },
        { label: 'Commisions', icon: 'pi pi-percentage', routerLink: '/commissions' },
        { label: 'Business Hours', icon: 'pi pi-clock', routerLink: '/business-hours' },
        { label: 'Module Builder', icon: 'pi pi-th-large', routerLink: '/module-builder' },
        { label: 'Studio', icon: 'pi pi-palette', routerLink: '/studio' },
        { label: 'Surveys', icon: 'pi pi-list', routerLink: '/surveys' },
        { label: 'Tags & Categories', icon: 'pi pi-tags', routerLink: '/tags' }


      ]
    }
  ];
}