package com.mybuz.contact.controller;

import com.mybuz.contact.dto.ContactDTO;
import com.mybuz.contact.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contacts")
//@CrossOrigin(origins = "*")
public class ContactController {
    
    @Autowired
    private ContactService contactService;
    
    @GetMapping
    public ResponseEntity<List<ContactDTO>> getAllContacts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String leadSource) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(contactService.search(search));
        }
        
        if (leadSource != null && !leadSource.isEmpty()) {
            return ResponseEntity.ok(contactService.findByLeadSource(leadSource));
        }
        
        return ResponseEntity.ok(contactService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ContactDTO> getContactById(@PathVariable UUID id) {
        return contactService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<ContactDTO>> getContactsByAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(contactService.findByAccountId(accountId));
    }
    
    @PostMapping
    public ResponseEntity<ContactDTO> createContact(@Valid @RequestBody ContactDTO contactDTO) {
        ContactDTO created = contactService.create(contactDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ContactDTO> updateContact(@PathVariable UUID id, 
                                                   @Valid @RequestBody ContactDTO contactDTO) {
        return contactService.update(id, contactDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(@PathVariable UUID id) {
        if (contactService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

