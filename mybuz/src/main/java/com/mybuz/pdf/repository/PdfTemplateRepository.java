package com.mybuz.pdf.repository;

import com.mybuz.pdf.model.PdfTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PdfTemplateRepository extends JpaRepository<PdfTemplate, UUID> {
    
    List<PdfTemplate> findByModuleNameAndIsActiveTrue(String moduleName);
    
    List<PdfTemplate> findByModuleName(String moduleName);
    
    List<PdfTemplate> findByIsActiveTrue();
    
    Optional<PdfTemplate> findByIdAndIsActiveTrue(UUID id);
    
    Optional<PdfTemplate> findByModuleNameAndIsDefaultTrueAndIsActiveTrue(String moduleName);
    
    @Query("SELECT pt FROM PdfTemplate pt WHERE pt.moduleName = :moduleName AND pt.isActive = true ORDER BY pt.isDefault DESC, pt.name ASC")
    List<PdfTemplate> findActiveTemplatesByModule(@Param("moduleName") String moduleName);
}

