package com.mybuz.favorites.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.favorites.dto.FavoriteDTO;
import com.mybuz.favorites.model.Favorite;
import com.mybuz.favorites.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<FavoriteDTO> getUserFavorites(String userId) {
        return favoriteRepository.findByUserIdOrderByDisplayOrderAscCreatedAtDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<FavoriteDTO> getUserFavoritesByEntityType(String userId, String entityType) {
        return favoriteRepository.findByUserIdAndEntityTypeOrderByDisplayOrderAscCreatedAtDesc(userId, entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<FavoriteDTO> getFavorite(String userId, String entityType, String entityId) {
        return favoriteRepository.findByUserIdAndEntityTypeAndEntityId(userId, entityType, entityId)
                .map(this::toDTO);
    }
    
    public FavoriteDTO addFavorite(FavoriteDTO dto) {
        // Check if already favorited
        Optional<Favorite> existing = favoriteRepository.findByUserIdAndEntityTypeAndEntityId(
            dto.getUserId(), dto.getEntityType(), dto.getEntityId()
        );
        
        if (existing.isPresent()) {
            return toDTO(existing.get());
        }
        
        Favorite favorite = toEntity(dto);
        favorite = favoriteRepository.save(favorite);
        return toDTO(favorite);
    }
    
    public Optional<FavoriteDTO> updateFavorite(UUID id, FavoriteDTO dto) {
        return favoriteRepository.findById(id).map(existing -> {
            existing.setEntityName(dto.getEntityName());
            existing.setNotes(dto.getNotes());
            try {
                existing.setTags(dto.getTags() != null 
                    ? String.join(",", dto.getTags()) 
                    : null);
            } catch (Exception e) {
                // Ignore
            }
            existing.setDisplayOrder(dto.getDisplayOrder());
            
            existing = favoriteRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void removeFavorite(String userId, String entityType, String entityId) {
        favoriteRepository.deleteByUserIdAndEntityTypeAndEntityId(userId, entityType, entityId);
    }
    
    public void removeFavoriteById(UUID id) {
        favoriteRepository.deleteById(id);
    }
    
    public boolean isFavorite(String userId, String entityType, String entityId) {
        return favoriteRepository.findByUserIdAndEntityTypeAndEntityId(userId, entityType, entityId)
                .isPresent();
    }
    
    public Long getFavoriteCount(String userId) {
        return favoriteRepository.countByUserId(userId);
    }
    
    public Long getFavoriteCountByEntityType(String userId, String entityType) {
        return favoriteRepository.countByUserIdAndEntityType(userId, entityType);
    }
    
    private FavoriteDTO toDTO(Favorite favorite) {
        FavoriteDTO dto = new FavoriteDTO();
        dto.setId(favorite.getId());
        dto.setUserId(favorite.getUserId());
        dto.setEntityType(favorite.getEntityType());
        dto.setEntityId(favorite.getEntityId());
        dto.setEntityName(favorite.getEntityName());
        dto.setNotes(favorite.getNotes());
        try {
            if (favorite.getTags() != null && !favorite.getTags().isEmpty()) {
                dto.setTags(List.of(favorite.getTags().split(",")));
            }
        } catch (Exception e) {
            dto.setTags(List.of());
        }
        dto.setDisplayOrder(favorite.getDisplayOrder());
        dto.setCreatedAt(favorite.getCreatedAt());
        dto.setUpdatedAt(favorite.getUpdatedAt());
        return dto;
    }
    
    private Favorite toEntity(FavoriteDTO dto) {
        Favorite favorite = new Favorite();
        favorite.setUserId(dto.getUserId());
        favorite.setEntityType(dto.getEntityType());
        favorite.setEntityId(dto.getEntityId());
        favorite.setEntityName(dto.getEntityName());
        favorite.setNotes(dto.getNotes());
        try {
            favorite.setTags(dto.getTags() != null 
                ? String.join(",", dto.getTags()) 
                : null);
        } catch (Exception e) {
            favorite.setTags(null);
        }
        favorite.setDisplayOrder(dto.getDisplayOrder());
        return favorite;
    }
}

