package com.mybuz.favorites.controller;

import com.mybuz.favorites.dto.FavoriteDTO;
import com.mybuz.favorites.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/favorites")
//@CrossOrigin(origins = "*")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FavoriteDTO>> getUserFavorites(@PathVariable String userId) {
        return ResponseEntity.ok(favoriteService.getUserFavorites(userId));
    }
    
    @GetMapping("/user/{userId}/entity/{entityType}")
    public ResponseEntity<List<FavoriteDTO>> getUserFavoritesByEntityType(
            @PathVariable String userId,
            @PathVariable String entityType) {
        return ResponseEntity.ok(favoriteService.getUserFavoritesByEntityType(userId, entityType));
    }
    
    @GetMapping("/user/{userId}/entity/{entityType}/{entityId}")
    public ResponseEntity<FavoriteDTO> getFavorite(
            @PathVariable String userId,
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return favoriteService.getFavorite(userId, entityType, entityId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/{userId}/entity/{entityType}/{entityId}/check")
    public ResponseEntity<Boolean> isFavorite(
            @PathVariable String userId,
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return ResponseEntity.ok(favoriteService.isFavorite(userId, entityType, entityId));
    }
    
    @PostMapping
    public ResponseEntity<FavoriteDTO> addFavorite(@Valid @RequestBody FavoriteDTO dto) {
        FavoriteDTO created = favoriteService.addFavorite(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<FavoriteDTO> updateFavorite(
            @PathVariable UUID id,
            @Valid @RequestBody FavoriteDTO dto) {
        return favoriteService.updateFavorite(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/user/{userId}/entity/{entityType}/{entityId}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable String userId,
            @PathVariable String entityType,
            @PathVariable String entityId) {
        favoriteService.removeFavorite(userId, entityType, entityId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFavoriteById(@PathVariable UUID id) {
        favoriteService.removeFavoriteById(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> getFavoriteCount(@PathVariable String userId) {
        return ResponseEntity.ok(favoriteService.getFavoriteCount(userId));
    }
    
    @GetMapping("/user/{userId}/entity/{entityType}/count")
    public ResponseEntity<Long> getFavoriteCountByEntityType(
            @PathVariable String userId,
            @PathVariable String entityType) {
        return ResponseEntity.ok(favoriteService.getFavoriteCountByEntityType(userId, entityType));
    }
}

