package com.mybuz.theme.repository;

import com.mybuz.theme.model.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ThemeRepository extends JpaRepository<Theme, UUID> {
    
    List<Theme> findByIsActiveTrueOrderByNameAsc();
    
    List<Theme> findByIsSystemTrue();
}

