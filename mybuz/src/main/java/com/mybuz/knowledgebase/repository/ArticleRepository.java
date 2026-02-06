package com.mybuz.knowledgebase.repository;

import com.mybuz.knowledgebase.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArticleRepository extends JpaRepository<Article, UUID> {
    
    List<Article> findByCategoryIdOrderByCreatedAtDesc(UUID categoryId);
    
    List<Article> findByAuthorIdOrderByCreatedAtDesc(String authorId);
    
    List<Article> findByIsPublishedTrueOrderByPublishedAtDesc();
    
    List<Article> findByIsPublishedTrueAndCategoryIdOrderByPublishedAtDesc(UUID categoryId);
    
    @Query("SELECT a FROM Article a WHERE a.isPublished = true AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.content) LIKE LOWER(CONCAT('%', :query, '%'))) ORDER BY a.publishedAt DESC")
    List<Article> searchPublishedArticles(@Param("query") String query);
    
    Optional<Article> findBySlug(String slug);
    
    @Query("SELECT COUNT(a) FROM Article a WHERE a.categoryId = :categoryId")
    Long countByCategoryId(@Param("categoryId") UUID categoryId);
}

