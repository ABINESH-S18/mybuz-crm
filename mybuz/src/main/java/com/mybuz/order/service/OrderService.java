package com.mybuz.order.service;

import com.mybuz.order.dto.OrderDTO;
import com.mybuz.order.dto.OrderLineItemDTO;
import com.mybuz.order.model.Order;
import com.mybuz.order.model.OrderLineItem;
import com.mybuz.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    public List<OrderDTO> findAll() {
        return orderRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<OrderDTO> findById(UUID id) {
        return orderRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<OrderDTO> findByAccountId(UUID accountId) {
        return orderRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OrderDTO> findByQuoteId(UUID quoteId) {
        return orderRepository.findByQuoteIdAndDeletedAtIsNull(quoteId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OrderDTO> findByStatus(String status) {
        return orderRepository.findByStatusAndDeletedAtIsNull(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public OrderDTO create(OrderDTO orderDTO) {
        Order order = convertToEntity(orderDTO);
        calculateTotals(order);
        order = orderRepository.save(order);
        return convertToDTO(order);
    }
    
    public Optional<OrderDTO> update(UUID id, OrderDTO orderDTO) {
        return orderRepository.findByIdAndDeletedAtIsNull(id).map(order -> {
            updateEntityFromDTO(order, orderDTO);
            calculateTotals(order);
            order = orderRepository.save(order);
            return convertToDTO(order);
        });
    }
    
    public boolean delete(UUID id) {
        return orderRepository.findByIdAndDeletedAtIsNull(id).map(order -> {
            order.setDeletedAt(LocalDateTime.now());
            orderRepository.save(order);
            return true;
        }).orElse(false);
    }
    
    public Optional<OrderDTO> updateStatus(UUID id, String status) {
        return orderRepository.findByIdAndDeletedAtIsNull(id).map(order -> {
            order.setStatus(status);
            if ("Delivered".equals(status)) {
                order.setActualDeliveryDate(LocalDate.now());
            }
            order = orderRepository.save(order);
            return convertToDTO(order);
        });
    }
    
    public Optional<OrderDTO> updatePaymentStatus(UUID id, String paymentStatus) {
        return orderRepository.findByIdAndDeletedAtIsNull(id).map(order -> {
            order.setPaymentStatus(paymentStatus);
            order = orderRepository.save(order);
            return convertToDTO(order);
        });
    }
    
    public Optional<OrderDTO> updateTrackingNumber(UUID id, String trackingNumber) {
        return orderRepository.findByIdAndDeletedAtIsNull(id).map(order -> {
            order.setTrackingNumber(trackingNumber);
            order = orderRepository.save(order);
            return convertToDTO(order);
        });
    }
    
    private void calculateTotals(Order order) {
        if (order.getLineItems() != null && !order.getLineItems().isEmpty()) {
            BigDecimal subtotal = order.getLineItems().stream()
                    .map(item -> {
                        BigDecimal itemSubtotal = item.getUnitPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity()));
                        if (item.getDiscountAmount() != null) {
                            itemSubtotal = itemSubtotal.subtract(item.getDiscountAmount());
                        } else if (item.getDiscountPercent() != null) {
                            BigDecimal discount = itemSubtotal.multiply(
                                    item.getDiscountPercent().divide(BigDecimal.valueOf(100)));
                            itemSubtotal = itemSubtotal.subtract(discount);
                        }
                        return itemSubtotal;
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            order.setSubtotal(subtotal);
            
            BigDecimal taxAmount = order.getLineItems().stream()
                    .map(item -> item.getTaxAmount() != null ? item.getTaxAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            order.setTaxAmount(taxAmount);
            
            BigDecimal shippingAmount = order.getShippingAmount() != null 
                    ? order.getShippingAmount() : BigDecimal.ZERO;
            
            BigDecimal discountAmount = order.getDiscountAmount() != null 
                    ? order.getDiscountAmount() : BigDecimal.ZERO;
            
            BigDecimal total = subtotal.add(taxAmount).add(shippingAmount).subtract(discountAmount);
            order.setTotalAmount(total);
        }
    }
    
    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId().toString());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setSubject(order.getSubject());
        dto.setDescription(order.getDescription());
        dto.setStatus(order.getStatus());
        dto.setOrderDate(order.getOrderDate());
        dto.setExpectedDeliveryDate(order.getExpectedDeliveryDate());
        dto.setActualDeliveryDate(order.getActualDeliveryDate());
        dto.setSubtotal(order.getSubtotal());
        dto.setTaxAmount(order.getTaxAmount());
        dto.setShippingAmount(order.getShippingAmount());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setDiscountPercent(order.getDiscountPercent());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCurrencyId(order.getCurrencyId() != null ? order.getCurrencyId().toString() : null);
        dto.setPaymentStatus(order.getPaymentStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setShippingMethod(order.getShippingMethod());
        dto.setTrackingNumber(order.getTrackingNumber());
        dto.setTerms(order.getTerms());
        dto.setBillingAddress(order.getBillingAddress());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setAccountId(order.getAccountId() != null ? order.getAccountId().toString() : null);
        dto.setContactId(order.getContactId() != null ? order.getContactId().toString() : null);
        dto.setOpportunityId(order.getOpportunityId() != null ? order.getOpportunityId().toString() : null);
        dto.setQuoteId(order.getQuoteId() != null ? order.getQuoteId().toString() : null);
        dto.setAssignedUserId(order.getAssignedUserId() != null ? order.getAssignedUserId().toString() : null);
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        
        if (order.getLineItems() != null) {
            dto.setLineItems(order.getLineItems().stream()
                    .map(this::convertLineItemToDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private OrderLineItemDTO convertLineItemToDTO(OrderLineItem item) {
        OrderLineItemDTO dto = new OrderLineItemDTO();
        dto.setId(item.getId().toString());
        dto.setProductId(item.getProductId() != null ? item.getProductId().toString() : null);
        dto.setProductName(item.getProductName());
        dto.setProductSku(item.getProductSku());
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setDiscountPercent(item.getDiscountPercent());
        dto.setTaxAmount(item.getTaxAmount());
        dto.setLineTotal(item.getLineTotal());
        dto.setSequenceNumber(item.getSequenceNumber());
        return dto;
    }
    
    private Order convertToEntity(OrderDTO dto) {
        Order order = new Order();
        updateEntityFromDTO(order, dto);
        return order;
    }
    
    private void updateEntityFromDTO(Order order, OrderDTO dto) {
        if (dto.getSubject() != null) order.setSubject(dto.getSubject());
        if (dto.getDescription() != null) order.setDescription(dto.getDescription());
        if (dto.getStatus() != null) order.setStatus(dto.getStatus());
        if (dto.getOrderDate() != null) order.setOrderDate(dto.getOrderDate());
        if (dto.getExpectedDeliveryDate() != null) order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        if (dto.getActualDeliveryDate() != null) order.setActualDeliveryDate(dto.getActualDeliveryDate());
        if (dto.getShippingAmount() != null) order.setShippingAmount(dto.getShippingAmount());
        if (dto.getDiscountAmount() != null) order.setDiscountAmount(dto.getDiscountAmount());
        if (dto.getDiscountPercent() != null) order.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getCurrencyId() != null) order.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getPaymentStatus() != null) order.setPaymentStatus(dto.getPaymentStatus());
        if (dto.getPaymentMethod() != null) order.setPaymentMethod(dto.getPaymentMethod());
        if (dto.getShippingMethod() != null) order.setShippingMethod(dto.getShippingMethod());
        if (dto.getTrackingNumber() != null) order.setTrackingNumber(dto.getTrackingNumber());
        if (dto.getTerms() != null) order.setTerms(dto.getTerms());
        if (dto.getBillingAddress() != null) order.setBillingAddress(dto.getBillingAddress());
        if (dto.getShippingAddress() != null) order.setShippingAddress(dto.getShippingAddress());
        if (dto.getAccountId() != null) order.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null) order.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getOpportunityId() != null) order.setOpportunityId(UUID.fromString(dto.getOpportunityId()));
        if (dto.getQuoteId() != null) order.setQuoteId(UUID.fromString(dto.getQuoteId()));
        if (dto.getAssignedUserId() != null) order.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
        
        if (dto.getLineItems() != null) {
            if (order.getLineItems() == null) {
                order.setLineItems(new ArrayList<>());
            } else {
                order.getLineItems().clear();
            }
            for (OrderLineItemDTO itemDTO : dto.getLineItems()) {
                OrderLineItem item = new OrderLineItem();
                item.setOrder(order);
                if (itemDTO.getProductId() != null) item.setProductId(UUID.fromString(itemDTO.getProductId()));
                item.setProductName(itemDTO.getProductName());
                item.setProductSku(itemDTO.getProductSku());
                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.setDiscountAmount(itemDTO.getDiscountAmount());
                item.setDiscountPercent(itemDTO.getDiscountPercent());
                item.setTaxAmount(itemDTO.getTaxAmount());
                item.setSequenceNumber(itemDTO.getSequenceNumber());
                order.getLineItems().add(item);
            }
        }
    }
}

