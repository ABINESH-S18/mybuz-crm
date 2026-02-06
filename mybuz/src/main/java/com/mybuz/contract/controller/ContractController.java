package com.mybuz.contract.controller;

import com.mybuz.contract.dto.ContractDTO;
import com.mybuz.contract.dto.ContractRenewalRequest;
import com.mybuz.contract.service.ContractService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contracts")
//@CrossOrigin(origins = "*")
public class ContractController {
    
    @Autowired
    private ContractService contractService;
    
    @GetMapping
    public ResponseEntity<List<ContractDTO>> getAllContracts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(contractService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(contractService.findByStatus(status));
        }
        
        return ResponseEntity.ok(contractService.findAll());
    }
    
    @GetMapping("/expiring")
    public ResponseEntity<List<ContractDTO>> getExpiringContracts(
            @RequestParam(defaultValue = "30") Integer days) {
        return ResponseEntity.ok(contractService.findExpiringContracts(days));
    }
    
    @GetMapping("/renewal-due")
    public ResponseEntity<List<ContractDTO>> getContractsDueForRenewal() {
        return ResponseEntity.ok(contractService.findContractsDueForRenewal());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ContractDTO> getContractById(@PathVariable UUID id) {
        return contractService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{contractNumber}")
    public ResponseEntity<ContractDTO> getContractByNumber(@PathVariable String contractNumber) {
        return contractService.findByContractNumber(contractNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<ContractDTO>> getContractsByAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(contractService.findByAccountId(accountId));
    }
    
    @GetMapping("/{id}/versions")
    public ResponseEntity<List<ContractDTO>> getContractVersions(@PathVariable UUID id) {
        return ResponseEntity.ok(contractService.getContractVersions(id));
    }
    
    @PostMapping
    public ResponseEntity<ContractDTO> createContract(@Valid @RequestBody ContractDTO contractDTO) {
        ContractDTO created = contractService.create(contractDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ContractDTO> updateContract(@PathVariable UUID id,
                                                     @Valid @RequestBody ContractDTO contractDTO) {
        return contractService.update(id, contractDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{id}/renew")
    public ResponseEntity<ContractDTO> renewContract(@PathVariable UUID id,
                                                   @Valid @RequestBody ContractRenewalRequest renewalRequest) {
        try {
            ContractDTO renewed = contractService.renewContract(id, renewalRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(renewed);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/{id}/new-version")
    public ResponseEntity<ContractDTO> createNewVersion(@PathVariable UUID id,
                                                        @Valid @RequestBody ContractDTO contractDTO) {
        try {
            ContractDTO newVersion = contractService.createNewVersion(id, contractDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(newVersion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContract(@PathVariable UUID id) {
        if (contractService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

