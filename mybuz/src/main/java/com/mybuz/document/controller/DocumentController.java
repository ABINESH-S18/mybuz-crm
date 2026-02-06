package com.mybuz.document.controller;

import com.mybuz.document.dto.DocumentDTO;
import com.mybuz.document.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
//@CrossOrigin(origins = "*")
public class DocumentController {
    
    @Autowired
    private DocumentService documentService;
    
    @GetMapping
    public ResponseEntity<List<DocumentDTO>> getAllDocuments(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String fileType) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(documentService.search(search));
        }
        
        if (category != null && !category.isEmpty()) {
            return ResponseEntity.ok(documentService.findByCategory(category));
        }
        
        if (fileType != null && !fileType.isEmpty()) {
            return ResponseEntity.ok(documentService.findByFileType(fileType));
        }
        
        return ResponseEntity.ok(documentService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> getDocumentById(@PathVariable UUID id) {
        return documentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/related/{module}/{relatedId}")
    public ResponseEntity<List<DocumentDTO>> getDocumentsByRelatedEntity(
            @PathVariable String module,
            @PathVariable UUID relatedId) {
        return ResponseEntity.ok(documentService.findByRelatedEntity(module, relatedId));
    }
    
    @GetMapping("/uploaded/{userId}")
    public ResponseEntity<List<DocumentDTO>> getDocumentsByUploadedBy(@PathVariable UUID userId) {
        return ResponseEntity.ok(documentService.findByUploadedBy(userId));
    }
    
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDTO> uploadDocument(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "document", required = false) DocumentDTO documentDTO) {
        try {
            DocumentDTO created = documentService.uploadDocument(file, documentDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable UUID id) {
        try {
            byte[] fileContent = documentService.downloadDocument(id);
            Optional<DocumentDTO> documentOpt = documentService.findById(id);
            
            if (documentOpt.isPresent()) {
                DocumentDTO document = documentOpt.get();
                ByteArrayResource resource = new ByteArrayResource(fileContent);
                
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                                "attachment; filename=\"" + document.getOriginalFileName() + "\"")
                        .contentType(MediaType.parseMediaType(document.getFileType() != null ? document.getFileType() : "application/octet-stream"))
                        .body(resource);
            }
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> updateDocument(@PathVariable UUID id,
                                                        @RequestBody DocumentDTO documentDTO) {
        return documentService.update(id, documentDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID id) {
        if (documentService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

