package com.mybuz.knowledgebase.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.knowledgebase.dto.ArticleDTO;
import com.mybuz.knowledgebase.model.Article;
import com.mybuz.knowledgebase.model.Category;
import com.mybuz.knowledgebase.repository.ArticleRepository;
import com.mybuz.knowledgebase.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ArticleService {
    
    @Autowired
    private ArticleRepository articleRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<ArticleDTO> getAllArticles() {
        return articleRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ArticleDTO> getPublishedArticles() {
        return articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ArticleDTO> getArticlesByCategory(UUID categoryId) {
        return articleRepository.findByIsPublishedTrueAndCategoryIdOrderByPublishedAtDesc(categoryId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ArticleDTO> getArticlesByAuthor(String authorId) {
        return articleRepository.findByAuthorIdOrderByCreatedAtDesc(authorId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ArticleDTO> searchArticles(String query) {
        return articleRepository.searchPublishedArticles(query)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public ArticleDTO getArticleById(UUID id) {
        return articleRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public ArticleDTO getArticleBySlug(String slug) {
        return articleRepository.findBySlug(slug)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public ArticleDTO createArticle(ArticleDTO dto) {
        Article article = toEntity(dto);
        article = articleRepository.save(article);
        
        // Update category article count
        if (article.getCategoryId() != null) {
            updateCategoryArticleCount(article.getCategoryId());
        }
        
        return toDTO(article);
    }
    
    public ArticleDTO updateArticle(UUID id, ArticleDTO dto) {
        return articleRepository.findById(id).map(existing -> {
            UUID oldCategoryId = existing.getCategoryId();
            
            existing.setTitle(dto.getTitle());
            existing.setSlug(dto.getSlug());
            existing.setSummary(dto.getSummary());
            existing.setContent(dto.getContent());
            existing.setCategoryId(dto.getCategoryId());
            existing.setStatus(dto.getStatus());
            existing.setIsPublished(dto.getIsPublished());
            existing.setTags(dto.getTags() != null ? String.join(",", dto.getTags()) : null);
            existing.setMetaKeywords(dto.getMetaKeywords());
            existing.setMetaDescription(dto.getMetaDescription());
            
            existing = articleRepository.save(existing);
            
            // Update category article counts
            if (oldCategoryId != null && !oldCategoryId.equals(dto.getCategoryId())) {
                updateCategoryArticleCount(oldCategoryId);
            }
            if (dto.getCategoryId() != null) {
                updateCategoryArticleCount(dto.getCategoryId());
            }
            
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteArticle(UUID id) {
        articleRepository.findById(id).ifPresent(article -> {
            UUID categoryId = article.getCategoryId();
            articleRepository.deleteById(id);
            if (categoryId != null) {
                updateCategoryArticleCount(categoryId);
            }
        });
    }
    
    public void incrementViewCount(UUID id) {
        articleRepository.findById(id).ifPresent(article -> {
            article.setViewCount(article.getViewCount() + 1);
            articleRepository.save(article);
        });
    }
    
    public void markHelpful(UUID id, Boolean helpful) {
        articleRepository.findById(id).ifPresent(article -> {
            if (helpful) {
                article.setHelpfulCount(article.getHelpfulCount() + 1);
            } else {
                article.setNotHelpfulCount(article.getNotHelpfulCount() + 1);
            }
            articleRepository.save(article);
        });
    }
    
    private void updateCategoryArticleCount(UUID categoryId) {
        categoryRepository.findById(categoryId).ifPresent(category -> {
            Long count = articleRepository.countByCategoryId(categoryId);
            category.setArticleCount(count);
            categoryRepository.save(category);
        });
    }
    
    private ArticleDTO toDTO(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSlug(article.getSlug());
        dto.setSummary(article.getSummary());
        dto.setContent(article.getContent());
        dto.setCategoryId(article.getCategoryId());
        dto.setStatus(article.getStatus());
        dto.setIsPublished(article.getIsPublished());
        dto.setPublishedAt(article.getPublishedAt());
        dto.setAuthorId(article.getAuthorId());
        dto.setAuthorName(article.getAuthorName());
        dto.setViewCount(article.getViewCount());
        dto.setHelpfulCount(article.getHelpfulCount());
        dto.setNotHelpfulCount(article.getNotHelpfulCount());
        try {
            if (article.getTags() != null && !article.getTags().isEmpty()) {
                dto.setTags(List.of(article.getTags().split(",")));
            }
        } catch (Exception e) {
            dto.setTags(List.of());
        }
        dto.setMetaKeywords(article.getMetaKeywords());
        dto.setMetaDescription(article.getMetaDescription());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());
        
        // Load category name
        if (article.getCategoryId() != null) {
            categoryRepository.findById(article.getCategoryId())
                    .ifPresent(category -> dto.setCategoryName(category.getName()));
        }
        
        return dto;
    }
    
    private Article toEntity(ArticleDTO dto) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setSlug(dto.getSlug());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(dto.getStatus() != null ? dto.getStatus() : Article.ArticleStatus.DRAFT);
        article.setIsPublished(dto.getIsPublished() != null ? dto.getIsPublished() : false);
        article.setAuthorId(dto.getAuthorId());
        article.setAuthorName(dto.getAuthorName());
        try {
            article.setTags(dto.getTags() != null ? String.join(",", dto.getTags()) : null);
        } catch (Exception e) {
            article.setTags(null);
        }
        article.setMetaKeywords(dto.getMetaKeywords());
        article.setMetaDescription(dto.getMetaDescription());
        return article;
    }
}

