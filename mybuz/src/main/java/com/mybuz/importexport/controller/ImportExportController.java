package com.mybuz.importexport.controller;

import com.mybuz.importexport.dto.ExportJobDTO;
import com.mybuz.importexport.dto.ImportJobDTO;
import com.mybuz.importexport.service.ImportExportService;
import com.opencsv.exceptions.CsvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api")
//@CrossOrigin(origins = "*")
public class ImportExportController {
    
    @Autowired
    private ImportExportService importExportService;
    
    // Import endpoints
    @PostMapping("/import")
    public ResponseEntity<ImportJobDTO> createImportJob(
            @RequestParam("entityType") String entityType,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String mappingConfig,
            @RequestParam(required = false) String validationRules) throws IOException {
        ImportJobDTO job = importExportService.createImportJob(entityType, file, mappingConfig, validationRules);
        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }
    
    @GetMapping("/import")
    public ResponseEntity<Page<ImportJobDTO>> getAllImportJobs(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @RequestParam(required = false) String entityType) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        if (entityType != null && !entityType.isEmpty()) {
            return ResponseEntity.ok(importExportService.getImportJobsByEntityType(entityType, pageable));
        }
        
        return ResponseEntity.ok(importExportService.getAllImportJobs(pageable));
    }
    
    @GetMapping("/import/{id}")
    public ResponseEntity<ImportJobDTO> getImportJobById(@PathVariable UUID id) {
        return importExportService.getImportJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/import/{id}/cancel")
    public ResponseEntity<Void> cancelImportJob(@PathVariable UUID id) {
        importExportService.cancelImportJob(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/import/{id}/error-file")
    public ResponseEntity<byte[]> downloadErrorFile(@PathVariable UUID id) throws IOException {
        byte[] fileContent = importExportService.downloadErrorFile(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "errors.csv");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(fileContent);
    }
    
    // Export endpoints
    @PostMapping("/export")
    public ResponseEntity<ExportJobDTO> createExportJob(
            @RequestParam("entityType") String entityType,
            @RequestParam(value = "fileType", defaultValue = "CSV") String fileType,
            @RequestParam(required = false) String filterCriteria,
            @RequestParam(required = false) String fieldSelection) {
        ExportJobDTO job = importExportService.createExportJob(entityType, fileType, filterCriteria, fieldSelection);
        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }
    
    @GetMapping("/export")
    public ResponseEntity<Page<ExportJobDTO>> getAllExportJobs(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @RequestParam(required = false) String entityType) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        if (entityType != null && !entityType.isEmpty()) {
            return ResponseEntity.ok(importExportService.getExportJobsByEntityType(entityType, pageable));
        }
        
        return ResponseEntity.ok(importExportService.getAllExportJobs(pageable));
    }
    
    @GetMapping("/export/{id}")
    public ResponseEntity<ExportJobDTO> getExportJobById(@PathVariable UUID id) {
        return importExportService.getExportJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/export/{id}/cancel")
    public ResponseEntity<Void> cancelExportJob(@PathVariable UUID id) {
        importExportService.cancelExportJob(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/export/{id}/download")
    public ResponseEntity<byte[]> downloadExportFile(@PathVariable UUID id) throws IOException {
        ExportJobDTO job = importExportService.getExportJobById(id)
                .orElseThrow(() -> new RuntimeException("Export job not found"));
        
        byte[] fileContent = importExportService.downloadExportFile(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", job.getFileName() != null ? job.getFileName() : "export.csv");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(fileContent);
    }
    
    @PostMapping("/import/preview")
    public ResponseEntity<com.mybuz.importexport.dto.ImportPreviewDTO> previewImportFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("entityType") String entityType) throws IOException,CsvException  {
        com.mybuz.importexport.dto.ImportPreviewDTO preview = importExportService.previewImportFile(file, entityType);
        return ResponseEntity.ok(preview);
    }
}

