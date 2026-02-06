package com.mybuz.importexport.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Service
public class FileProcessorService {
    
    public List<String> readCsvHeaders(Path filePath) throws IOException, CsvException {
        try (CSVReader reader = new CSVReader(new FileReader(filePath.toFile()))) {
            String[] headers = reader.readNext();
            return headers != null ? Arrays.asList(headers) : new ArrayList<>();
        }
    }
    
    public List<Map<String, String>> readCsvData(Path filePath, boolean skipHeader) throws IOException, CsvException {
        List<Map<String, String>> data = new ArrayList<>();
        List<String> headers = readCsvHeaders(filePath);
        
        try (CSVReader reader = new CSVReader(new FileReader(filePath.toFile()))) {
            if (skipHeader) {
                reader.readNext(); // Skip header row
            }
            
            String[] line;
            while ((line = reader.readNext()) != null) {
                Map<String, String> row = new HashMap<>();
                for (int i = 0; i < headers.size() && i < line.length; i++) {
                    row.put(headers.get(i), line[i]);
                }
                data.add(row);
            }
        }
        
        return data;
    }
    
    public List<String> readExcelHeaders(Path filePath) throws IOException {
        Workbook workbook = getWorkbook(filePath);
        Sheet sheet = workbook.getSheetAt(0);
        Row headerRow = sheet.getRow(0);
        
        List<String> headers = new ArrayList<>();
        if (headerRow != null) {
            for (Cell cell : headerRow) {
                headers.add(getCellValueAsString(cell));
            }
        }
        
        workbook.close();
        return headers;
    }
    
    public List<Map<String, String>> readExcelData(Path filePath, boolean skipHeader) throws IOException {
        List<Map<String, String>> data = new ArrayList<>();
        Workbook workbook = getWorkbook(filePath);
        Sheet sheet = workbook.getSheetAt(0);
        
        int startRow = skipHeader ? 1 : 0;
        Row headerRow = sheet.getRow(0);
        
        if (headerRow == null) {
            workbook.close();
            return data;
        }
        
        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            headers.add(getCellValueAsString(cell));
        }
        
        for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            Map<String, String> rowData = new HashMap<>();
            for (int j = 0; j < headers.size(); j++) {
                Cell cell = row.getCell(j);
                rowData.put(headers.get(j), getCellValueAsString(cell));
            }
            data.add(rowData);
        }
        
        workbook.close();
        return data;
    }
    
    public byte[] writeCsv(List<String> headers, List<Map<String, Object>> data) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"));
        
        // Write headers
        writer.println(String.join(",", headers));
        
        // Write data
        for (Map<String, Object> row : data) {
            List<String> values = new ArrayList<>();
            for (String header : headers) {
                Object value = row.get(header);
                String strValue = value != null ? escapeCsvValue(value.toString()) : "";
                values.add(strValue);
            }
            writer.println(String.join(",", values));
        }
        
        writer.flush();
        return outputStream.toByteArray();
    }
    
    public byte[] writeExcel(List<String> headers, List<Map<String, Object>> data) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Export");
        
        // Create header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i));
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            cell.setCellStyle(headerStyle);
        }
        
        // Create data rows
        int rowNum = 1;
        for (Map<String, Object> row : data) {
            Row dataRow = sheet.createRow(rowNum++);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = dataRow.createCell(i);
                Object value = row.get(headers.get(i));
                setCellValue(cell, value);
            }
        }
        
        // Auto-size columns
        for (int i = 0; i < headers.size(); i++) {
            sheet.autoSizeColumn(i);
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream.toByteArray();
    }
    
    private Workbook getWorkbook(Path filePath) throws IOException {
        String fileName = filePath.getFileName().toString().toLowerCase();
        if (fileName.endsWith(".xlsx")) {
            return new XSSFWorkbook(Files.newInputStream(filePath));
        } else if (fileName.endsWith(".xls")) {
            return new HSSFWorkbook(Files.newInputStream(filePath));
        } else {
            throw new IllegalArgumentException("Unsupported Excel file format");
        }
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else if (value instanceof Date) {
            cell.setCellValue((Date) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }
    
    private String escapeCsvValue(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    public Map<String, String> suggestFieldMappings(List<String> csvHeaders, List<String> entityFields) {
        Map<String, String> mappings = new HashMap<>();
        
        for (String csvHeader : csvHeaders) {
            String normalizedCsv = normalizeFieldName(csvHeader);
            
            // Try exact match first
            for (String entityField : entityFields) {
                if (normalizedCsv.equals(normalizeFieldName(entityField))) {
                    mappings.put(csvHeader, entityField);
                    break;
                }
            }
            
            // Try partial match if no exact match
            if (!mappings.containsKey(csvHeader)) {
                for (String entityField : entityFields) {
                    String normalizedEntity = normalizeFieldName(entityField);
                    if (normalizedCsv.contains(normalizedEntity) || normalizedEntity.contains(normalizedCsv)) {
                        mappings.put(csvHeader, entityField);
                        break;
                    }
                }
            }
        }
        
        return mappings;
    }
    
    private String normalizeFieldName(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9]", "")
                .replaceAll("\\s+", "");
    }
}

