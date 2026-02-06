package com.mybuz.product.repository;

import com.mybuz.product.model.ProductBundle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductBundleRepository extends JpaRepository<ProductBundle, UUID> {
    
    List<ProductBundle> findByBundleProductIdOrderBySortOrderAsc(UUID bundleProductId);
    
    List<ProductBundle> findByComponentProductId(UUID componentProductId);
}

