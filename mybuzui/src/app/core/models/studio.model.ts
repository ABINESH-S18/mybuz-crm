export enum ViewType {
  LIST_VIEW = 'LIST_VIEW',
  DETAIL_VIEW = 'DETAIL_VIEW',
  EDIT_VIEW = 'EDIT_VIEW',
  QUICK_CREATE = 'QUICK_CREATE',
  SEARCH_VIEW = 'SEARCH_VIEW'
}

export enum WidgetType {
  CHART = 'CHART',
  TABLE = 'TABLE',
  LIST = 'LIST',
  FORM = 'FORM',
  CALENDAR = 'CALENDAR',
  MAP = 'MAP',
  ACTIVITY_FEED = 'ACTIVITY_FEED',
  RELATED_RECORDS = 'RELATED_RECORDS',
  NOTES = 'NOTES',
  ATTACHMENTS = 'ATTACHMENTS',
  CUSTOM = 'CUSTOM'
}

export interface Layout {
  id?: string;
  entityType: string;
  viewType: ViewType;
  userId?: string;
  layoutName?: string;
  layoutConfig?: any; // JSON for layout structure
  isDefault?: boolean;
  isActive?: boolean;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Widget {
  id?: string;
  widgetName: string;
  displayName: string;
  description?: string;
  widgetType: WidgetType;
  componentPath?: string;
  widgetConfig?: any;
  isSystem?: boolean;
  isActive?: boolean;
  icon?: string;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}


