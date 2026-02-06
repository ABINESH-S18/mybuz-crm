package com.mybuz.tags.service;

import com.mybuz.tags.dto.CategoryDTO;
import com.mybuz.tags.model.Category;
import com.mybuz.tags.model.EntityCategory;
import com.mybuz.tags.repository.CategoryRepository;
import com.mybuz.tags.repository.EntityCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("tagsCategoryService")
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private EntityCategoryRepository entityCategoryRepository;
    
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> getCategoriesByEntityType(String entityType) {
        return categoryRepository.findAvailableForEntityType(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> getCategoryTree(String entityType) {
        List<Category> rootCategories = categoryRepository
                .findByParentIdIsNullAndIsActiveTrueOrderByDisplayOrderAsc();
        
        return rootCategories.stream()
                .map(cat -> buildCategoryTree(cat, entityType))
                .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> getCategoriesForEntity(String entityType, UUID entityId) {
        return categoryRepository.findByEntity(entityType, entityId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CategoryDTO> getCategoryById(UUID id) {
        return categoryRepository.findById(id)
                .map(this::toDTO);
    }
    
    public CategoryDTO createCategory(CategoryDTO dto) {
        // Check if category name already exists for this entity type
        if (categoryRepository.existsByNameAndEntityType(dto.getName(), dto.getEntityType())) {
            throw new IllegalArgumentException("Category name already exists for this entity type");
        }
        
        Category category = toEntity(dto);
        category = categoryRepository.save(category);
        return toDTO(category);
    }
    
    public Optional<CategoryDTO> updateCategory(UUID id, CategoryDTO dto) {
        return categoryRepository.findById(id).map(existing -> {
            // Prevent circular references
            if (dto.getParentId() != null && dto.getParentId().equals(id)) {
                throw new IllegalArgumentException("Category cannot be its own parent");
            }
            
            // Check if name is being changed and if it conflicts
            if (!existing.getName().equals(dto.getName())) {
                if (categoryRepository.existsByNameAndEntityType(dto.getName(), dto.getEntityType())) {
                    throw new IllegalArgumentException("Category name already exists for this entity type");
                }
            }
            
            existing.setName(dto.getName());
            existing.setDescription(dto.getDescription());
            existing.setParentId(dto.getParentId());
            existing.setDisplayOrder(dto.getDisplayOrder());
            existing.setIsActive(dto.getIsActive());
            
            existing = categoryRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        
        // Check if category has children
        List<Category> children = categoryRepository.findByParentIdAndIsActiveTrueOrderByDisplayOrderAsc(id);
        if (!children.isEmpty()) {
            throw new IllegalArgumentException("Cannot delete category with child categories");
        }
        
        // Delete all entity associations
        entityCategoryRepository.deleteAll(
                entityCategoryRepository.findByEntityTypeAndEntityId(null, null)
                        .stream()
                        .filter(ec -> ec.getCategoryId().equals(id))
                        .collect(Collectors.toList())
        );
        
        // Delete the category
        categoryRepository.delete(category);
        updateCategoryUsageCounts();
    }
    
    public void assignCategoryToEntity(String entityType, UUID entityId, UUID categoryId) {
        // Remove existing category (entities typically have one category)
        entityCategoryRepository.deleteByEntityTypeAndEntityId(entityType, entityId);
        
        // Add new category
        if (!entityCategoryRepository.existsByCategoryIdAndEntityTypeAndEntityId(categoryId, entityType, entityId)) {
            EntityCategory entityCategory = new EntityCategory();
            entityCategory.setCategoryId(categoryId);
            entityCategory.setEntityType(entityType);
            entityCategory.setEntityId(entityId);
            entityCategoryRepository.save(entityCategory);
        }
        
        updateCategoryUsageCounts();
    }
    
    public void removeCategoryFromEntity(String entityType, UUID entityId) {
        entityCategoryRepository.deleteByEntityTypeAndEntityId(entityType, entityId);
        updateCategoryUsageCounts();
    }
    
    private CategoryDTO buildCategoryTree(Category category, String entityType) {
        CategoryDTO dto = toDTO(category);
        
        List<Category> children = categoryRepository.findByParentIdAndIsActiveTrueOrderByDisplayOrderAsc(category.getId());
        if (!children.isEmpty()) {
            dto.setChildren(children.stream()
                    .map(child -> buildCategoryTree(child, entityType))
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private void updateCategoryUsageCounts() {
        List<Category> categories = categoryRepository.findAll();
        for (Category category : categories) {
            long count = entityCategoryRepository.findAll().stream()
                    .filter(ec -> ec.getCategoryId().equals(category.getId()))
                    .count();
            category.setUsageCount((int) count);
            categoryRepository.save(category);
        }
    }
    
    private CategoryDTO toDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setEntityType(category.getEntityType());
        dto.setParentId(category.getParentId());
        dto.setDisplayOrder(category.getDisplayOrder());
        dto.setIsActive(category.getIsActive());
        dto.setUsageCount(category.getUsageCount());
        dto.setCreatedBy(category.getCreatedBy());
        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getUpdatedAt());
        
        if (category.getParentId() != null) {
            categoryRepository.findById(category.getParentId())
                    .ifPresent(parent -> dto.setParentName(parent.getName()));
        }
        
        return dto;
    }
    
    private Category toEntity(CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setEntityType(dto.getEntityType());
        category.setParentId(dto.getParentId());
        category.setDisplayOrder(dto.getDisplayOrder());
        category.setIsActive(dto.getIsActive());
        category.setCreatedBy(dto.getCreatedBy());
        return category;
    }
}

