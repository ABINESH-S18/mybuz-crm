package com.mybuz.tags.controller;

import com.mybuz.tags.dto.TagDTO;
import com.mybuz.tags.service.TagService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tags")
@CrossOrigin(origins = "*")
public class TagController {
    
    @Autowired
    private TagService tagService;
    
    @GetMapping
    public ResponseEntity<List<TagDTO>> getAllTags() {
        return ResponseEntity.ok(tagService.getAllTags());
    }
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<TagDTO>> getTagsByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(tagService.getTagsByEntityType(entityType));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<List<TagDTO>> getTagsForEntity(@PathVariable String entityType,
                                                          @PathVariable UUID entityId) {
        return ResponseEntity.ok(tagService.getTagsForEntity(entityType, entityId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TagDTO> getTagById(@PathVariable UUID id) {
        return tagService.getTagById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<TagDTO> createTag(@Valid @RequestBody TagDTO dto) {
        try {
            TagDTO created = tagService.createTag(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TagDTO> updateTag(@PathVariable UUID id,
                                            @Valid @RequestBody TagDTO dto) {
        try {
            return tagService.updateTag(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable UUID id) {
        try {
            tagService.deleteTag(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<Void> assignTags(@PathVariable String entityType,
                                          @PathVariable UUID entityId,
                                          @RequestBody List<UUID> tagIds) {
        tagService.assignTagsToEntity(entityType, entityId, tagIds);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<Void> removeTags(@PathVariable String entityType,
                                          @PathVariable UUID entityId,
                                          @RequestBody(required = false) List<UUID> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            tagService.removeAllTagsFromEntity(entityType, entityId);
        } else {
            tagService.removeTagsFromEntity(entityType, entityId, tagIds);
        }
        return ResponseEntity.noContent().build();
    }
}

