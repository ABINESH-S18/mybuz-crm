package com.mybuz.email.repository;

import com.mybuz.email.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailRepository extends JpaRepository<Email, UUID> {
    
    Optional<Email> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Email> findByDeletedAtIsNull();
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND " +
           "e.fromAddress = :emailAddress OR e.toAddresses LIKE CONCAT('%', :emailAddress, '%')")
    List<Email> findByEmailAddress(@Param("emailAddress") String emailAddress);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND " +
           "e.relatedModule = :module AND e.relatedId = :relatedId")
    List<Email> findByRelatedEntity(@Param("module") String module, @Param("relatedId") UUID relatedId);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.sentBy = :userId")
    List<Email> findBySentBy(@Param("userId") UUID userId);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND " +
           "(LOWER(e.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.body) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Email> searchEmails(@Param("search") String search);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.status = :status")
    List<Email> findByStatus(@Param("status") String status);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.emailType = :emailType")
    List<Email> findByEmailType(@Param("emailType") String emailType);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.threadId = :threadId")
    List<Email> findByThreadId(@Param("threadId") UUID threadId);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.parentEmailId = :parentId")
    List<Email> findByParentEmailId(@Param("parentId") UUID parentId);
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.isRead = false")
    List<Email> findUnreadEmails();
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.isStarred = true")
    List<Email> findStarredEmails();
    
    @Query("SELECT e FROM Email e WHERE e.deletedAt IS NULL AND e.isImportant = true")
    List<Email> findImportantEmails();
}

