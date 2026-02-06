package com.mybuz.product.repository;

import com.mybuz.product.model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {
    
    List<ProductVariant> findByProductIdAndDeletedAtIsNull(UUID productId);
    
    Optional<ProductVariant> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<ProductVariant> findByVariantCodeAndDeletedAtIsNull(String variantCode);
    
    Optional<ProductVariant> findByProductIdAndIsDefaultTrueAndDeletedAtIsNull(UUID productId);
}

