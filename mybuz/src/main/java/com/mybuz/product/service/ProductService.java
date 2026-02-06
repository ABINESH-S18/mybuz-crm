package com.mybuz.product.service;

import com.mybuz.product.dto.ProductDTO;
import com.mybuz.product.model.Product;
import com.mybuz.product.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    public List<ProductDTO> findAll() {
        return productRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ProductDTO> findActiveProducts() {
        return productRepository.findActiveProducts().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ProductDTO> findById(UUID id) {
        return productRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public Optional<ProductDTO> findByProductCode(String productCode) {
        return productRepository.findByProductCodeAndDeletedAtIsNull(productCode)
                .map(this::convertToDTO);
    }
    
    public List<ProductDTO> search(String searchTerm) {
        return productRepository.searchProducts(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ProductDTO> findByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ProductDTO> findByType(String type) {
        return productRepository.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ProductDTO> findByStatus(String status) {
        return productRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ProductDTO> findLowStockProducts() {
        return productRepository.findLowStockProducts().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ProductDTO create(ProductDTO productDTO) {
        Product product = convertToEntity(productDTO);
        product = productRepository.save(product);
        return convertToDTO(product);
    }
    
    public Optional<ProductDTO> update(UUID id, ProductDTO productDTO) {
        return productRepository.findByIdAndDeletedAtIsNull(id).map(product -> {
            updateEntityFromDTO(product, productDTO);
            product = productRepository.save(product);
            return convertToDTO(product);
        });
    }
    
    public boolean delete(UUID id) {
        return productRepository.findByIdAndDeletedAtIsNull(id).map(product -> {
            product.setDeletedAt(LocalDateTime.now());
            productRepository.save(product);
            return true;
        }).orElse(false);
    }
    
    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId().toString());
        dto.setName(product.getName());
        dto.setProductCode(product.getProductCode());
        dto.setDescription(product.getDescription());
        dto.setCategory(product.getCategory());
        dto.setType(product.getType());
        dto.setUnitPrice(product.getUnitPrice());
        dto.setCostPrice(product.getCostPrice());
        dto.setCurrencyId(product.getCurrencyId() != null ? product.getCurrencyId().toString() : null);
        dto.setQuantityInStock(product.getQuantityInStock());
        dto.setReorderLevel(product.getReorderLevel());
        dto.setTaxable(product.getTaxable());
        dto.setTaxRate(product.getTaxRate());
        dto.setWeight(product.getWeight());
        dto.setWeightUnit(product.getWeightUnit());
        dto.setManufacturer(product.getManufacturer());
        dto.setVendor(product.getVendor());
        dto.setStatus(product.getStatus());
        dto.setIsActive(product.getIsActive());
        dto.setImageUrl(product.getImageUrl());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }
    
    private Product convertToEntity(ProductDTO dto) {
        Product product = new Product();
        updateEntityFromDTO(product, dto);
        return product;
    }
    
    private void updateEntityFromDTO(Product product, ProductDTO dto) {
        if (dto.getName() != null) product.setName(dto.getName());
        if (dto.getProductCode() != null) product.setProductCode(dto.getProductCode());
        if (dto.getDescription() != null) product.setDescription(dto.getDescription());
        if (dto.getCategory() != null) product.setCategory(dto.getCategory());
        if (dto.getType() != null) product.setType(dto.getType());
        if (dto.getUnitPrice() != null) product.setUnitPrice(dto.getUnitPrice());
        if (dto.getCostPrice() != null) product.setCostPrice(dto.getCostPrice());
        if (dto.getCurrencyId() != null) product.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getQuantityInStock() != null) product.setQuantityInStock(dto.getQuantityInStock());
        if (dto.getReorderLevel() != null) product.setReorderLevel(dto.getReorderLevel());
        if (dto.getTaxable() != null) product.setTaxable(dto.getTaxable());
        if (dto.getTaxRate() != null) product.setTaxRate(dto.getTaxRate());
        if (dto.getWeight() != null) product.setWeight(dto.getWeight());
        if (dto.getWeightUnit() != null) product.setWeightUnit(dto.getWeightUnit());
        if (dto.getManufacturer() != null) product.setManufacturer(dto.getManufacturer());
        if (dto.getVendor() != null) product.setVendor(dto.getVendor());
        if (dto.getStatus() != null) product.setStatus(dto.getStatus());
        if (dto.getIsActive() != null) product.setIsActive(dto.getIsActive());
        if (dto.getImageUrl() != null) product.setImageUrl(dto.getImageUrl());
    }
}

