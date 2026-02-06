export enum WidgetType {
  METRIC = 'METRIC',
  CHART = 'CHART',
  TABLE = 'TABLE',
  LIST = 'LIST',
  KANBAN = 'KANBAN',
  CALENDAR = 'CALENDAR',
  MAP = 'MAP',
  ACTIVITY_FEED = 'ACTIVITY_FEED',
  CUSTOM = 'CUSTOM'
}

export interface Dashboard {
  id?: string;
  dashboardName: string;
  description?: string;
  userId?: string;
  layoutConfig: string; // JSON
  widgetConfigs: string; // JSON array
  refreshInterval?: number; // seconds
  isDefault?: boolean;
  isShared?: boolean;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
  widgets?: Widget[];
}

export interface Widget {
  id?: string;
  dashboardId?: string;
  widgetType: WidgetType;
  widgetTitle: string;
  positionX: number;
  positionY: number;
  width: number;
  height: number;
  dataSource?: string; // JSON
  displayConfig?: string; // JSON
  filterConfig?: string; // JSON
  refreshInterval?: number; // seconds
  displayOrder?: number;
  isVisible?: boolean;
  createdAt?: string;
  updatedAt?: string;
  data?: { [key: string]: any }; // Runtime data
}

export interface LayoutConfig {
  columns: number;
  rowHeight: number;
  margin: number[];
}


