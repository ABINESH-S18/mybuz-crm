package com.mybuz.auth.repository;

import com.mybuz.auth.model.PasswordPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PasswordPolicyRepository extends JpaRepository<PasswordPolicy, UUID> {
    
    Optional<PasswordPolicy> findByIsDefaultTrueAndIsActiveTrue();
    
    List<PasswordPolicy> findByIsActiveTrue();
}

