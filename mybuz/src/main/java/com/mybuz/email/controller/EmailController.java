package com.mybuz.email.controller;

import com.mybuz.email.dto.EmailDTO;
import com.mybuz.email.dto.EmailTemplateDTO;
import com.mybuz.email.dto.TemplatePreviewDTO;
import com.mybuz.email.service.EmailService;
import com.mybuz.email.service.EmailTemplateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/emails")
//@CrossOrigin(origins = "*")
public class EmailController {
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private EmailTemplateService emailTemplateService;
    
    @GetMapping
    public ResponseEntity<List<EmailDTO>> getAllEmails(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String emailType) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(emailService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(emailService.findByStatus(status));
        }
        
        if (emailType != null && !emailType.isEmpty()) {
            return ResponseEntity.ok(emailService.findByEmailType(emailType));
        }
        
        return ResponseEntity.ok(emailService.findAll());
    }
    
    @GetMapping("/unread")
    public ResponseEntity<List<EmailDTO>> getUnreadEmails() {
        return ResponseEntity.ok(emailService.findUnread());
    }
    
    @GetMapping("/starred")
    public ResponseEntity<List<EmailDTO>> getStarredEmails() {
        return ResponseEntity.ok(emailService.findStarred());
    }
    
    @GetMapping("/important")
    public ResponseEntity<List<EmailDTO>> getImportantEmails() {
        return ResponseEntity.ok(emailService.findImportant());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EmailDTO> getEmailById(@PathVariable UUID id) {
        return emailService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/related/{module}/{relatedId}")
    public ResponseEntity<List<EmailDTO>> getEmailsByRelatedEntity(
            @PathVariable String module,
            @PathVariable UUID relatedId) {
        return ResponseEntity.ok(emailService.findByRelatedEntity(module, relatedId));
    }
    
    @GetMapping("/sent/{userId}")
    public ResponseEntity<List<EmailDTO>> getEmailsBySentBy(@PathVariable UUID userId) {
        return ResponseEntity.ok(emailService.findBySentBy(userId));
    }
    
    @PostMapping
    public ResponseEntity<EmailDTO> createEmail(@Valid @RequestBody EmailDTO emailDTO) {
        EmailDTO created = emailService.create(emailDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PostMapping("/send")
    public ResponseEntity<EmailDTO> sendEmail(@Valid @RequestBody EmailDTO emailDTO) {
        EmailDTO sent = emailService.sendEmail(emailDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(sent);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<EmailDTO> updateEmail(@PathVariable UUID id,
                                                @Valid @RequestBody EmailDTO emailDTO) {
        return emailService.update(id, emailDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable UUID id) {
        if (emailService.markAsRead(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}/star")
    public ResponseEntity<Void> toggleStar(@PathVariable UUID id) {
        if (emailService.toggleStar(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmail(@PathVariable UUID id) {
        if (emailService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // Email Template Endpoints
    @GetMapping("/templates")
    public ResponseEntity<List<EmailTemplateDTO>> getAllTemplates(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String relatedModule) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(emailTemplateService.search(search));
        }
        
        if (category != null && !category.isEmpty()) {
            return ResponseEntity.ok(emailTemplateService.findByCategory(category));
        }
        
        if (relatedModule != null && !relatedModule.isEmpty()) {
            return ResponseEntity.ok(emailTemplateService.findByRelatedModule(relatedModule));
        }
        
        return ResponseEntity.ok(emailTemplateService.findAll());
    }
    
    @GetMapping("/templates/active")
    public ResponseEntity<List<EmailTemplateDTO>> getActiveTemplates() {
        return ResponseEntity.ok(emailTemplateService.findActive());
    }
    
    @GetMapping("/templates/{id}")
    public ResponseEntity<EmailTemplateDTO> getTemplateById(@PathVariable UUID id) {
        return emailTemplateService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/templates")
    public ResponseEntity<EmailTemplateDTO> createTemplate(@Valid @RequestBody EmailTemplateDTO templateDTO) {
        EmailTemplateDTO created = emailTemplateService.create(templateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/templates/{id}")
    public ResponseEntity<EmailTemplateDTO> updateTemplate(@PathVariable UUID id,
                                                          @Valid @RequestBody EmailTemplateDTO templateDTO) {
        return emailTemplateService.update(id, templateDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable UUID id) {
        try {
            if (emailTemplateService.delete(id)) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/templates/{id}/preview")
    public ResponseEntity<TemplatePreviewDTO> previewTemplate(@PathVariable UUID id,
                                                              @RequestBody Map<String, String> variableValues) {
        try {
            TemplatePreviewDTO preview = emailTemplateService.previewTemplate(id, variableValues);
            return ResponseEntity.ok(preview);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/templates/{id}/apply")
    public ResponseEntity<EmailTemplateDTO> applyTemplate(@PathVariable UUID id,
                                                         @RequestBody Map<String, String> variableValues) {
        try {
            EmailTemplateDTO result = emailTemplateService.applyTemplate(id, variableValues);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

