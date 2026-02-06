package com.mybuz.knowledgebase.controller;

import com.mybuz.knowledgebase.dto.ArticleDTO;
import com.mybuz.knowledgebase.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/knowledge-base/articles")
//@CrossOrigin(origins = "*")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;
    
    @GetMapping
    public ResponseEntity<List<ArticleDTO>> getAllArticles() {
        return ResponseEntity.ok(articleService.getAllArticles());
    }
    
    @GetMapping("/published")
    public ResponseEntity<List<ArticleDTO>> getPublishedArticles() {
        return ResponseEntity.ok(articleService.getPublishedArticles());
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ArticleDTO>> getArticlesByCategory(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(articleService.getArticlesByCategory(categoryId));
    }
    
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<ArticleDTO>> getArticlesByAuthor(@PathVariable String authorId) {
        return ResponseEntity.ok(articleService.getArticlesByAuthor(authorId));
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<ArticleDTO>> searchArticles(@RequestParam String query) {
        return ResponseEntity.ok(articleService.searchArticles(query));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ArticleDTO> getArticleById(@PathVariable UUID id) {
        ArticleDTO article = articleService.getArticleById(id);
        if (article != null) {
            return ResponseEntity.ok(article);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ArticleDTO> getArticleBySlug(@PathVariable String slug) {
        ArticleDTO article = articleService.getArticleBySlug(slug);
        if (article != null) {
            return ResponseEntity.ok(article);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<ArticleDTO> createArticle(@Valid @RequestBody ArticleDTO dto) {
        ArticleDTO created = articleService.createArticle(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ArticleDTO> updateArticle(
            @PathVariable UUID id,
            @Valid @RequestBody ArticleDTO dto) {
        ArticleDTO updated = articleService.updateArticle(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable UUID id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/view")
    public ResponseEntity<Void> incrementViewCount(@PathVariable UUID id) {
        articleService.incrementViewCount(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/helpful")
    public ResponseEntity<Void> markHelpful(@PathVariable UUID id, @RequestParam Boolean helpful) {
        articleService.markHelpful(id, helpful);
        return ResponseEntity.ok().build();
    }
}

