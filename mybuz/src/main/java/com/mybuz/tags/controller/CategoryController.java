package com.mybuz.tags.controller;

import com.mybuz.tags.dto.CategoryDTO;
import com.mybuz.tags.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("tagsCategoryController")
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<CategoryDTO>> getCategoriesByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(categoryService.getCategoriesByEntityType(entityType));
    }
    
    @GetMapping("/tree/{entityType}")
    public ResponseEntity<List<CategoryDTO>> getCategoryTree(@PathVariable String entityType) {
        return ResponseEntity.ok(categoryService.getCategoryTree(entityType));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<List<CategoryDTO>> getCategoriesForEntity(@PathVariable String entityType,
                                                                    @PathVariable UUID entityId) {
        return ResponseEntity.ok(categoryService.getCategoriesForEntity(entityType, entityId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable UUID id) {
        return categoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO dto) {
        try {
            CategoryDTO created = categoryService.createCategory(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable UUID id,
                                                      @Valid @RequestBody CategoryDTO dto) {
        try {
            return categoryService.updateCategory(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/entity/{entityType}/{entityId}/{categoryId}")
    public ResponseEntity<Void> assignCategory(@PathVariable String entityType,
                                               @PathVariable UUID entityId,
                                               @PathVariable UUID categoryId) {
        categoryService.assignCategoryToEntity(entityType, entityId, categoryId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<Void> removeCategory(@PathVariable String entityType,
                                                @PathVariable UUID entityId) {
        categoryService.removeCategoryFromEntity(entityType, entityId);
        return ResponseEntity.noContent().build();
    }
}

