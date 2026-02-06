package com.mybuz.pricebook.controller;

import com.mybuz.pricebook.dto.PriceBookDTO;
import com.mybuz.pricebook.dto.PriceBookEntryDTO;
import com.mybuz.pricebook.dto.ProductPriceRequest;
import com.mybuz.pricebook.service.PriceBookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/price-books")
//@CrossOrigin(origins = "*")
public class PriceBookController {
    
    @Autowired
    private PriceBookService priceBookService;
    
    @GetMapping
    public ResponseEntity<List<PriceBookDTO>> getAllPriceBooks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) Boolean activeOnly) {
        
        if (activeOnly != null && activeOnly) {
            return ResponseEntity.ok(priceBookService.findActivePriceBooks());
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(priceBookService.findByStatus(status));
        }
        
        if (accountId != null) {
            return ResponseEntity.ok(priceBookService.findByAccount(accountId));
        }
        
        return ResponseEntity.ok(priceBookService.findAll());
    }
    
    @GetMapping("/default")
    public ResponseEntity<PriceBookDTO> getDefaultPriceBook() {
        return priceBookService.findDefault()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PriceBookDTO> getPriceBookById(@PathVariable UUID id) {
        return priceBookService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<PriceBookDTO> createPriceBook(@Valid @RequestBody PriceBookDTO priceBookDTO) {
        PriceBookDTO created = priceBookService.create(priceBookDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PriceBookDTO> updatePriceBook(@PathVariable UUID id, 
                                                       @Valid @RequestBody PriceBookDTO priceBookDTO) {
        return priceBookService.update(id, priceBookDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePriceBook(@PathVariable UUID id) {
        if (priceBookService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/{id}/entries")
    public ResponseEntity<List<PriceBookEntryDTO>> getPriceBookEntries(@PathVariable UUID id) {
        return ResponseEntity.ok(priceBookService.getPriceBookEntries(id));
    }
    
    @PostMapping("/{id}/entries")
    public ResponseEntity<PriceBookEntryDTO> addEntry(@PathVariable UUID id, 
                                                      @Valid @RequestBody PriceBookEntryDTO entryDTO) {
        PriceBookEntryDTO created = priceBookService.addEntry(id, entryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/entries/{entryId}")
    public ResponseEntity<PriceBookEntryDTO> updateEntry(@PathVariable UUID entryId, 
                                                         @Valid @RequestBody PriceBookEntryDTO entryDTO) {
        return priceBookService.updateEntry(entryId, entryDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/entries/{entryId}")
    public ResponseEntity<Void> deleteEntry(@PathVariable UUID entryId) {
        if (priceBookService.deleteEntry(entryId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/product-price")
    public ResponseEntity<PriceBookEntryDTO> getProductPrice(@Valid @RequestBody ProductPriceRequest request) {
        return priceBookService.getProductPrice(request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

