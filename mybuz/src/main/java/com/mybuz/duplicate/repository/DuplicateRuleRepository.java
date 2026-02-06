package com.mybuz.duplicate.repository;

import com.mybuz.duplicate.model.DuplicateRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DuplicateRuleRepository extends JpaRepository<DuplicateRule, UUID> {
    
    List<DuplicateRule> findByModuleNameAndIsActiveTrue(String moduleName);
    
    List<DuplicateRule> findByModuleName(String moduleName);
    
    List<DuplicateRule> findByIsActiveTrue();
    
    Optional<DuplicateRule> findByIdAndIsActiveTrue(UUID id);
}

