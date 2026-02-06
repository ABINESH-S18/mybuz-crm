export interface ForecastLineItem {
  id?: string;
  forecastId?: string;
  productId?: string;
  productName?: string;
  quantity: number;
  unitPrice: number;
  totalAmount: number;
  probability?: number;
  notes?: string;
}

export interface SalesForecast {
  id?: string;
  name: string;
  description?: string;
  forecastType: string; // Opportunity-Based, Historical, Pipeline, Custom
  forecastPeriod: string; // Monthly, Quarterly, Yearly
  startDate: string;
  endDate: string;
  territoryId?: string;
  territoryName?: string;
  userId?: string;
  userName?: string;
  status?: string; // Draft, Active, Closed, Cancelled
  totalAmount?: number;
  weightedAmount?: number;
  probability?: number;
  lineItems?: ForecastLineItem[];
  createdAt?: string;
  updatedAt?: string;
}

export interface ForecastSummary {
  totalAmount: number;
  weightedAmount: number;
  averageProbability: number;
  itemCount: number;
  byTerritory?: { [key: string]: number };
  byProduct?: { [key: string]: number };
  byUser?: { [key: string]: number };
}

export const FORECAST_TYPES = [
  'Opportunity-Based',
  'Historical',
  'Pipeline',
  'Custom'
];

export const FORECAST_PERIODS = [
  'Monthly',
  'Quarterly',
  'Yearly'
];

export const FORECAST_STATUSES = [
  'Draft',
  'Active',
  'Closed',
  'Cancelled'
];


