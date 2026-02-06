package com.mybuz.i18n.repository;

import com.mybuz.i18n.model.Translation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TranslationRepository extends JpaRepository<Translation, UUID> {
    
    List<Translation> findByLanguageCode(String languageCode);
    
    List<Translation> findByLanguageCodeAndModule(String languageCode, String module);
    
    Optional<Translation> findByLanguageCodeAndTranslationKey(String languageCode, String translationKey);
    
    @Query("SELECT t FROM Translation t WHERE t.languageCode = :languageCode AND t.translationKey LIKE :keyPattern")
    List<Translation> findByLanguageCodeAndKeyPattern(@Param("languageCode") String languageCode, @Param("keyPattern") String keyPattern);
    
    @Query("SELECT COUNT(t) FROM Translation t WHERE t.languageCode = :languageCode")
    Long countByLanguageCode(@Param("languageCode") String languageCode);
    
    @Query("SELECT COUNT(t) FROM Translation t WHERE t.languageCode = :languageCode AND t.isVerified = true")
    Long countVerifiedByLanguageCode(@Param("languageCode") String languageCode);
}

