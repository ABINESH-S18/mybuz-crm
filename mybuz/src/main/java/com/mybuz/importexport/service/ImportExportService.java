package com.mybuz.importexport.service;

import com.mybuz.importexport.dto.*;
import com.mybuz.importexport.model.ExportJob;
import com.mybuz.importexport.model.ImportJob;
import com.mybuz.importexport.repository.ExportJobRepository;
import com.mybuz.importexport.repository.ImportJobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.opencsv.exceptions.CsvException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ImportExportService {
    
    @Autowired
    private ImportJobRepository importJobRepository;
    
    @Autowired
    private ExportJobRepository exportJobRepository;
    
    @Value("${file.upload.dir:./uploads/imports}")
    private String uploadDir;
    
    @Value("${file.export.dir:./exports}")
    private String exportDir;
    
    @Autowired
    private FileProcessorService fileProcessorService;
    
    // Import Job Management
    public ImportJobDTO createImportJob(String entityType, MultipartFile file, String mappingConfig, String validationRules) throws IOException {
        ImportJob importJob = new ImportJob();
        importJob.setEntityType(entityType);
        importJob.setFileName(file.getOriginalFilename());
        importJob.setFileType(getFileType(file.getOriginalFilename()));
        importJob.setFileSize(file.getSize());
        importJob.setStatus("PENDING");
        importJob.setMappingConfig(mappingConfig);
        importJob.setValidationRules(validationRules);
        
        // Save file
        String filePath = saveUploadedFile(file, entityType);
        importJob.setFilePath(filePath);
        
        importJob = importJobRepository.save(importJob);
        
        // TODO: Start async processing
        // processImportJob(importJob.getId());
        
        return convertImportJobToDTO(importJob);
    }
    
    public Page<ImportJobDTO> getAllImportJobs(Pageable pageable) {
        return importJobRepository.findAll(pageable)
                .map(this::convertImportJobToDTO);
    }
    
    public Page<ImportJobDTO> getImportJobsByEntityType(String entityType, Pageable pageable) {
        return importJobRepository.findByEntityType(entityType, pageable)
                .map(this::convertImportJobToDTO);
    }
    
    public Optional<ImportJobDTO> getImportJobById(UUID id) {
        return importJobRepository.findById(id)
                .map(this::convertImportJobToDTO);
    }
    
    public void cancelImportJob(UUID id) {
        importJobRepository.findById(id).ifPresent(job -> {
            if (job.getStatus().equals("PENDING") || job.getStatus().equals("PROCESSING")) {
                job.setStatus("CANCELLED");
                importJobRepository.save(job);
            }
        });
    }
    
    // Export Job Management
    public ExportJobDTO createExportJob(String entityType, String fileType, String filterCriteria, String fieldSelection) {
        ExportJob exportJob = new ExportJob();
        exportJob.setEntityType(entityType);
        exportJob.setFileType(fileType);
        exportJob.setStatus("PENDING");
        exportJob.setFilterCriteria(filterCriteria);
        exportJob.setFieldSelection(fieldSelection);
        
        // Set expiration (7 days from now)
        exportJob.setExpiresAt(LocalDateTime.now().plusDays(7));
        
        exportJob = exportJobRepository.save(exportJob);
        
        // TODO: Start async processing
        // processExportJob(exportJob.getId());
        
        return convertExportJobToDTO(exportJob);
    }
    
    public Page<ExportJobDTO> getAllExportJobs(Pageable pageable) {
        return exportJobRepository.findAll(pageable)
                .map(this::convertExportJobToDTO);
    }
    
    public Page<ExportJobDTO> getExportJobsByEntityType(String entityType, Pageable pageable) {
        return exportJobRepository.findByEntityType(entityType, pageable)
                .map(this::convertExportJobToDTO);
    }
    
    public Optional<ExportJobDTO> getExportJobById(UUID id) {
        return exportJobRepository.findById(id)
                .map(this::convertExportJobToDTO);
    }
    
    public void cancelExportJob(UUID id) {
        exportJobRepository.findById(id).ifPresent(job -> {
            if (job.getStatus().equals("PENDING") || job.getStatus().equals("PROCESSING")) {
                job.setStatus("CANCELLED");
                exportJobRepository.save(job);
            }
        });
    }
    
    public byte[] downloadExportFile(UUID id) throws IOException {
        ExportJob job = exportJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Export job not found"));
        
        if (!job.getStatus().equals("COMPLETED") || job.getFilePath() == null) {
            throw new RuntimeException("Export file not available");
        }
        
        Path filePath = Paths.get(job.getFilePath());
        return Files.readAllBytes(filePath);
    }
    
    public byte[] downloadErrorFile(UUID id) throws IOException {
        ImportJob job = importJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Import job not found"));
        
        if (job.getErrorFilePath() == null) {
            throw new RuntimeException("Error file not available");
        }
        
        Path filePath = Paths.get(job.getErrorFilePath());
        return Files.readAllBytes(filePath);
    }
    
    public ImportPreviewDTO previewImportFile(
            MultipartFile file,
            String entityType
    ) throws IOException, CsvException {

        ImportPreviewDTO preview = new ImportPreviewDTO();
        Path tempFile = saveTempFile(file);

        try {
            List<String> headers;
            List<Map<String, String>> sampleData;

            String fileType = getFileType(file.getOriginalFilename());
            if ("CSV".equals(fileType)) {
                headers = fileProcessorService.readCsvHeaders(tempFile);
                sampleData = fileProcessorService.readCsvData(tempFile, true);
            } else if ("XLSX".equals(fileType) || "XLS".equals(fileType)) {
                headers = fileProcessorService.readExcelHeaders(tempFile);
                sampleData = fileProcessorService.readExcelData(tempFile, true);
            } else {
                throw new IllegalArgumentException("Unsupported file type");
            }

            preview.setHeaders(headers);
            preview.setTotalRows(sampleData.size());
            preview.setSampleRows(
                sampleData.stream()
                    .limit(10)
                    .map(row -> new HashMap<>(row))
                    .toList()
            );

        } finally {
            Files.deleteIfExists(tempFile);
        }

        return preview;
    }
    
    private Path saveTempFile(MultipartFile file) throws IOException {
        Path tempDir = Paths.get(uploadDir, "temp");
        Files.createDirectories(tempDir);
        
        String filename = UUID.randomUUID().toString() + 
                (file.getOriginalFilename() != null && file.getOriginalFilename().contains(".") 
                    ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."))
                    : "");
        
        Path tempFile = tempDir.resolve(filename);
        Files.write(tempFile, file.getBytes());
        return tempFile;
    }
    
    private String saveUploadedFile(MultipartFile file, String entityType) throws IOException {
        // Create directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir, entityType);
        Files.createDirectories(uploadPath);
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : "";
        String filename = UUID.randomUUID().toString() + extension;
        
        Path filePath = uploadPath.resolve(filename);
        Files.write(filePath, file.getBytes());
        
        return filePath.toString();
    }
    
    private String getFileType(String filename) {
        if (filename == null) return "UNKNOWN";
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "csv" -> "CSV";
            case "xlsx" -> "XLSX";
            case "xls" -> "XLS";
            default -> "UNKNOWN";
        };
    }
    
    private ImportJobDTO convertImportJobToDTO(ImportJob job) {
        ImportJobDTO dto = new ImportJobDTO();
        dto.setId(job.getId().toString());
        dto.setEntityType(job.getEntityType());
        dto.setFileName(job.getFileName());
        dto.setFilePath(job.getFilePath());
        dto.setFileSize(job.getFileSize());
        dto.setFileType(job.getFileType());
        dto.setStatus(job.getStatus());
        dto.setTotalRecords(job.getTotalRecords());
        dto.setProcessedRecords(job.getProcessedRecords());
        dto.setSuccessfulRecords(job.getSuccessfulRecords());
        dto.setFailedRecords(job.getFailedRecords());
        dto.setErrorFilePath(job.getErrorFilePath());
        dto.setMappingConfig(job.getMappingConfig());
        dto.setValidationRules(job.getValidationRules());
        dto.setErrorMessage(job.getErrorMessage());
        dto.setStartedAt(job.getStartedAt());
        dto.setCompletedAt(job.getCompletedAt());
        dto.setCreatedAt(job.getCreatedAt());
        dto.setUpdatedAt(job.getUpdatedAt());
        return dto;
    }
    
    private ExportJobDTO convertExportJobToDTO(ExportJob job) {
        ExportJobDTO dto = new ExportJobDTO();
        dto.setId(job.getId().toString());
        dto.setEntityType(job.getEntityType());
        dto.setFileName(job.getFileName());
        dto.setFilePath(job.getFilePath());
        dto.setFileSize(job.getFileSize());
        dto.setFileType(job.getFileType());
        dto.setStatus(job.getStatus());
        dto.setTotalRecords(job.getTotalRecords());
        dto.setExportedRecords(job.getExportedRecords());
        dto.setFilterCriteria(job.getFilterCriteria());
        dto.setFieldSelection(job.getFieldSelection());
        dto.setErrorMessage(job.getErrorMessage());
        dto.setStartedAt(job.getStartedAt());
        dto.setCompletedAt(job.getCompletedAt());
        dto.setExpiresAt(job.getExpiresAt());
        dto.setCreatedAt(job.getCreatedAt());
        dto.setUpdatedAt(job.getUpdatedAt());
        return dto;
    }
}

