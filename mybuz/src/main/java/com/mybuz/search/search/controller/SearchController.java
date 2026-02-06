package com.mybuz.search.search.controller;

import com.mybuz.search.search.dto.SearchResponseDTO;
import com.mybuz.search.search.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
//@CrossOrigin(origins = "*")
public class SearchController {
    
    @Autowired
    private SearchService searchService;
    
    @GetMapping
    public ResponseEntity<SearchResponseDTO> search(
            @RequestParam("q") String query,
            @RequestParam(required = false) List<String> entityType,
            @RequestParam(required = false, defaultValue = "50") Integer limit) {
        SearchResponseDTO response = searchService.search(query, entityType, limit);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/quick")
    public ResponseEntity<SearchResponseDTO> quickSearch(
            @RequestParam("q") String query,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        SearchResponseDTO response = searchService.search(query, null, limit);
        return ResponseEntity.ok(response);
    }
}

