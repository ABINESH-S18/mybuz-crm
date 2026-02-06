package com.mybuz.account.controller;

import com.mybuz.account.dto.AccountDTO;
import com.mybuz.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
//@CrossOrigin(origins = "*")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String accountType) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(accountService.search(search));
        }
        
        if (accountType != null && !accountType.isEmpty()) {
            return ResponseEntity.ok(accountService.findByAccountType(accountType));
        }
        
        return ResponseEntity.ok(accountService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccountById(@PathVariable UUID id) {
        return accountService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<AccountDTO>> getAccountsByParent(@PathVariable UUID parentId) {
        return ResponseEntity.ok(accountService.findByParentId(parentId));
    }
    
    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(@Valid @RequestBody AccountDTO accountDTO) {
        AccountDTO created = accountService.create(accountDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<AccountDTO> updateAccount(@PathVariable UUID id, 
                                                    @Valid @RequestBody AccountDTO accountDTO) {
        return accountService.update(id, accountDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable UUID id) {
        if (accountService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

