export enum FilterOperator {
  EQUALS = 'EQUALS',
  NOT_EQUALS = 'NOT_EQUALS',
  CONTAINS = 'CONTAINS',
  NOT_CONTAINS = 'NOT_CONTAINS',
  STARTS_WITH = 'STARTS_WITH',
  ENDS_WITH = 'ENDS_WITH',
  GREATER_THAN = 'GREATER_THAN',
  GREATER_THAN_OR_EQUAL = 'GREATER_THAN_OR_EQUAL',
  LESS_THAN = 'LESS_THAN',
  LESS_THAN_OR_EQUAL = 'LESS_THAN_OR_EQUAL',
  BETWEEN = 'BETWEEN',
  IN = 'IN',
  NOT_IN = 'NOT_IN',
  IS_NULL = 'IS_NULL',
  IS_NOT_NULL = 'IS_NOT_NULL',
  IS_EMPTY = 'IS_EMPTY',
  IS_NOT_EMPTY = 'IS_NOT_EMPTY'
}

export enum FilterLogic {
  AND = 'AND',
  OR = 'OR'
}

export interface SearchFilter {
  fieldName?: string;
  operator?: FilterOperator;
  value?: any;
  values?: any[]; // For IN, NOT_IN, BETWEEN
  logic?: FilterLogic;
  subFilters?: SearchFilter[]; // For nested filters
}

export interface AdvancedSearchRequest {
  entityType: string;
  filters?: SearchFilter[];
  sortField?: string;
  sortDirection?: 'ASC' | 'DESC';
  page?: number;
  size?: number;
}

export interface SavedSearch {
  id?: string;
  searchName: string;
  entityType: string;
  filterCriteria: string; // JSON string
  userId?: string;
  isShared?: boolean;
  isDefault?: boolean;
  description?: string;
  createdAt?: string;
  updatedAt?: string;
}


