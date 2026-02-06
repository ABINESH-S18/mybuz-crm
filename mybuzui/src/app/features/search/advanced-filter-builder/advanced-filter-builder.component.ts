import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { SearchFilter, FilterOperator, FilterLogic } from '../../../core/models/advanced-search.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-advanced-filter-builder',
  templateUrl: './advanced-filter-builder.component.html',
  styleUrls: ['./advanced-filter-builder.component.scss']
})
export class AdvancedFilterBuilderComponent implements OnInit {
  @Input() entityType: string = '';
  @Input() availableFields: { name: string; label: string; type: string }[] = [];
  @Input() filters: SearchFilter[] = [];
  @Output() filtersChange = new EventEmitter<SearchFilter[]>();

  filterOperators = Object.values(FilterOperator);
  filterLogic = FilterLogic;
  showBuilder = false;

  constructor(private messageService: MessageService) {}

  ngOnInit(): void {
    if (this.filters.length === 0) {
      this.addFilter();
    }
  }

  addFilter(): void {
    this.filters.push({
      fieldName: '',
      operator: FilterOperator.EQUALS,
      value: '',
      logic: FilterLogic.AND
    });
    this.emitFilters();
  }

  removeFilter(index: number): void {
    this.filters.splice(index, 1);
    if (this.filters.length === 0) {
      this.addFilter();
    }
    this.emitFilters();
  }

  onFilterChange(): void {
    this.emitFilters();
  }

  emitFilters(): void {
    // Remove empty filters
    const validFilters = this.filters.filter(f => 
      f.fieldName && f.operator && 
      (f.value !== undefined && f.value !== null && f.value !== '' || 
       f.operator === FilterOperator.IS_NULL || 
       f.operator === FilterOperator.IS_NOT_NULL ||
       f.operator === FilterOperator.IS_EMPTY ||
       f.operator === FilterOperator.IS_NOT_EMPTY)
    );
    this.filtersChange.emit(validFilters);
  }

  getOperatorLabel(operator: FilterOperator): string {
    const labels: { [key: string]: string } = {
      'EQUALS': 'Equals',
      'NOT_EQUALS': 'Not Equals',
      'CONTAINS': 'Contains',
      'NOT_CONTAINS': 'Not Contains',
      'STARTS_WITH': 'Starts With',
      'ENDS_WITH': 'Ends With',
      'GREATER_THAN': 'Greater Than',
      'GREATER_THAN_OR_EQUAL': 'Greater Than or Equal',
      'LESS_THAN': 'Less Than',
      'LESS_THAN_OR_EQUAL': 'Less Than or Equal',
      'BETWEEN': 'Between',
      'IN': 'In',
      'NOT_IN': 'Not In',
      'IS_NULL': 'Is Null',
      'IS_NOT_NULL': 'Is Not Null',
      'IS_EMPTY': 'Is Empty',
      'IS_NOT_EMPTY': 'Is Not Empty'
    };
    return labels[operator] || operator;
  }

  requiresValue(operator: FilterOperator): boolean {
    return ![
      FilterOperator.IS_NULL,
      FilterOperator.IS_NOT_NULL,
      FilterOperator.IS_EMPTY,
      FilterOperator.IS_NOT_EMPTY
    ].includes(operator);
  }

  requiresMultipleValues(operator: FilterOperator): boolean {
    return [
      FilterOperator.BETWEEN,
      FilterOperator.IN,
      FilterOperator.NOT_IN
    ].includes(operator);
  }

  getFieldType(fieldName: string): string {
    const field = this.availableFields.find(f => f.name === fieldName);
    return field?.type || 'text';
  }
}


