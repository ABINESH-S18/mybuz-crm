package com.mybuz.document.repository;

import com.mybuz.document.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
    
    Optional<Document> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Document> findByDeletedAtIsNull();
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND " +
           "d.relatedModule = :module AND d.relatedId = :relatedId")
    List<Document> findByRelatedEntity(@Param("module") String module, @Param("relatedId") UUID relatedId);
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND d.uploadedBy = :userId")
    List<Document> findByUploadedBy(@Param("userId") UUID userId);
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND " +
           "(LOWER(d.fileName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(d.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Document> searchDocuments(@Param("search") String search);
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND d.category = :category")
    List<Document> findByCategory(@Param("category") String category);
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND d.fileType = :fileType")
    List<Document> findByFileType(@Param("fileType") String fileType);
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND d.parentDocumentId = :parentId")
    List<Document> findByParentDocumentId(@Param("parentId") UUID parentId);
    
    @Query("SELECT d FROM Document d WHERE d.deletedAt IS NULL AND d.isLatestVersion = true")
    List<Document> findLatestVersions();
}

