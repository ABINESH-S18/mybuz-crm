package com.mybuz.product.repository;

import com.mybuz.product.model.ProductRelationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRelationshipRepository extends JpaRepository<ProductRelationship, UUID> {
    
    List<ProductRelationship> findByProductIdAndIsActiveTrueOrderBySortOrderAsc(UUID productId);
    
    List<ProductRelationship> findByProductIdAndRelationshipTypeAndIsActiveTrueOrderBySortOrderAsc(
            UUID productId, String relationshipType);
    
    List<ProductRelationship> findByRelatedProductIdAndIsActiveTrueOrderBySortOrderAsc(UUID relatedProductId);
}

