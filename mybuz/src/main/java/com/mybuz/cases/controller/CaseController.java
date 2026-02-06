package com.mybuz.cases.controller;

import com.mybuz.cases.dto.CaseDTO;
import com.mybuz.cases.service.CaseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cases")
// @CrossOrigin(origins = "*")
public class CaseController {

    @Autowired
    private CaseService caseService;

    @GetMapping
    public ResponseEntity<List<CaseDTO>> getAllCases(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String type) {

        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(caseService.search(search));
        }

        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(caseService.findByStatus(status));
        }

        if (priority != null && !priority.isEmpty()) {
            return ResponseEntity.ok(caseService.findByPriority(priority));
        }

        if (type != null && !type.isEmpty()) {
            return ResponseEntity.ok(caseService.findByType(type));
        }

        return ResponseEntity.ok(caseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaseDTO> getCaseById(@PathVariable UUID id) {
        return caseService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{caseNumber}")
    public ResponseEntity<CaseDTO> getCaseByNumber(@PathVariable String caseNumber) {
        return caseService.findByCaseNumber(caseNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<CaseDTO>> getCasesByAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(caseService.findByAccountId(accountId));
    }

    @GetMapping("/contact/{contactId}")
    public ResponseEntity<List<CaseDTO>> getCasesByContact(@PathVariable UUID contactId) {
        return ResponseEntity.ok(caseService.findByContactId(contactId));
    }

    @GetMapping("/assigned/{userId}")
    public ResponseEntity<List<CaseDTO>> getCasesByAssignedUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(caseService.findByAssignedUser(userId));
    }

    @PostMapping
    public ResponseEntity<CaseDTO> createCase(@Valid @RequestBody CaseDTO caseDTO) {
        CaseDTO created = caseService.create(caseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CaseDTO> updateCase(@PathVariable UUID id,
            @Valid @RequestBody CaseDTO caseDTO) {
        return caseService.update(id, caseDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCase(@PathVariable UUID id) {
        if (caseService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
