package com.mybuz.quote.controller;

import com.mybuz.quote.dto.QuoteDTO;
import com.mybuz.quote.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/quotes")
//@CrossOrigin(origins = "*")
public class QuoteController {
    
    @Autowired
    private QuoteService quoteService;
    
    @GetMapping
    public ResponseEntity<List<QuoteDTO>> getAllQuotes(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(quoteService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(quoteService.findByStatus(status));
        }
        
        return ResponseEntity.ok(quoteService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<QuoteDTO> getQuoteById(@PathVariable UUID id) {
        return quoteService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{quoteNumber}")
    public ResponseEntity<QuoteDTO> getQuoteByNumber(@PathVariable String quoteNumber) {
        return quoteService.findByQuoteNumber(quoteNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<QuoteDTO>> getQuotesByAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(quoteService.findByAccountId(accountId));
    }
    
    @GetMapping("/contact/{contactId}")
    public ResponseEntity<List<QuoteDTO>> getQuotesByContact(@PathVariable UUID contactId) {
        return ResponseEntity.ok(quoteService.findByContactId(contactId));
    }
    
    @GetMapping("/opportunity/{opportunityId}")
    public ResponseEntity<List<QuoteDTO>> getQuotesByOpportunity(@PathVariable UUID opportunityId) {
        return ResponseEntity.ok(quoteService.findByOpportunityId(opportunityId));
    }
    
    @PostMapping
    public ResponseEntity<QuoteDTO> createQuote(@Valid @RequestBody QuoteDTO quoteDTO) {
        QuoteDTO created = quoteService.create(quoteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<QuoteDTO> updateQuote(@PathVariable UUID id,
                                                  @Valid @RequestBody QuoteDTO quoteDTO) {
        return quoteService.update(id, quoteDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuote(@PathVariable UUID id) {
        if (quoteService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

