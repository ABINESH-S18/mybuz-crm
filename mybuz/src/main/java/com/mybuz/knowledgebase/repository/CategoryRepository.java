package com.mybuz.knowledgebase.repository;

import com.mybuz.knowledgebase.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository("knowledgeBaseCategoryRepository")
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByParentIdIsNullOrderByDisplayOrderAsc();

    List<Category> findByParentIdOrderByDisplayOrderAsc(UUID parentId);

    List<Category> findByIsActiveTrueOrderByDisplayOrderAsc();

    Optional<Category> findBySlug(String slug);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.categoryId = :categoryId AND a.isPublished = true")
    Long countPublishedArticlesByCategoryId(@Param("categoryId") UUID categoryId);
}
