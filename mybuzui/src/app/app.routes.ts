import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
  path: '',
  redirectTo: 'login',
  pathMatch: 'full'
},


  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'users',
    loadComponent: () => import('./features/users/user-list/user-list.component').then(m => m.UserListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'accounts',
    loadComponent: () => import('./features/accounts/account-list/account-list.component').then(m => m.AccountListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'accounts/:id',
    loadComponent: () => import('./features/accounts/account-detail/account-detail.component').then(m => m.AccountDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'contacts',
    loadComponent: () => import('./features/contacts/contact-list/contact-list.component').then(m => m.ContactListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'contacts/:id',
    loadComponent: () => import('./features/contacts/contact-detail/contact-detail.component').then(m => m.ContactDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'leads',
    loadComponent: () => import('./features/leads/lead-list/lead-list.component').then(m => m.LeadListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'leads/:id',
    loadComponent: () => import('./features/leads/lead-detail/lead-detail.component').then(m => m.LeadDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'opportunities',
    loadComponent: () => import('./features/opportunities/opportunity-list/opportunity-list.component').then(m => m.OpportunityListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'opportunities/pipeline',
    loadComponent: () => import('./features/opportunities/opportunity-pipeline/opportunity-pipeline.component').then(m => m.OpportunityPipelineComponent),
    canActivate: [authGuard]
  },
  {
    path: 'opportunities/kanban',
    loadComponent: () => import('./features/opportunities/opportunity-kanban/opportunity-kanban.component').then(m => m.OpportunityKanbanComponent),
    canActivate: [authGuard]
  },
  {
    path: 'opportunities/:id',
    loadComponent: () => import('./features/opportunities/opportunity-detail/opportunity-detail.component').then(m => m.OpportunityDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'activities',
    loadComponent: () => import('./features/activities/activity-list/activity-list.component').then(m => m.ActivityListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'activities/:id',
    loadComponent: () => import('./features/activities/activity-detail/activity-detail.component').then(m => m.ActivityDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'cases',
    loadComponent: () => import('./features/cases/case-list/case-list.component').then(m => m.CaseListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'cases/:id',
    loadComponent: () => import('./features/cases/case-detail/case-detail.component').then(m => m.CaseDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'documents',
    loadComponent: () => import('./features/documents/document-list/document-list.component').then(m => m.DocumentListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'documents/:id',
    loadComponent: () => import('./features/documents/document-detail/document-detail.component').then(m => m.DocumentDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'calendar',
    loadComponent: () => import('./features/calendar/calendar-view/calendar-view.component').then(m => m.CalendarViewComponent),
    canActivate: [authGuard]
  },
  {
    path: 'reports',
    loadComponent: () => import('./features/reports/reports-view/reports-view.component').then(m => m.ReportsViewComponent),
    canActivate: [authGuard]
  },
  {
    path: 'emails',
    loadComponent: () => import('./features/emails/email-list/email-list.component').then(m => m.EmailListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'emails/templates',
    loadComponent: () => import('./features/emails/email-template-list/email-template-list.component').then(m => m.EmailTemplateListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'products',
    loadComponent: () => import('./features/products/product-list/product-list.component').then(m => m.ProductListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'products/:id',
    loadComponent: () => import('./features/products/product-detail/product-detail.component').then(m => m.ProductDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'quotes',
    loadComponent: () => import('./features/quotes/quote-list/quote-list.component').then(m => m.QuoteListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'quotes/:id',
    loadComponent: () => import('./features/quotes/quote-detail/quote-detail.component').then(m => m.QuoteDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'orders',
    loadComponent: () => import('./features/orders/order-list/order-list.component').then(m => m.OrderListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'orders/:id',
    loadComponent: () => import('./features/orders/order-detail/order-detail.component').then(m => m.OrderDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'payments',
    loadComponent: () => import('./features/payments/payment-list/payment-list.component').then(m => m.PaymentListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'payments/:id',
    loadComponent: () => import('./features/payments/payment-detail/payment-detail.component').then(m => m.PaymentDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'commissions/plans',
    loadComponent: () => import('./features/commissions/commission-plan-list/commission-plan-list.component').then(m => m.CommissionPlanListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'commissions',
    loadComponent: () => import('./features/commissions/commission-list/commission-list.component').then(m => m.CommissionListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'quote-to-cash',
    loadComponent: () => import('./features/quote-to-cash/quote-to-cash-workflow/quote-to-cash-workflow.component').then(m => m.QuoteToCashWorkflowComponent),
    canActivate: [authGuard]
  },
  {
    path: 'pricebooks',
    loadComponent: () => import('./features/pricebooks/pricebook-list/pricebook-list.component').then(m => m.PriceBookListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'pricebooks/:id',
    loadComponent: () => import('./features/pricebooks/pricebook-detail/pricebook-detail.component').then(m => m.PriceBookDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'territories',
    loadComponent: () => import('./features/territories/territory-list/territory-list.component').then(m => m.TerritoryListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'territories/:id',
    loadComponent: () => import('./features/territories/territory-detail/territory-detail.component').then(m => m.TerritoryDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'sales-forecasts',
    loadComponent: () => import('./features/sales-forecasts/forecast-list/forecast-list.component').then(m => m.ForecastListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'sales-forecasts/:id',
    loadComponent: () => import('./features/sales-forecasts/forecast-detail/forecast-detail.component').then(m => m.ForecastDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'sla/definitions',
    loadComponent: () => import('./features/sla/sla-definition-list/sla-definition-list.component').then(m => m.SlaDefinitionListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'sla/definitions/:id',
    loadComponent: () => import('./features/sla/sla-definition-list/sla-definition-list.component').then(m => m.SlaDefinitionListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'sla/tracking',
    loadComponent: () => import('./features/sla/sla-tracking-dashboard/sla-tracking-dashboard.component').then(m => m.SlaTrackingDashboardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'revenue-recognition/rules',
    loadComponent: () => import('./features/revenue-recognition/revenue-rule-list/revenue-rule-list.component').then(m => m.RevenueRuleListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'revenue-recognition/summary',
    loadComponent: () => import('./features/revenue-recognition/revenue-summary/revenue-summary.component').then(m => m.RevenueSummaryComponent),
    canActivate: [authGuard]
  },
  {
    path: 'campaigns',
    loadComponent: () => import('./features/campaigns/campaign-list/campaign-list.component').then(m => m.CampaignListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'campaigns/:id',
    loadComponent: () => import('./features/campaigns/campaign-detail/campaign-detail.component').then(m => m.CampaignDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'invoices',
    loadComponent: () => import('./features/invoices/invoice-list/invoice-list.component').then(m => m.InvoiceListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'invoices/:id',
    loadComponent: () => import('./features/invoices/invoice-detail/invoice-detail.component').then(m => m.InvoiceDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'workflows',
    loadComponent: () => import('./features/workflows/workflow-list/workflow-list.component').then(m => m.WorkflowListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'workflows/:id',
    loadComponent: () => import('./features/workflows/workflow-detail/workflow-detail.component').then(m => m.WorkflowDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'integrations',
    loadComponent: () => import('./features/integrations/integration-list/integration-list.component').then(m => m.IntegrationListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'integrations/:id',
    loadComponent: () => import('./features/integrations/integration-detail/integration-detail.component').then(m => m.IntegrationDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'settings',
    loadComponent: () => import('./features/settings/settings-list/settings-list.component').then(m => m.SettingsListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'rbac/roles',
    loadComponent: () => import('./features/rbac/role-list/role-list.component').then(m => m.RoleListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'audit',
    loadComponent: () => import('./features/audit/audit-log-list/audit-log-list.component').then(m => m.AuditLogListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'import-export',
    loadComponent: () => import('./features/import-export/import-export-list/import-export-list.component').then(m => m.ImportExportListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'search',
    loadComponent: () => import('./features/search/search-results/search-results.component').then(m => m.SearchResultsComponent),
    canActivate: [authGuard]
  },
  {
    path: 'duplicates',
    loadComponent: () => import('./features/duplicates/duplicate-list/duplicate-list.component').then(m => m.DuplicateListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'contracts',
    loadComponent: () => import('./features/contracts/contract-list/contract-list.component').then(m => m.ContractListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'contracts/:id',
    loadComponent: () => import('./features/contracts/contract-detail/contract-detail.component').then(m => m.ContractDetailComponent),
    canActivate: [authGuard]
  },
  {
    path: 'settings/security',
    loadComponent: () => import('./features/security/security-settings/security-settings.component').then(m => m.SecuritySettingsComponent),
    canActivate: [authGuard]
  },
  {
    path: 'security/2fa/setup/:userId',
    loadComponent: () => import('./features/security/two-factor-setup/two-factor-setup.component').then(m => m.TwoFactorSetupComponent),
    canActivate: [authGuard]
  },
  {
    path: 'custom-fields',
    loadComponent: () => import('./features/custom-fields/custom-field-list/custom-field-list.component').then(m => m.CustomFieldListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'tags',
    loadComponent: () => import('./features/tags/tag-list/tag-list.component').then(m => m.TagListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'timeline/:entityType/:entityId',
    loadComponent: () => import('./features/timeline/activity-timeline/activity-timeline.component').then(m => m.ActivityTimelineComponent),
    canActivate: [authGuard]
  },
  {
    path: 'validation-rules',
    loadComponent: () => import('./features/validation/validation-rule-list/validation-rule-list.component').then(m => m.ValidationRuleListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'saved-searches',
    loadComponent: () => import('./features/search/saved-searches/saved-searches.component').then(m => m.SavedSearchesComponent),
    canActivate: [authGuard]
  },
  {
    path: 'field-permissions',
    loadComponent: () => import('./features/permissions/field-permission-matrix/field-permission-matrix.component').then(m => m.FieldPermissionMatrixComponent),
    canActivate: [authGuard]
  },
 
 {
  path: 'permissions',
  loadComponent: () =>
    import('./features/permissions/field-permission-matrix/field-permission-matrix.component')
      .then(m => m.FieldPermissionMatrixComponent),
  canActivate: [authGuard],
  data: {
    permission: 'rbac.permission.read'
  }
}


,
  {
    path: 'import/wizard',
    loadComponent: () => import('./features/import-export/import-wizard/import-wizard.component').then(m => m.ImportWizardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'reports',
    loadComponent: () => import('./features/reports/report-list/report-list.component').then(m => m.ReportListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'reports/:id',
    loadComponent: () => import('./features/reports/report-viewer/report-viewer.component').then(m => m.ReportViewerComponent),
    canActivate: [authGuard]
  },
  {
    path: 'dashboards',
    loadComponent: () => import('./features/dashboards/dashboard-list/dashboard-list.component').then(m => m.DashboardListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'dashboards/:id',
    loadComponent: () => import('./features/dashboards/dashboard-viewer/dashboard-viewer.component').then(m => m.DashboardViewerComponent),
    canActivate: [authGuard]
  },
  {
    path: 'scheduled-reports',
    loadComponent: () => import('./features/scheduled-reports/scheduled-report-list/scheduled-report-list.component').then(m => m.ScheduledReportListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'business-hours',
    loadComponent: () => import('./features/business-hours/business-hours-list/business-hours-list.component').then(m => m.BusinessHoursListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'security-groups',
    loadComponent: () => import('./features/security-groups/security-group-list/security-group-list.component').then(m => m.SecurityGroupListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'search/advanced',
    loadComponent: () => import('./features/search/advanced-search/advanced-search.component').then(m => m.AdvancedSearchComponent),
    canActivate: [authGuard]
  },
  {
    path: 'favorites',
    loadComponent: () => import('./features/favorites/favorite-list/favorite-list.component').then(m => m.FavoriteListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'surveys',
    loadComponent: () => import('./features/surveys/survey-list/survey-list.component').then(m => m.SurveyListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'surveys/new',
    loadComponent: () => import('./features/surveys/survey-builder/survey-builder.component').then(m => m.SurveyBuilderComponent),
    canActivate: [authGuard]
  },
  {
    path: 'surveys/:id/edit',
    loadComponent: () => import('./features/surveys/survey-builder/survey-builder.component').then(m => m.SurveyBuilderComponent),
    canActivate: [authGuard]
  },
  {
    path: 'knowledge-base/articles',
    loadComponent: () => import('./features/knowledge-base/article-list/article-list.component').then(m => m.ArticleListComponent),
    canActivate: [authGuard]
  },
  {
    path: 'knowledge-base/articles/new',
    loadComponent: () => import('./features/knowledge-base/article-editor/article-editor.component').then(m => m.ArticleEditorComponent),
    canActivate: [authGuard]
  },
  {
  path: 'knowledge-base/articles/:id',
  loadComponent: () =>
    import('./features/knowledge-base/article-editor/article-editor.component')
      .then(m => m.ArticleEditorComponent),
  canActivate: [authGuard]
},
  {
    path: 'knowledge-base/articles/:id/edit',
    loadComponent: () => import('./features/knowledge-base/article-editor/article-editor.component').then(m => m.ArticleEditorComponent),
    canActivate: [authGuard]
  },
 {
  path: 'notifications',
  loadComponent: () =>
    import('./features/notifications/notification-center/notification-center.component')
      .then(m => m.NotificationCenterComponent),
  canActivate: [authGuard]
}

,
  {
    path: 'i18n/translations',
    loadComponent: () => import('./features/i18n/translation-management/translation-management.component').then(m => m.TranslationManagementComponent),
    canActivate: [authGuard]
  },
  {
    path: 'themes',
    loadComponent: () => import('./features/themes/theme-customization/theme-customization.component').then(m => m.ThemeCustomizationComponent),
    canActivate: [authGuard]
  },
  {
    path: 'module-builder',
    loadComponent: () => import('./features/module-builder/module-builder/module-builder.component').then(m => m.ModuleBuilderComponent),
    canActivate: [authGuard]
  },
  {
    path: 'studio',
    loadComponent: () => import('./features/studio/studio-customization/studio-customization.component').then(m => m.StudioCustomizationComponent),
    canActivate: [authGuard]
  },
  {
    path: 'dynamic-fields',
    loadComponent: () => import('./features/dynamic-fields/dynamic-fields-management/dynamic-fields-management.component').then(m => m.DynamicFieldsManagementComponent),
    canActivate: [authGuard]
  },
  
  {
    path: '**',
    redirectTo: '/login'
  }
];


