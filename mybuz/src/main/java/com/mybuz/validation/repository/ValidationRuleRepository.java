package com.mybuz.validation.repository;

import com.mybuz.validation.model.ValidationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ValidationRuleRepository extends JpaRepository<ValidationRule, UUID> {

        @org.springframework.data.jpa.repository.Query("SELECT v FROM ValidationRule v WHERE LOWER(v.entityType) = LOWER(:entityType) AND v.isActive = :isActive ORDER BY v.priority DESC")
        List<ValidationRule> findByEntityTypeAndIsActiveOrderByPriorityDesc(
                        @org.springframework.data.repository.query.Param("entityType") String entityType,
                        @org.springframework.data.repository.query.Param("isActive") Boolean isActive);

        @org.springframework.data.jpa.repository.Query("SELECT v FROM ValidationRule v WHERE LOWER(v.entityType) = LOWER(:entityType) ORDER BY v.priority DESC")
        List<ValidationRule> findByEntityType(
                        @org.springframework.data.repository.query.Param("entityType") String entityType);

        @org.springframework.data.jpa.repository.Query("SELECT v FROM ValidationRule v WHERE v.entityType = :entityType AND v.fieldName = :fieldName AND v.isActive = true ORDER BY v.priority DESC")
        List<ValidationRule> findByEntityTypeAndFieldNameAndIsActiveTrueOrderByPriorityDesc(
                        @org.springframework.data.repository.query.Param("entityType") String entityType,
                        @org.springframework.data.repository.query.Param("fieldName") String fieldName);

        @org.springframework.data.jpa.repository.Query("SELECT v FROM ValidationRule v WHERE v.entityType = :entityType AND v.validationTrigger = :trigger AND v.isActive = true ORDER BY v.priority DESC")
        List<ValidationRule> findByEntityTypeAndValidationTriggerAndIsActiveTrueOrderByPriorityDesc(
                        @org.springframework.data.repository.query.Param("entityType") String entityType,
                        @org.springframework.data.repository.query.Param("trigger") ValidationRule.ValidationTrigger trigger);
}
