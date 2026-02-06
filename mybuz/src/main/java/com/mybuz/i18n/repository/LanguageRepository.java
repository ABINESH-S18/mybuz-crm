package com.mybuz.i18n.repository;

import com.mybuz.i18n.model.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LanguageRepository extends JpaRepository<Language, UUID> {
    
    Optional<Language> findByCode(String code);
    
    Optional<Language> findByIsDefaultTrue();
    
    java.util.List<Language> findByIsActiveTrueOrderByNameAsc();
}

