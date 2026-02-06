package com.mybuz.tags.service;

import com.mybuz.tags.dto.TagDTO;
import com.mybuz.tags.model.EntityTag;
import com.mybuz.tags.model.Tag;
import com.mybuz.tags.repository.EntityTagRepository;
import com.mybuz.tags.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class TagService {
    
    @Autowired
    private TagRepository tagRepository;
    
    @Autowired
    private EntityTagRepository entityTagRepository;
    
    public List<TagDTO> getAllTags() {
        return tagRepository.findByIsActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<TagDTO> getTagsByEntityType(String entityType) {
        return tagRepository.findAvailableForEntityType(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<TagDTO> getTagsForEntity(String entityType, UUID entityId) {
        return tagRepository.findByEntity(entityType, entityId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<TagDTO> getTagById(UUID id) {
        return tagRepository.findById(id)
                .map(this::toDTO);
    }
    
    public TagDTO createTag(TagDTO dto) {
        // Check if tag name already exists for this entity type
        if (tagRepository.existsByNameAndEntityType(dto.getName(), dto.getEntityType())) {
            throw new IllegalArgumentException("Tag name already exists for this entity type");
        }
        
        Tag tag = toEntity(dto);
        tag = tagRepository.save(tag);
        return toDTO(tag);
    }
    
    public Optional<TagDTO> updateTag(UUID id, TagDTO dto) {
        return tagRepository.findById(id).map(existing -> {
            // Check if name is being changed and if it conflicts
            if (!existing.getName().equals(dto.getName())) {
                if (tagRepository.existsByNameAndEntityType(dto.getName(), dto.getEntityType())) {
                    throw new IllegalArgumentException("Tag name already exists for this entity type");
                }
            }
            
            existing.setName(dto.getName());
            existing.setDescription(dto.getDescription());
            existing.setColor(dto.getColor());
            existing.setIsActive(dto.getIsActive());
            
            existing = tagRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteTag(UUID id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found"));
        
        // Delete all entity associations
        entityTagRepository.deleteAll(
                entityTagRepository.findByEntityTypeAndEntityId(null, null)
                        .stream()
                        .filter(et -> et.getTagId().equals(id))
                        .collect(Collectors.toList())
        );
        
        // Delete the tag
        tagRepository.delete(tag);
    }
    
    public void assignTagsToEntity(String entityType, UUID entityId, List<UUID> tagIds) {
        // Remove existing tags
        entityTagRepository.deleteByEntityTypeAndEntityId(entityType, entityId);
        
        // Add new tags
        for (UUID tagId : tagIds) {
            if (!entityTagRepository.existsByTagIdAndEntityTypeAndEntityId(tagId, entityType, entityId)) {
                EntityTag entityTag = new EntityTag();
                entityTag.setTagId(tagId);
                entityTag.setEntityType(entityType);
                entityTag.setEntityId(entityId);
                entityTagRepository.save(entityTag);
            }
        }
        
        // Update usage counts
        updateTagUsageCounts();
    }
    
    public void removeTagsFromEntity(String entityType, UUID entityId, List<UUID> tagIds) {
        entityTagRepository.deleteByEntityAndTagIds(entityType, entityId, tagIds);
        updateTagUsageCounts();
    }
    
    public void removeAllTagsFromEntity(String entityType, UUID entityId) {
        entityTagRepository.deleteByEntityTypeAndEntityId(entityType, entityId);
        updateTagUsageCounts();
    }
    
    private void updateTagUsageCounts() {
        List<Tag> tags = tagRepository.findAll();
        for (Tag tag : tags) {
            long count = entityTagRepository.findAll().stream()
                    .filter(et -> et.getTagId().equals(tag.getId()))
                    .count();
            tag.setUsageCount((int) count);
            tagRepository.save(tag);
        }
    }
    
    private TagDTO toDTO(Tag tag) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setDescription(tag.getDescription());
        dto.setColor(tag.getColor());
        dto.setEntityType(tag.getEntityType());
        dto.setIsActive(tag.getIsActive());
        dto.setUsageCount(tag.getUsageCount());
        dto.setCreatedBy(tag.getCreatedBy());
        dto.setCreatedAt(tag.getCreatedAt());
        dto.setUpdatedAt(tag.getUpdatedAt());
        return dto;
    }
    
    private Tag toEntity(TagDTO dto) {
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setDescription(dto.getDescription());
        tag.setColor(dto.getColor());
        tag.setEntityType(dto.getEntityType());
        tag.setIsActive(dto.getIsActive());
        tag.setCreatedBy(dto.getCreatedBy());
        return tag;
    }
}

