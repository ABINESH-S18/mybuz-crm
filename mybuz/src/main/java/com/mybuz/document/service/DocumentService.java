package com.mybuz.document.service;

import com.mybuz.document.dto.DocumentDTO;
import com.mybuz.document.model.Document;
import com.mybuz.document.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class DocumentService {
    
    @Autowired
    private DocumentRepository documentRepository;
    
    @Value("${document.upload.dir:./uploads}")
    private String uploadDir;
    
    public List<DocumentDTO> findAll() {
        return documentRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<DocumentDTO> findById(UUID id) {
        return documentRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<DocumentDTO> findByRelatedEntity(String module, UUID relatedId) {
        return documentRepository.findByRelatedEntity(module, relatedId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<DocumentDTO> findByUploadedBy(UUID userId) {
        return documentRepository.findByUploadedBy(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<DocumentDTO> search(String searchTerm) {
        return documentRepository.searchDocuments(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<DocumentDTO> findByCategory(String category) {
        return documentRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<DocumentDTO> findByFileType(String fileType) {
        return documentRepository.findByFileType(fileType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public DocumentDTO uploadDocument(MultipartFile file, DocumentDTO documentDTO) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Generate unique file name
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName != null && originalFileName.contains(".") 
            ? originalFileName.substring(originalFileName.lastIndexOf(".")) 
            : "";
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadPath.resolve(uniqueFileName);
        
        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Create document entity
        Document document = new Document();
        document.setFileName(uniqueFileName);
        document.setOriginalFileName(originalFileName);
        document.setFileType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setFilePath(filePath.toString());
        
        if (documentDTO != null) {
            if (documentDTO.getTitle() != null) document.setTitle(documentDTO.getTitle());
            if (documentDTO.getDescription() != null) document.setDescription(documentDTO.getDescription());
            if (documentDTO.getCategory() != null) document.setCategory(documentDTO.getCategory());
            if (documentDTO.getRelatedModule() != null) document.setRelatedModule(documentDTO.getRelatedModule());
            if (documentDTO.getRelatedId() != null) document.setRelatedId(UUID.fromString(documentDTO.getRelatedId()));
            if (documentDTO.getUploadedBy() != null) document.setUploadedBy(UUID.fromString(documentDTO.getUploadedBy()));
        }
        
        document = documentRepository.save(document);
        return convertToDTO(document);
    }
    
    public Optional<DocumentDTO> update(UUID id, DocumentDTO documentDTO) {
        return documentRepository.findByIdAndDeletedAtIsNull(id).map(document -> {
            if (documentDTO.getTitle() != null) document.setTitle(documentDTO.getTitle());
            if (documentDTO.getDescription() != null) document.setDescription(documentDTO.getDescription());
            if (documentDTO.getCategory() != null) document.setCategory(documentDTO.getCategory());
            document = documentRepository.save(document);
            return convertToDTO(document);
        });
    }
    
    public boolean delete(UUID id) {
        return documentRepository.findByIdAndDeletedAtIsNull(id).map(document -> {
            // Delete physical file
            try {
                Path filePath = Paths.get(document.getFilePath());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // Log error but continue with soft delete
            }
            
            // Soft delete
            document.setDeletedAt(LocalDateTime.now());
            documentRepository.save(document);
            return true;
        }).orElse(false);
    }
    
    public byte[] downloadDocument(UUID id) throws IOException {
        Optional<Document> documentOpt = documentRepository.findByIdAndDeletedAtIsNull(id);
        if (documentOpt.isPresent()) {
            Document document = documentOpt.get();
            Path filePath = Paths.get(document.getFilePath());
            if (Files.exists(filePath)) {
                return Files.readAllBytes(filePath);
            }
        }
        throw new IOException("Document file not found");
    }
    
    private DocumentDTO convertToDTO(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.setId(document.getId().toString());
        dto.setFileName(document.getFileName());
        dto.setOriginalFileName(document.getOriginalFileName());
        dto.setFileType(document.getFileType());
        dto.setFileSize(document.getFileSize());
        dto.setFilePath(document.getFilePath());
        dto.setTitle(document.getTitle());
        dto.setDescription(document.getDescription());
        dto.setCategory(document.getCategory());
        dto.setRelatedModule(document.getRelatedModule());
        dto.setRelatedId(document.getRelatedId() != null ? document.getRelatedId().toString() : null);
        dto.setVersion(document.getVersion());
        dto.setIsLatestVersion(document.getIsLatestVersion());
        dto.setParentDocumentId(document.getParentDocumentId() != null ? document.getParentDocumentId().toString() : null);
        dto.setUploadedBy(document.getUploadedBy() != null ? document.getUploadedBy().toString() : null);
        dto.setCreatedAt(document.getCreatedAt());
        dto.setUpdatedAt(document.getUpdatedAt());
        return dto;
    }
}

