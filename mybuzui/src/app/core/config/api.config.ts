export const API_CONFIG = {
  baseUrl: 'http://localhost:7080/api',
  //baseUrl: 'http://192.168.2.111:6080/api',
  endpoints: {
    auth: {
      login: '/auth/login',
      register: '/auth/register',
      validate: '/auth/validate',
      verify2FA: '/auth/verify-2fa',
      changePassword: '/auth/change-password'
    },
    users: {
      list: '/users',
      get: '/users',
      update: '/users',
      delete: '/users'
    },
    accounts: {
      list: '/accounts',
      get: '/accounts',
      create: '/accounts',
      update: '/accounts',
      delete: '/accounts',
      search: '/accounts',
      byParent: '/accounts/parent'
    },
    contacts: {
      list: '/contacts',
      get: '/contacts',
      create: '/contacts',
      update: '/contacts',
      delete: '/contacts',
      search: '/contacts',
      byAccount: '/contacts/account'
    },
    leads: {
      list: '/leads',
      get: '/leads',
      create: '/leads',
      update: '/leads',
      delete: '/leads',
      search: '/leads',
      convert: '/leads'
    },
    opportunities: {
      list: '/opportunities',
      get: '/opportunities',
      create: '/opportunities',
      update: '/opportunities',
      delete: '/opportunities',
      search: '/opportunities',
      pipeline: '/opportunities/pipeline',
      byAccount: '/opportunities/account',
      byContact: '/opportunities/contact'
    },
    activities: {
      list: '/activities',
      get: '/activities',
      create: '/activities',
      update: '/activities',
      delete: '/activities',
      search: '/activities',
      byType: '/activities',
      byRelated: '/activities/related',
      byAssigned: '/activities/assigned'
    },
    taskTypes: {
      list: '/task-types',
      get: '/task-types',
      create: '/task-types',
      update: '/task-types',
      delete: '/task-types',
      byCode: '/task-types/code',
      active: '/task-types'
    },
    cases: {
      list: '/cases',
      get: '/cases',
      create: '/cases',
      update: '/cases',
      delete: '/cases',
      search: '/cases',
      byNumber: '/cases/number',
      byAccount: '/cases/account',
      byContact: '/cases/contact',
      byAssigned: '/cases/assigned'
    },
    documents: {
      list: '/documents',
      get: '/documents',
      upload: '/documents/upload',
      download: '/documents',
      update: '/documents',
      delete: '/documents',
      search: '/documents',
      byRelated: '/documents/related',
      byUploaded: '/documents/uploaded'
    },
    events: {
      list: '/events',
      get: '/events',
      create: '/events',
      update: '/events',
      delete: '/events',
      search: '/events',
      upcoming: '/events/upcoming',
      byDateRange: '/events',
      byOrganizer: '/events/organizer',
      byRelated: '/events/related'
    },
    reports: {
      base: '/reports',
      entity: '/reports/entity',
      category: '/reports/category',
      shared: '/reports/shared',
      dashboard: '/reports/dashboard',
      opportunityPipeline: '/reports/opportunity-pipeline',
      sales: '/reports/sales',
      cases: '/reports/cases',
      activities: '/reports/activities'
    },
    emails: {
      list: '/emails',
      get: '/emails',
      create: '/emails',
      send: '/emails/send',
      update: '/emails',
      delete: '/emails',
      search: '/emails',
      unread: '/emails/unread',
      starred: '/emails/starred',
      important: '/emails/important',
      byRelated: '/emails/related',
      markRead: '/emails',
      toggleStar: '/emails'
    },
    products: {
      list: '/products',
      get: '/products',
      create: '/products',
      update: '/products',
      delete: '/products',
      search: '/products',
      byCode: '/products/code',
      active: '/products',
      lowStock: '/products/low-stock'
    },
    quotes: {
      list: '/quotes',
      get: '/quotes',
      create: '/quotes',
      update: '/quotes',
      delete: '/quotes',
      search: '/quotes',
      byNumber: '/quotes/number',
      byAccount: '/quotes/account',
      byContact: '/quotes/contact',
      byOpportunity: '/quotes/opportunity'
    },
    campaigns: {
      list: '/campaigns',
      get: '/campaigns',
      create: '/campaigns',
      update: '/campaigns',
      delete: '/campaigns',
      search: '/campaigns',
      byUser: '/campaigns/user',
      members: '/campaigns',
      addMember: '/campaigns',
      removeMember: '/campaigns'
    },
    invoices: {
      list: '/invoices',
      get: '/invoices',
      create: '/invoices',
      update: '/invoices',
      delete: '/invoices',
      search: '/invoices',
      byNumber: '/invoices/number',
      byAccount: '/invoices/account',
      byContact: '/invoices/contact',
      byQuote: '/invoices/quote',
      overdue: '/invoices/overdue',
      addPayment: '/invoices'
    },
    orders: {
      list: '/orders',
      get: '/orders',
      create: '/orders',
      update: '/orders',
      delete: '/orders',
      search: '/orders',
      byAccount: '/orders',
      byQuote: '/orders',
      updateStatus: '/orders',
      updatePaymentStatus: '/orders',
      updateTracking: '/orders'
    },
    payments: {
      list: '/payments',
      get: '/payments',
      create: '/payments',
      update: '/payments',
      delete: '/payments',
      updateStatus: '/payments',
      summary: '/payments/summary',
      totalByInvoice: '/payments/invoice',
      totalByAccount: '/payments/account'
    },
    commissions: {
      list: '/commissions',
      get: '/commissions',
      calculate: '/commissions/calculate',
      updateStatus: '/commissions',
      updatePayment: '/commissions',
      summary: '/commissions/summary',
      totalByUser: '/commissions/users',
      plans: {
        list: '/commissions/plans',
        get: '/commissions/plans',
        create: '/commissions/plans',
        update: '/commissions/plans'
      }
    },
    quoteToCash: {
      quoteToOrder: '/quote-to-cash/quote-to-order',
      orderToInvoice: '/quote-to-cash/order-to-invoice',
      quoteToInvoice: '/quote-to-cash/quote-to-invoice'
    },
    priceBooks: {
      list: '/price-books',
      get: '/price-books',
      default: '/price-books/default',
      create: '/price-books',
      update: '/price-books',
      delete: '/price-books',
      entries: '/price-books',
      productPrice: '/price-books/product-price'
    },
    productCatalog: {
      variants: '/products/catalog',
      bundles: '/products/catalog',
      inventory: '/products/catalog/inventory',
      attributes: '/products/catalog/attributes',
      relationships: '/products/catalog'
    },
    territories: {
      list: '/territories',
      get: '/territories',
      create: '/territories',
      update: '/territories',
      delete: '/territories',
      children: '/territories',
      assignments: '/territories',
      userAssignments: '/territories/users'
    },
    salesForecasts: {
      list: '/sales-forecasts',
      get: '/sales-forecasts',
      create: '/sales-forecasts',
      update: '/sales-forecasts',
      delete: '/sales-forecasts',
      summary: '/sales-forecasts',
      calculate: '/sales-forecasts'
    },
    sla: {
      definitions: '/sla/definitions',
      getDefinition: '/sla/definitions',
      createDefinition: '/sla/definitions',
      updateDefinition: '/sla/definitions',
      tracking: {
        initialize: '/sla/tracking/initialize',
        get: '/sla/tracking',
        updateFirstResponse: '/sla/tracking',
        updateResolution: '/sla/tracking',
        breached: '/sla/tracking/breached',
        overdueFirstResponse: '/sla/tracking/overdue/first-response',
        overdueResolution: '/sla/tracking/overdue/resolution'
      }
    },
    revenueRecognition: {
      rules: '/revenue-recognition/rules',
      getRule: '/revenue-recognition/rules',
      createRule: '/revenue-recognition/rules',
      updateRule: '/revenue-recognition/rules',
      schedules: {
        create: '/revenue-recognition/schedules/create',
        getForEntity: '/revenue-recognition/schedules/entity',
        recognize: '/revenue-recognition/schedules'
      },
      summary: '/revenue-recognition/summary',
      accountRecognized: '/revenue-recognition/account',
      accountDeferred: '/revenue-recognition/account'
    },
    opportunityProducts: {
      list: '/opportunities',
      add: '/opportunities',
      update: '/opportunities',
      delete: '/opportunities'
    },
    notifications: {
      list: '/notifications/user',
      get: '/notifications',
      create: '/notifications',
      update: '/notifications',
      delete: '/notifications',
      unreadCount: '/notifications/user',
      markRead: '/notifications',
      markAllRead: '/notifications/user'
    },
    workflows: {
      list: '/workflows',
      get: '/workflows',
      create: '/workflows',
      update: '/workflows',
      delete: '/workflows',
      search: '/workflows',
      execute: '/workflows/execute'
    },
    integrations: {
      list: '/integrations',
      get: '/integrations',
      create: '/integrations',
      update: '/integrations',
      delete: '/integrations',
      search: '/integrations',
      test: '/integrations',
      logs: '/integrations',
      webhook: '/integrations/webhook'
    },
    settings: {
      list: '/settings',
      get: '/settings',
      create: '/settings',
      update: '/settings',
      delete: '/settings',
      search: '/settings',
      public: '/settings/public',
      categories: '/settings/categories',
      byCategory: '/settings',
      byCategoryAndKey: '/settings',
      map: '/settings',
      bulk: '/settings/bulk'
    },
    roles: {
      list: '/roles',
      get: '/roles',
      create: '/roles',
      update: '/roles',
      delete: '/roles',
      search: '/roles'
    },
    permissions: {
      list: '/permissions',
      get: '/permissions',
      create: '/permissions',
      update: '/permissions',
      delete: '/permissions',
      search: '/permissions',
      resources: '/permissions/resources'
    },
    userRoles: {
      list: '/user-roles',
      assign: '/user-roles',
      remove: '/user-roles',
      permissions: '/user-roles',
      check: '/user-roles'
    },
    audit: {
      list: '/audit',
      create: '/audit',
      entity: '/audit/entity',
      user: '/audit/user',
      action: '/audit/action',
      entityTypes: '/audit/entity-types',
      actions: '/audit/actions',
      count: '/audit/entity'
    },
    import: {
      list: '/import',
      create: '/import',
      get: '/import',
      cancel: '/import',
      errorFile: '/import',
      preview: '/import/preview'
    },
    export: {
      list: '/export',
      create: '/export',
      get: '/export',
      cancel: '/export',
      download: '/export'
    },
    search: {
      search: '/search',
      quick: '/search/quick'
    },
    duplicates: {
      check: '/duplicates/check',
      rules: '/duplicates/rules',
      records: '/duplicates/records'
    },
    bulkOperations: {
      list: '/bulk-operations',
      preview: '/bulk-operations/preview',
      execute: '/bulk-operations/execute'
    },
    pdfTemplates: {
      list: '/pdf-templates',
      generate: '/pdf-templates/generate'
    },
    contracts: {
      list: '/contracts',
      get: '/contracts',
      create: '/contracts',
      update: '/contracts',
      delete: '/contracts',
      search: '/contracts',
      byAccount: '/contracts/account',
      expiring: '/contracts/expiring',
      renewalDue: '/contracts/renewal-due'
    },
    security: {
      twoFactorSetup: '/security/2fa/setup',
      twoFactorEnable: '/security/2fa/enable',
      twoFactorDisable: '/security/2fa/disable',
      twoFactorStatus: '/security/2fa/status',
      passwordPolicies: '/security/password-policies',
      userSecurity: '/security/user'
    },
    customFields: {
      base: '/custom-fields',
      entity: '/custom-fields/entity',
      values: '/custom-fields/values'
    },
    tags: {
      base: '/tags',
      entity: '/tags/entity'
    },
    categories: {
      base: '/categories',
      entity: '/categories/entity',
      tree: '/categories/tree'
    },
    timeline: {
      base: '/timeline',
      entity: '/timeline/entity',
      filter: '/timeline/filter'
    },
    validationRules: {
      base: '/validation-rules',
      entity: '/validation-rules/entity',
      validate: '/validation-rules/validate'
    },
    advancedSearch: {
      saved: '/advanced-search/saved',
      validate: '/advanced-search/validate'
    },
    fieldPermissions: {
      base: '/field-permissions',
      entity: '/field-permissions/entity',
      matrix: '/field-permissions/matrix',
      bulk: '/field-permissions/bulk',
      check: '/field-permissions/check'
    },
    dashboards: {
      base: '/dashboards',
      user: '/dashboards/user',
      shared: '/dashboards/shared',
      default: '/dashboards/default'
    },
    scheduledReports: {
      base: '/scheduled-reports',
      user: '/scheduled-reports/user',
      report: '/scheduled-reports/report'
    },
    businessHours: {
      base: '/business-hours',
      entity: '/business-hours/entity',
      default: '/business-hours/default',
      check: '/business-hours/check'
    },
    holidays: {
      base: '/holidays',
      entity: '/holidays/entity',
      range: '/holidays/range'
    },
    securityGroups: {
      base: '/security-groups',
      user: '/security-groups/users'
    },
    acl: {
      base: '/acl/rules',
      group: '/acl/groups',
      check: '/acl/check'
    },
    elasticsearch: {
      index: '/elasticsearch/index',
      bulk: '/elasticsearch/index/bulk',
      entity: '/elasticsearch/index/entity',
      search: '/elasticsearch/search',
      suggestions: '/elasticsearch/suggestions'
    },
    favorites: {
      base: '/favorites',
      user: '/favorites/user',
      check: '/favorites/user',
      count: '/favorites/user'
    },
    surveys: {
      base: '/surveys',
      active: '/surveys/active',
      creator: '/surveys/creator'
    },
    knowledgeBase: {
      articles: '/knowledge-base/articles',
      categories: '/knowledge-base/categories'
    },
    i18n: {
      languages: '/i18n/languages',
      translations: '/i18n/translations'
    },
    relationships: {
      base: '/relationships',
      entity: '/relationships/entity'
    },
    themes: {
      base: '/themes',
      active: '/themes/active',
      user: '/themes/user'
    },
    moduleBuilder: {
      modules: '/module-builder/modules'
    },
    studio: {
      layouts: '/studio/layouts',
      widgets: '/studio/widgets'
    },
    dynamicFields: '/dynamic-fields',
    graphql: '/graphql'
  }
};


