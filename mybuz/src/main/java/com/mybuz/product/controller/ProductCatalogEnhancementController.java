package com.mybuz.product.controller;

import com.mybuz.product.model.*;
import com.mybuz.product.service.ProductCatalogEnhancementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products/catalog")
//@CrossOrigin(origins = "*")
public class ProductCatalogEnhancementController {
    
    @Autowired
    private ProductCatalogEnhancementService enhancementService;
    
    // Product Variants
    @GetMapping("/{productId}/variants")
    public ResponseEntity<List<ProductVariant>> getProductVariants(@PathVariable UUID productId) {
        return ResponseEntity.ok(enhancementService.getVariantsByProduct(productId));
    }
    
    @GetMapping("/variants/{id}")
    public ResponseEntity<ProductVariant> getVariant(@PathVariable UUID id) {
        return enhancementService.getVariantById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{productId}/variants")
    public ResponseEntity<ProductVariant> createVariant(@PathVariable UUID productId,
                                                          @RequestBody ProductVariant variant) {
        // Set product from path
        variant.getProduct().setId(productId);
        ProductVariant created = enhancementService.createVariant(variant);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/variants/{id}")
    public ResponseEntity<ProductVariant> updateVariant(@PathVariable UUID id,
                                                          @RequestBody ProductVariant variant) {
        return enhancementService.updateVariant(id, variant)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Product Bundles
    @GetMapping("/{bundleProductId}/bundles")
    public ResponseEntity<List<ProductBundle>> getBundleComponents(@PathVariable UUID bundleProductId) {
        return ResponseEntity.ok(enhancementService.getBundleComponents(bundleProductId));
    }
    
    @GetMapping("/{bundleProductId}/bundles/price")
    public ResponseEntity<BigDecimal> getBundlePrice(@PathVariable UUID bundleProductId) {
        BigDecimal price = enhancementService.calculateBundlePrice(bundleProductId);
        return ResponseEntity.ok(price);
    }
    
    @PostMapping("/{bundleProductId}/bundles")
    public ResponseEntity<ProductBundle> addBundleComponent(@PathVariable UUID bundleProductId,
                                                            @RequestBody ProductBundle bundle) {
        // Set bundle product from path
        bundle.getBundleProduct().setId(bundleProductId);
        ProductBundle created = enhancementService.addBundleComponent(bundle);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @DeleteMapping("/bundles/{bundleId}")
    public ResponseEntity<Void> removeBundleComponent(@PathVariable UUID bundleId) {
        enhancementService.removeBundleComponent(bundleId);
        return ResponseEntity.noContent().build();
    }
    
    // Inventory Management
    @PostMapping("/inventory/movements")
    public ResponseEntity<InventoryMovement> recordInventoryMovement(@RequestBody InventoryMovementRequest request) {
        InventoryMovement movement = enhancementService.recordInventoryMovement(
                request.getProductId(),
                request.getVariantId(),
                request.getMovementType(),
                request.getQuantity(),
                request.getReferenceType(),
                request.getReferenceId(),
                request.getReferenceNumber(),
                request.getWarehouseId(),
                request.getLocation(),
                request.getNotes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(movement);
    }
    
    @GetMapping("/{productId}/inventory/history")
    public ResponseEntity<List<InventoryMovement>> getInventoryHistory(
            @PathVariable UUID productId,
            @RequestParam(required = false) UUID variantId) {
        return ResponseEntity.ok(enhancementService.getInventoryHistory(productId, variantId));
    }
    
    // Product Attributes
    @GetMapping("/attributes")
    public ResponseEntity<List<ProductAttribute>> getAllAttributes(
            @RequestParam(required = false) Boolean variantOnly) {
        if (variantOnly != null && variantOnly) {
            return ResponseEntity.ok(enhancementService.getVariantAttributes());
        }
        return ResponseEntity.ok(enhancementService.getAllAttributes());
    }
    
    @PostMapping("/attributes")
    public ResponseEntity<ProductAttribute> createAttribute(@RequestBody ProductAttribute attribute) {
        ProductAttribute created = enhancementService.createAttribute(attribute);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    // Product Relationships
    @GetMapping("/{productId}/relationships")
    public ResponseEntity<List<ProductRelationship>> getProductRelationships(
            @PathVariable UUID productId,
            @RequestParam(required = false) String relationshipType) {
        return ResponseEntity.ok(enhancementService.getProductRelationships(productId, relationshipType));
    }
    
    @PostMapping("/{productId}/relationships")
    public ResponseEntity<ProductRelationship> createRelationship(@PathVariable UUID productId,
                                                                  @RequestBody ProductRelationship relationship) {
        // Set product from path
        relationship.getProduct().setId(productId);
        ProductRelationship created = enhancementService.createRelationship(relationship);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @DeleteMapping("/relationships/{relationshipId}")
    public ResponseEntity<Void> removeRelationship(@PathVariable UUID relationshipId) {
        enhancementService.removeRelationship(relationshipId);
        return ResponseEntity.noContent().build();
    }
    
    // Request DTO for inventory movement
    public static class InventoryMovementRequest {
        private UUID productId;
        private UUID variantId;
        private String movementType;
        private Integer quantity;
        private String referenceType;
        private UUID referenceId;
        private String referenceNumber;
        private UUID warehouseId;
        private String location;
        private String notes;
        
        // Getters and Setters
        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public UUID getVariantId() { return variantId; }
        public void setVariantId(UUID variantId) { this.variantId = variantId; }
        public String getMovementType() { return movementType; }
        public void setMovementType(String movementType) { this.movementType = movementType; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getReferenceType() { return referenceType; }
        public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
        public UUID getReferenceId() { return referenceId; }
        public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }
        public String getReferenceNumber() { return referenceNumber; }
        public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
        public UUID getWarehouseId() { return warehouseId; }
        public void setWarehouseId(UUID warehouseId) { this.warehouseId = warehouseId; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}

