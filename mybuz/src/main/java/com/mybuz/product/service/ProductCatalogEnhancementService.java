package com.mybuz.product.service;

import com.mybuz.product.model.*;
import com.mybuz.product.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ProductCatalogEnhancementService {
    
    @Autowired
    private ProductVariantRepository variantRepository;
    
    @Autowired
    private ProductBundleRepository bundleRepository;
    
    @Autowired
    private InventoryMovementRepository movementRepository;
    
    @Autowired
    private ProductAttributeRepository attributeRepository;
    
    @Autowired
    private ProductRelationshipRepository relationshipRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    // Product Variants
    public List<ProductVariant> getVariantsByProduct(UUID productId) {
        return variantRepository.findByProductIdAndDeletedAtIsNull(productId);
    }
    
    public Optional<ProductVariant> getVariantById(UUID id) {
        return variantRepository.findByIdAndDeletedAtIsNull(id);
    }
    
    public ProductVariant createVariant(ProductVariant variant) {
        // If this is the first variant or marked as default, set as default
        List<ProductVariant> existingVariants = variantRepository.findByProductIdAndDeletedAtIsNull(variant.getProduct().getId());
        if (existingVariants.isEmpty() || variant.getIsDefault()) {
            // Unset other defaults
            existingVariants.forEach(v -> v.setIsDefault(false));
            variant.setIsDefault(true);
        }
        return variantRepository.save(variant);
    }
    
    public Optional<ProductVariant> updateVariant(UUID id, ProductVariant variant) {
        return variantRepository.findByIdAndDeletedAtIsNull(id).map(existing -> {
            existing.setVariantCode(variant.getVariantCode());
            existing.setVariantName(variant.getVariantName());
            existing.setAttributeValues(variant.getAttributeValues());
            if (variant.getUnitPrice() != null) existing.setUnitPrice(variant.getUnitPrice());
            if (variant.getCostPrice() != null) existing.setCostPrice(variant.getCostPrice());
            existing.setQuantityInStock(variant.getQuantityInStock());
            existing.setReorderLevel(variant.getReorderLevel());
            existing.setWeight(variant.getWeight());
            existing.setImageUrl(variant.getImageUrl());
            existing.setIsActive(variant.getIsActive());
            return variantRepository.save(existing);
        });
    }
    
    // Product Bundles
    public List<ProductBundle> getBundleComponents(UUID bundleProductId) {
        return bundleRepository.findByBundleProductIdOrderBySortOrderAsc(bundleProductId);
    }
    
    public ProductBundle addBundleComponent(ProductBundle bundle) {
        return bundleRepository.save(bundle);
    }
    
    public void removeBundleComponent(UUID bundleId) {
        bundleRepository.deleteById(bundleId);
    }
    
    public BigDecimal calculateBundlePrice(UUID bundleProductId) {
        List<ProductBundle> components = bundleRepository.findByBundleProductIdOrderBySortOrderAsc(bundleProductId);
        BigDecimal totalPrice = BigDecimal.ZERO;
        
        for (ProductBundle component : components) {
            BigDecimal componentPrice = component.getUnitPrice() != null 
                    ? component.getUnitPrice() 
                    : component.getComponentProduct().getUnitPrice();
            
            if (component.getDiscountPercent() != null) {
                BigDecimal discount = componentPrice.multiply(component.getDiscountPercent())
                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                componentPrice = componentPrice.subtract(discount);
            }
            
            totalPrice = totalPrice.add(componentPrice.multiply(BigDecimal.valueOf(component.getQuantity())));
        }
        
        return totalPrice;
    }
    
    // Inventory Management
    public InventoryMovement recordInventoryMovement(UUID productId, UUID variantId, String movementType,
                                                     Integer quantity, String referenceType, UUID referenceId,
                                                     String referenceNumber, UUID warehouseId, String location, String notes) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found");
        }
        
        Product product = productOpt.get();
        Integer quantityBefore = variantId != null 
                ? getVariantById(variantId).map(ProductVariant::getQuantityInStock).orElse(0)
                : product.getQuantityInStock();
        
        Integer quantityAfter;
        if ("In".equals(movementType) || "Return".equals(movementType)) {
            quantityAfter = quantityBefore + quantity;
        } else if ("Out".equals(movementType) || "Transfer".equals(movementType)) {
            quantityAfter = quantityBefore - quantity;
        } else { // Adjustment
            quantityAfter = quantity;
        }
        
        // Update stock
        if (variantId != null) {
            getVariantById(variantId).ifPresent(variant -> {
                variant.setQuantityInStock(quantityAfter);
                variantRepository.save(variant);
            });
        } else {
            product.setQuantityInStock(quantityAfter);
            productRepository.save(product);
        }
        
        // Record movement
        InventoryMovement movement = new InventoryMovement();
        movement.setProduct(product);
        movement.setVariantId(variantId);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setQuantityBefore(quantityBefore);
        movement.setQuantityAfter(quantityAfter);
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        movement.setReferenceNumber(referenceNumber);
        movement.setWarehouseId(warehouseId);
        movement.setLocation(location);
        movement.setNotes(notes);
        
        return movementRepository.save(movement);
    }
    
    public List<InventoryMovement> getInventoryHistory(UUID productId, UUID variantId) {
        if (variantId != null) {
            return movementRepository.findByVariantIdOrderByCreatedAtDesc(variantId);
        }
        return movementRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }
    
    // Product Attributes
    public List<ProductAttribute> getAllAttributes() {
        return attributeRepository.findAllByOrderBySortOrderAsc();
    }
    
    public List<ProductAttribute> getVariantAttributes() {
        return attributeRepository.findByIsVariantAttributeTrueOrderBySortOrderAsc();
    }
    
    public ProductAttribute createAttribute(ProductAttribute attribute) {
        return attributeRepository.save(attribute);
    }
    
    // Product Relationships
    public List<ProductRelationship> getProductRelationships(UUID productId, String relationshipType) {
        if (relationshipType != null) {
            return relationshipRepository.findByProductIdAndRelationshipTypeAndIsActiveTrueOrderBySortOrderAsc(
                    productId, relationshipType);
        }
        return relationshipRepository.findByProductIdAndIsActiveTrueOrderBySortOrderAsc(productId);
    }
    
    public ProductRelationship createRelationship(ProductRelationship relationship) {
        return relationshipRepository.save(relationship);
    }
    
    public void removeRelationship(UUID relationshipId) {
        relationshipRepository.deleteById(relationshipId);
    }
}

