package com.mybuz.knowledgebase.service;

import com.mybuz.knowledgebase.dto.CategoryDTO;
import com.mybuz.knowledgebase.model.Category;
import com.mybuz.knowledgebase.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("knowledgebaseCategoryService")
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> getActiveCategories() {
        return categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> getRootCategories() {
        return categoryRepository.findByParentIdIsNullOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> getCategoriesByParent(UUID parentId) {
        return categoryRepository.findByParentIdOrderByDisplayOrderAsc(parentId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public CategoryDTO getCategoryById(UUID id) {
        return categoryRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public CategoryDTO getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public CategoryDTO createCategory(CategoryDTO dto) {
        Category category = toEntity(dto);
        category = categoryRepository.save(category);
        return toDTO(category);
    }
    
    public CategoryDTO updateCategory(UUID id, CategoryDTO dto) {
        return categoryRepository.findById(id).map(existing -> {
            existing.setName(dto.getName());
            existing.setSlug(dto.getSlug());
            existing.setDescription(dto.getDescription());
            existing.setParentId(dto.getParentId());
            existing.setDisplayOrder(dto.getDisplayOrder());
            existing.setIcon(dto.getIcon());
            existing.setIsActive(dto.getIsActive());
            
            existing = categoryRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteCategory(UUID id) {
        categoryRepository.deleteById(id);
    }
    
    private CategoryDTO toDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setSlug(category.getSlug());
        dto.setDescription(category.getDescription());
        dto.setParentId(category.getParentId());
        dto.setDisplayOrder(category.getDisplayOrder());
        dto.setIcon(category.getIcon());
        dto.setIsActive(category.getIsActive());
        dto.setArticleCount(category.getArticleCount());
        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getUpdatedAt());
        
        // Load parent name
        if (category.getParentId() != null) {
            categoryRepository.findById(category.getParentId())
                    .ifPresent(parent -> dto.setParentName(parent.getName()));
        }
        
        return dto;
    }
    
    private Category toEntity(CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setSlug(dto.getSlug());
        category.setDescription(dto.getDescription());
        category.setParentId(dto.getParentId());
        category.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        category.setIcon(dto.getIcon());
        category.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        return category;
    }
}

