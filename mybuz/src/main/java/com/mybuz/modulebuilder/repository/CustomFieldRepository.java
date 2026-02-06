package com.mybuz.modulebuilder.repository;

import com.mybuz.modulebuilder.model.CustomField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("moduleBuilderCustomFieldRepository")
public interface CustomFieldRepository extends JpaRepository<CustomField, UUID> {

    List<CustomField> findByModuleIdOrderByDisplayOrderAsc(UUID moduleId);

    void deleteByModuleId(UUID moduleId);
}
