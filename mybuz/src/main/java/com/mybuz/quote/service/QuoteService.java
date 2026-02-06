package com.mybuz.quote.service;

import com.mybuz.quote.dto.QuoteDTO;
import com.mybuz.quote.dto.QuoteLineItemDTO;
import com.mybuz.quote.model.Quote;
import com.mybuz.quote.model.QuoteLineItem;
import com.mybuz.quote.repository.QuoteLineItemRepository;
import com.mybuz.quote.repository.QuoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuoteService {
    
    @Autowired
    private QuoteRepository quoteRepository;
    
    @Autowired
    private QuoteLineItemRepository lineItemRepository;
    
    public List<QuoteDTO> findAll() {
        return quoteRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<QuoteDTO> findById(UUID id) {
        return quoteRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public Optional<QuoteDTO> findByQuoteNumber(String quoteNumber) {
        return quoteRepository.findByQuoteNumberAndDeletedAtIsNull(quoteNumber)
                .map(this::convertToDTO);
    }
    
    public List<QuoteDTO> findByAccountId(UUID accountId) {
        return quoteRepository.findByAccountId(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<QuoteDTO> findByContactId(UUID contactId) {
        return quoteRepository.findByContactId(contactId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<QuoteDTO> findByOpportunityId(UUID opportunityId) {
        return quoteRepository.findByOpportunityId(opportunityId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<QuoteDTO> search(String searchTerm) {
        return quoteRepository.searchQuotes(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<QuoteDTO> findByStatus(String status) {
        return quoteRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public QuoteDTO create(QuoteDTO quoteDTO) {
        Quote quote = convertToEntity(quoteDTO);
     quoteRepository.save(quote);
        
        // Save line items
        if (quoteDTO.getLineItems() != null && !quoteDTO.getLineItems().isEmpty()) {
            List<QuoteLineItem> lineItems = quoteDTO.getLineItems().stream()
                    .map(dto -> convertLineItemToEntity(dto, quote.getId()))
                    .collect(Collectors.toList());
            lineItemRepository.saveAll(lineItems);
            calculateTotals(quote.getId());
        }
        
        return convertToDTO(quote);
    }
    
    public Optional<QuoteDTO> update(UUID id, QuoteDTO quoteDTO) {
        return quoteRepository.findByIdAndDeletedAtIsNull(id).map(quote -> {
            updateEntityFromDTO(quote, quoteDTO);
            quote = quoteRepository.save(quote);
            
            // Update line items
            if (quoteDTO.getLineItems() != null) {
                lineItemRepository.deleteByQuoteId(id);
                List<QuoteLineItem> lineItems = quoteDTO.getLineItems().stream()
                        .map(dto -> convertLineItemToEntity(dto, id))
                        .collect(Collectors.toList());
                lineItemRepository.saveAll(lineItems);
                calculateTotals(id);
            }
            
            quote = quoteRepository.findById(id).orElse(quote);
            return convertToDTO(quote);
        });
    }
    
    public boolean delete(UUID id) {
        return quoteRepository.findByIdAndDeletedAtIsNull(id).map(quote -> {
            quote.setDeletedAt(LocalDateTime.now());
            quoteRepository.save(quote);
            return true;
        }).orElse(false);
    }
    
    private void calculateTotals(UUID quoteId) {
        Optional<Quote> quoteOpt = quoteRepository.findById(quoteId);
        if (quoteOpt.isPresent()) {
            Quote quote = quoteOpt.get();
            List<QuoteLineItem> lineItems = lineItemRepository.findByQuoteId(quoteId);
            
            BigDecimal subtotal = lineItems.stream()
                    .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalDiscount = lineItems.stream()
                    .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalTax = lineItems.stream()
                    .map(item -> item.getTaxAmount() != null ? item.getTaxAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalAmount = lineItems.stream()
                    .map(QuoteLineItem::getLineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            quote.setSubtotal(subtotal);
            quote.setDiscountAmount(totalDiscount);
            quote.setTaxAmount(totalTax);
            quote.setTotalAmount(totalAmount);
            
            quoteRepository.save(quote);
        }
    }
    
    private QuoteDTO convertToDTO(Quote quote) {
        QuoteDTO dto = new QuoteDTO();
        dto.setId(quote.getId().toString());
        dto.setQuoteNumber(quote.getQuoteNumber());
        dto.setSubject(quote.getSubject());
        dto.setDescription(quote.getDescription());
        dto.setStatus(quote.getStatus());
        dto.setValidUntil(quote.getValidUntil());
        dto.setQuoteDate(quote.getQuoteDate());
        dto.setExpirationDate(quote.getExpirationDate());
        dto.setSubtotal(quote.getSubtotal());
        dto.setTaxAmount(quote.getTaxAmount());
        dto.setDiscountAmount(quote.getDiscountAmount());
        dto.setDiscountPercent(quote.getDiscountPercent());
        dto.setTotalAmount(quote.getTotalAmount());
        dto.setCurrencyId(quote.getCurrencyId() != null ? quote.getCurrencyId().toString() : null);
        dto.setTerms(quote.getTerms());
        dto.setBillingAddress(quote.getBillingAddress());
        dto.setShippingAddress(quote.getShippingAddress());
        dto.setAccountId(quote.getAccountId() != null ? quote.getAccountId().toString() : null);
        dto.setContactId(quote.getContactId() != null ? quote.getContactId().toString() : null);
        dto.setOpportunityId(quote.getOpportunityId() != null ? quote.getOpportunityId().toString() : null);
        dto.setAssignedUserId(quote.getAssignedUserId() != null ? quote.getAssignedUserId().toString() : null);
        
        // Load line items
        List<QuoteLineItemDTO> lineItems = lineItemRepository.findByQuoteIdOrderBySortOrder(quote.getId()).stream()
                .map(this::convertLineItemToDTO)
                .collect(Collectors.toList());
        dto.setLineItems(lineItems);
        
        dto.setCreatedAt(quote.getCreatedAt());
        dto.setUpdatedAt(quote.getUpdatedAt());
        return dto;
    }
    
    private Quote convertToEntity(QuoteDTO dto) {
        Quote quote = new Quote();
        updateEntityFromDTO(quote, dto);
        return quote;
    }
    
    private void updateEntityFromDTO(Quote quote, QuoteDTO dto) {
        if (dto.getSubject() != null) quote.setSubject(dto.getSubject());
        if (dto.getDescription() != null) quote.setDescription(dto.getDescription());
        if (dto.getStatus() != null) quote.setStatus(dto.getStatus());
        if (dto.getValidUntil() != null) quote.setValidUntil(dto.getValidUntil());
        if (dto.getQuoteDate() != null) quote.setQuoteDate(dto.getQuoteDate());
        if (dto.getExpirationDate() != null) quote.setExpirationDate(dto.getExpirationDate());
        if (dto.getDiscountPercent() != null) quote.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getCurrencyId() != null) quote.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getTerms() != null) quote.setTerms(dto.getTerms());
        if (dto.getBillingAddress() != null) quote.setBillingAddress(dto.getBillingAddress());
        if (dto.getShippingAddress() != null) quote.setShippingAddress(dto.getShippingAddress());
        if (dto.getAccountId() != null) quote.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null) quote.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getOpportunityId() != null) quote.setOpportunityId(UUID.fromString(dto.getOpportunityId()));
        if (dto.getAssignedUserId() != null) quote.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    private QuoteLineItemDTO convertLineItemToDTO(QuoteLineItem item) {
        QuoteLineItemDTO dto = new QuoteLineItemDTO();
        dto.setId(item.getId().toString());
        dto.setProductId(item.getProductId() != null ? item.getProductId().toString() : null);
        dto.setProductName(item.getProductName());
        dto.setProductCode(item.getProductCode());
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setDiscountPercent(item.getDiscountPercent());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setTaxRate(item.getTaxRate());
        dto.setTaxAmount(item.getTaxAmount());
        dto.setLineTotal(item.getLineTotal());
        dto.setSortOrder(item.getSortOrder());
        return dto;
    }
    
    private QuoteLineItem convertLineItemToEntity(QuoteLineItemDTO dto, UUID quoteId) {
        QuoteLineItem item = new QuoteLineItem();
        item.setQuoteId(quoteId);
        if (dto.getProductId() != null) item.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getProductName() != null) item.setProductName(dto.getProductName());
        if (dto.getProductCode() != null) item.setProductCode(dto.getProductCode());
        if (dto.getDescription() != null) item.setDescription(dto.getDescription());
        if (dto.getQuantity() != null) item.setQuantity(dto.getQuantity());
        if (dto.getUnitPrice() != null) item.setUnitPrice(dto.getUnitPrice());
        if (dto.getDiscountPercent() != null) item.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getDiscountAmount() != null) item.setDiscountAmount(dto.getDiscountAmount());
        if (dto.getTaxRate() != null) item.setTaxRate(dto.getTaxRate());
        if (dto.getTaxAmount() != null) item.setTaxAmount(dto.getTaxAmount());
        if (dto.getSortOrder() != null) item.setSortOrder(dto.getSortOrder());
        return item;
    }
}

