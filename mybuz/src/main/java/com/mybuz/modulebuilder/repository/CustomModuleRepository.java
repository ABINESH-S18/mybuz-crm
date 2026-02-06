package com.mybuz.modulebuilder.repository;

import com.mybuz.modulebuilder.model.CustomModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomModuleRepository extends JpaRepository<CustomModule, UUID> {
    
    Optional<CustomModule> findByModuleName(String moduleName);
    
    List<CustomModule> findByIsActiveTrueOrderByMenuOrderAsc();
    
    List<CustomModule> findByCreatedByOrderByCreatedAtDesc(String createdBy);
}

