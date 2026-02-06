package com.mybuz.pdf.controller;

import com.mybuz.pdf.dto.PdfGenerationRequest;
import com.mybuz.pdf.dto.PdfTemplateDTO;
import com.mybuz.pdf.service.PdfTemplateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pdf-templates")
//@CrossOrigin(origins = "*")
public class PdfTemplateController {
    
    @Autowired
    private PdfTemplateService pdfTemplateService;
    
    @GetMapping
    public ResponseEntity<List<PdfTemplateDTO>> getAllTemplates(
            @RequestParam(required = false) String moduleName) {
        if (moduleName != null && !moduleName.isEmpty()) {
            return ResponseEntity.ok(pdfTemplateService.getTemplatesByModule(moduleName));
        }
        return ResponseEntity.ok(pdfTemplateService.getAllTemplates());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PdfTemplateDTO> getTemplateById(@PathVariable UUID id) {
        return pdfTemplateService.getTemplateById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/module/{moduleName}/default")
    public ResponseEntity<PdfTemplateDTO> getDefaultTemplate(@PathVariable String moduleName) {
        return pdfTemplateService.getDefaultTemplate(moduleName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<PdfTemplateDTO> createTemplate(@Valid @RequestBody PdfTemplateDTO templateDTO) {
        PdfTemplateDTO created = pdfTemplateService.createTemplate(templateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PdfTemplateDTO> updateTemplate(@PathVariable UUID id,
                                                         @Valid @RequestBody PdfTemplateDTO templateDTO) {
        return pdfTemplateService.updateTemplate(id, templateDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable UUID id) {
        try {
            if (pdfTemplateService.deleteTemplate(id)) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/generate")
    public ResponseEntity<byte[]> generatePdf(@Valid @RequestBody PdfGenerationRequest request) {
        try {
            byte[] pdfBytes = pdfTemplateService.generatePdf(request);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "document.pdf");
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

