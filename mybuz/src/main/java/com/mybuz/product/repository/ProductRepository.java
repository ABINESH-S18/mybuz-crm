package com.mybuz.product.repository;

import com.mybuz.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    
    Optional<Product> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<Product> findByProductCodeAndDeletedAtIsNull(String productCode);
    
    List<Product> findByDeletedAtIsNull();
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.isActive = true")
    List<Product> findActiveProducts();
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Product> searchProducts(@Param("search") String search);
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.category = :category")
    List<Product> findByCategory(@Param("category") String category);
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.type = :type")
    List<Product> findByType(@Param("type") String type);
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.status = :status")
    List<Product> findByStatus(@Param("status") String status);
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.quantityInStock <= p.reorderLevel")
    List<Product> findLowStockProducts();
}

