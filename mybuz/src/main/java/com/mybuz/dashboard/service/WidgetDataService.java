package com.mybuz.dashboard.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.dashboard.dto.WidgetDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WidgetDataService {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public Map<String, Object> fetchWidgetData(WidgetDTO widget) {
        try {
            // Parse data source configuration
            Map<String, Object> dataSource = objectMapper.readValue(
                widget.getDataSource(),
                new TypeReference<Map<String, Object>>() {}
            );
            
            String sourceType = (String) dataSource.get("type");
            
            // For now, return mock data based on widget type
            // In production, this would call appropriate services
            Map<String, Object> data = new HashMap<>();
            
            switch (widget.getWidgetType()) {
                case METRIC:
                    data = fetchMetricData(dataSource);
                    break;
                case CHART:
                    data = fetchChartData(dataSource);
                    break;
                case TABLE:
                    data = fetchTableData(dataSource);
                    break;
                case LIST:
                    data = fetchListData(dataSource);
                    break;
                default:
                    data.put("message", "Data source not implemented");
            }
            
            return data;
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch widget data: " + e.getMessage());
            return error;
        }
    }
    
    private Map<String, Object> fetchMetricData(Map<String, Object> dataSource) {
        Map<String, Object> data = new HashMap<>();
        data.put("value", 0);
        data.put("label", "Metric");
        data.put("change", 0);
        data.put("changePercent", 0);
        return data;
    }
    
    private Map<String, Object> fetchChartData(Map<String, Object> dataSource) {
        Map<String, Object> data = new HashMap<>();
        data.put("labels", new String[]{"Jan", "Feb", "Mar", "Apr", "May"});
        data.put("datasets", new Object[]{
            Map.of("label", "Data", "data", new int[]{10, 20, 30, 40, 50})
        });
        return data;
    }
    
    private Map<String, Object> fetchTableData(Map<String, Object> dataSource) {
        Map<String, Object> data = new HashMap<>();
        data.put("columns", new String[]{"Column 1", "Column 2", "Column 3"});
        data.put("rows", new Object[0]);
        return data;
    }
    
    private Map<String, Object> fetchListData(Map<String, Object> dataSource) {
        Map<String, Object> data = new HashMap<>();
        data.put("items", new Object[0]);
        return data;
    }
}

