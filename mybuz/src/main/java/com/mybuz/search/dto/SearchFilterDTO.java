package com.mybuz.search.dto;

import java.util.List;

public class SearchFilterDTO {
    
    public enum FilterOperator {
        EQUALS,
        NOT_EQUALS,
        CONTAINS,
        NOT_CONTAINS,
        STARTS_WITH,
        ENDS_WITH,
        GREATER_THAN,
        GREATER_THAN_OR_EQUAL,
        LESS_THAN,
        LESS_THAN_OR_EQUAL,
        BETWEEN,
        IN,
        NOT_IN,
        IS_NULL,
        IS_NOT_NULL,
        IS_EMPTY,
        IS_NOT_EMPTY
    }
    
    public enum FilterLogic {
        AND,
        OR
    }
    
    private String fieldName;
    private FilterOperator operator;
    private Object value;
    private List<Object> values; // For IN, NOT_IN, BETWEEN
    private FilterLogic logic = FilterLogic.AND;
    private List<SearchFilterDTO> subFilters; // For nested filters
    
    // Getters and Setters
    public String getFieldName() {
        return fieldName;
    }
    
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
    
    public FilterOperator getOperator() {
        return operator;
    }
    
    public void setOperator(FilterOperator operator) {
        this.operator = operator;
    }
    
    public Object getValue() {
        return value;
    }
    
    public void setValue(Object value) {
        this.value = value;
    }
    
    public List<Object> getValues() {
        return values;
    }
    
    public void setValues(List<Object> values) {
        this.values = values;
    }
    
    public FilterLogic getLogic() {
        return logic;
    }
    
    public void setLogic(FilterLogic logic) {
        this.logic = logic;
    }
    
    public List<SearchFilterDTO> getSubFilters() {
        return subFilters;
    }
    
    public void setSubFilters(List<SearchFilterDTO> subFilters) {
        this.subFilters = subFilters;
    }
}

