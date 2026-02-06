package com.mybuz.pricebook.service;

import com.mybuz.pricebook.dto.PriceBookDTO;
import com.mybuz.pricebook.dto.PriceBookEntryDTO;
import com.mybuz.pricebook.dto.ProductPriceRequest;
import com.mybuz.pricebook.model.PriceBook;
import com.mybuz.pricebook.model.PriceBookEntry;
import com.mybuz.pricebook.repository.PriceBookEntryRepository;
import com.mybuz.pricebook.repository.PriceBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PriceBookService {
    
    @Autowired
    private PriceBookRepository priceBookRepository;
    
    @Autowired
    private PriceBookEntryRepository priceBookEntryRepository;
    
    public List<PriceBookDTO> findAll() {
        return priceBookRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<PriceBookDTO> findById(UUID id) {
        return priceBookRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<PriceBookDTO> findByStatus(String status) {
        return priceBookRepository.findByStatusAndDeletedAtIsNull(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<PriceBookDTO> findDefault() {
        return priceBookRepository.findByIsDefaultTrueAndDeletedAtIsNull()
                .map(this::convertToDTO);
    }
    
    public List<PriceBookDTO> findByAccount(UUID accountId) {
        return priceBookRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PriceBookDTO> findActivePriceBooks() {
        return priceBookRepository.findActivePriceBooks(LocalDate.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PriceBookDTO create(PriceBookDTO priceBookDTO) {
        PriceBook priceBook = convertToEntity(priceBookDTO);
        
        // If setting as default, unset other defaults
        if (Boolean.TRUE.equals(priceBook.getIsDefault())) {
            priceBookRepository.findByIsDefaultTrueAndDeletedAtIsNull()
                    .ifPresent(pb -> {
                        pb.setIsDefault(false);
                        priceBookRepository.save(pb);
                    });
        }
        
        priceBook = priceBookRepository.save(priceBook);
        return convertToDTO(priceBook);
    }
    
    public Optional<PriceBookDTO> update(UUID id, PriceBookDTO priceBookDTO) {
        return priceBookRepository.findByIdAndDeletedAtIsNull(id).map(priceBook -> {
            updateEntityFromDTO(priceBook, priceBookDTO);
            
            // If setting as default, unset other defaults
            if (Boolean.TRUE.equals(priceBook.getIsDefault())) {
                priceBookRepository.findByIsDefaultTrueAndDeletedAtIsNull()
                        .ifPresent(pb -> {
                            if (!pb.getId().equals(priceBook.getId())) {
                                pb.setIsDefault(false);
                                priceBookRepository.save(pb);
                            }
                        });
            }
            
             priceBookRepository.save(priceBook);
            return convertToDTO(priceBook);
        });
    }
    
    public boolean delete(UUID id) {
        return priceBookRepository.findByIdAndDeletedAtIsNull(id).map(priceBook -> {
            priceBook.setDeletedAt(LocalDateTime.now());
            priceBookRepository.save(priceBook);
            return true;
        }).orElse(false);
    }
    
    public Optional<PriceBookEntryDTO> getProductPrice(ProductPriceRequest request) {
        LocalDate today = LocalDate.now();
        UUID priceBookId = request.getPriceBookId();
        
        // Determine which price book to use
        if (priceBookId == null) {
            // Try account-specific first
            if (request.getAccountId() != null) {
                List<PriceBook> accountPriceBooks = priceBookRepository
                        .findActivePriceBooksByAccount(request.getAccountId(), today);
                if (!accountPriceBooks.isEmpty()) {
                    priceBookId = accountPriceBooks.get(0).getId();
                }
            }
            
            // Try territory-specific
            if (priceBookId == null && request.getTerritoryId() != null) {
                List<PriceBook> territoryPriceBooks = priceBookRepository
                        .findActivePriceBooksByTerritory(request.getTerritoryId(), today);
                if (!territoryPriceBooks.isEmpty()) {
                    priceBookId = territoryPriceBooks.get(0).getId();
                }
            }
            
            // Use default if still not found
            if (priceBookId == null) {
                Optional<PriceBook> defaultPriceBook = priceBookRepository
                        .findByIsDefaultTrueAndDeletedAtIsNull();
                if (defaultPriceBook.isPresent()) {
                    priceBookId = defaultPriceBook.get().getId();
                }
            }
        }
        
        if (priceBookId == null) {
            return Optional.empty();
        }
        
        // Find price entry
        Optional<PriceBookEntry> entry = priceBookEntryRepository.findProductPriceForQuantity(
                request.getProductId(),
                priceBookId,
                request.getQuantity(),
                today);
        
        return entry.map(this::convertEntryToDTO);
    }
    
    public List<PriceBookEntryDTO> getPriceBookEntries(UUID priceBookId) {
        return priceBookEntryRepository.findActiveEntriesByPriceBook(priceBookId, LocalDate.now()).stream()
                .map(this::convertEntryToDTO)
                .collect(Collectors.toList());
    }
    
    public PriceBookEntryDTO addEntry(UUID priceBookId, PriceBookEntryDTO entryDTO) {
        PriceBook priceBook = priceBookRepository.findByIdAndDeletedAtIsNull(priceBookId)
                .orElseThrow(() -> new RuntimeException("Price book not found"));
        
        PriceBookEntry entry = convertEntryToEntity(entryDTO);
        entry.setPriceBook(priceBook);
        
        if (entry.getPriceBook().getEntries() == null) {
            entry.getPriceBook().setEntries(new ArrayList<>());
        }
        
        entry = priceBookEntryRepository.save(entry);
        return convertEntryToDTO(entry);
    }
    
    public Optional<PriceBookEntryDTO> updateEntry(UUID entryId, PriceBookEntryDTO entryDTO) {
        return priceBookEntryRepository.findById(entryId).map(entry -> {
            updateEntryFromDTO(entry, entryDTO);
            entry = priceBookEntryRepository.save(entry);
            return convertEntryToDTO(entry);
        });
    }
    
    public boolean deleteEntry(UUID entryId) {
        return priceBookEntryRepository.findById(entryId).map(entry -> {
            priceBookEntryRepository.delete(entry);
            return true;
        }).orElse(false);
    }
    
    private PriceBookDTO convertToDTO(PriceBook priceBook) {
        PriceBookDTO dto = new PriceBookDTO();
        dto.setId(priceBook.getId().toString());
        dto.setName(priceBook.getName());
        dto.setDescription(priceBook.getDescription());
        dto.setStatus(priceBook.getStatus());
        dto.setIsDefault(priceBook.getIsDefault());
        dto.setEffectiveDate(priceBook.getEffectiveDate());
        dto.setExpirationDate(priceBook.getExpirationDate());
        dto.setCurrencyId(priceBook.getCurrencyId() != null ? priceBook.getCurrencyId().toString() : null);
        dto.setAccountId(priceBook.getAccountId() != null ? priceBook.getAccountId().toString() : null);
        dto.setTerritoryId(priceBook.getTerritoryId() != null ? priceBook.getTerritoryId().toString() : null);
        dto.setAssignedUserId(priceBook.getAssignedUserId() != null ? priceBook.getAssignedUserId().toString() : null);
        dto.setCreatedAt(priceBook.getCreatedAt());
        dto.setUpdatedAt(priceBook.getUpdatedAt());
        
        if (priceBook.getEntries() != null) {
            dto.setEntries(priceBook.getEntries().stream()
                    .map(this::convertEntryToDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private PriceBook convertToEntity(PriceBookDTO dto) {
        PriceBook priceBook = new PriceBook();
        updateEntityFromDTO(priceBook, dto);
        return priceBook;
    }
    
    private void updateEntityFromDTO(PriceBook priceBook, PriceBookDTO dto) {
        if (dto.getName() != null) priceBook.setName(dto.getName());
        if (dto.getDescription() != null) priceBook.setDescription(dto.getDescription());
        if (dto.getStatus() != null) priceBook.setStatus(dto.getStatus());
        if (dto.getIsDefault() != null) priceBook.setIsDefault(dto.getIsDefault());
        if (dto.getEffectiveDate() != null) priceBook.setEffectiveDate(dto.getEffectiveDate());
        if (dto.getExpirationDate() != null) priceBook.setExpirationDate(dto.getExpirationDate());
        if (dto.getCurrencyId() != null) priceBook.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getAccountId() != null) priceBook.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getTerritoryId() != null) priceBook.setTerritoryId(UUID.fromString(dto.getTerritoryId()));
        if (dto.getAssignedUserId() != null) priceBook.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    private PriceBookEntryDTO convertEntryToDTO(PriceBookEntry entry) {
        PriceBookEntryDTO dto = new PriceBookEntryDTO();
        dto.setId(entry.getId().toString());
        dto.setProductId(entry.getProductId().toString());
        dto.setProductName(entry.getProductName());
        dto.setProductSku(entry.getProductSku());
        dto.setListPrice(entry.getListPrice());
        dto.setUnitPrice(entry.getUnitPrice());
        dto.setDiscountPercent(entry.getDiscountPercent());
        dto.setMinQuantity(entry.getMinQuantity());
        dto.setMaxQuantity(entry.getMaxQuantity());
        dto.setEffectiveDate(entry.getEffectiveDate());
        dto.setExpirationDate(entry.getExpirationDate());
        dto.setIsActive(entry.getIsActive());
        dto.setSequenceNumber(entry.getSequenceNumber());
        return dto;
    }
    
    private PriceBookEntry convertEntryToEntity(PriceBookEntryDTO dto) {
        PriceBookEntry entry = new PriceBookEntry();
        updateEntryFromDTO(entry, dto);
        return entry;
    }
    
    private void updateEntryFromDTO(PriceBookEntry entry, PriceBookEntryDTO dto) {
        if (dto.getProductId() != null) entry.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getProductName() != null) entry.setProductName(dto.getProductName());
        if (dto.getProductSku() != null) entry.setProductSku(dto.getProductSku());
        if (dto.getListPrice() != null) entry.setListPrice(dto.getListPrice());
        if (dto.getUnitPrice() != null) entry.setUnitPrice(dto.getUnitPrice());
        if (dto.getDiscountPercent() != null) entry.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getMinQuantity() != null) entry.setMinQuantity(dto.getMinQuantity());
        if (dto.getMaxQuantity() != null) entry.setMaxQuantity(dto.getMaxQuantity());
        if (dto.getEffectiveDate() != null) entry.setEffectiveDate(dto.getEffectiveDate());
        if (dto.getExpirationDate() != null) entry.setExpirationDate(dto.getExpirationDate());
        if (dto.getIsActive() != null) entry.setIsActive(dto.getIsActive());
        if (dto.getSequenceNumber() != null) entry.setSequenceNumber(dto.getSequenceNumber());
    }
}

