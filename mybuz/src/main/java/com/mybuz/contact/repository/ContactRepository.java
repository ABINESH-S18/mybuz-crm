package com.mybuz.contact.repository;

import com.mybuz.contact.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContactRepository extends JpaRepository<Contact, UUID> {
    
    Optional<Contact> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Contact> findByDeletedAtIsNull();
    
    List<Contact> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<Contact> findByAssignedUserIdAndDeletedAtIsNull(UUID assignedUserId);
    
    @Query("SELECT c FROM Contact c WHERE c.deletedAt IS NULL AND " +
           "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.email1) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.phoneMobile) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.phoneWork) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Contact> searchContacts(@Param("search") String search);
    
    @Query("SELECT c FROM Contact c WHERE c.deletedAt IS NULL AND c.leadSource = :leadSource")
    List<Contact> findByLeadSource(@Param("leadSource") String leadSource);
}

