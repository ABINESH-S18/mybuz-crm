package com.mybuz.email.repository;

import com.mybuz.email.model.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, UUID> {
    
    List<EmailTemplate> findByDeletedAtIsNull();
    
    Optional<EmailTemplate> findByIdAndDeletedAtIsNull(UUID id);
    
    List<EmailTemplate> findByCategoryAndDeletedAtIsNull(String category);
    
    List<EmailTemplate> findByRelatedModuleAndDeletedAtIsNull(String relatedModule);
    
    List<EmailTemplate> findByIsActiveTrueAndDeletedAtIsNull();
    
    List<EmailTemplate> findByLanguageAndDeletedAtIsNull(String language);
    
    @Query("SELECT et FROM EmailTemplate et WHERE et.deletedAt IS NULL AND " +
           "(LOWER(et.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(et.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(et.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<EmailTemplate> searchTemplates(@Param("searchTerm") String searchTerm);
    
    List<EmailTemplate> findByCategoryAndIsActiveTrueAndDeletedAtIsNull(String category);
    
    List<EmailTemplate> findByRelatedModuleAndIsActiveTrueAndDeletedAtIsNull(String relatedModule);
}

