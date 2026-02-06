package com.mybuz.order.controller;

import com.mybuz.order.dto.OrderDTO;
import com.mybuz.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
//@CrossOrigin(origins = "*")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders(
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) UUID quoteId,
            @RequestParam(required = false) String status) {
        
        if (accountId != null) {
            return ResponseEntity.ok(orderService.findByAccountId(accountId));
        }
        
        if (quoteId != null) {
            return ResponseEntity.ok(orderService.findByQuoteId(quoteId));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(orderService.findByStatus(status));
        }
        
        return ResponseEntity.ok(orderService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable UUID id) {
        return orderService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderDTO orderDTO) {
        OrderDTO created = orderService.create(orderDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<OrderDTO> updateOrder(@PathVariable UUID id, 
                                             @Valid @RequestBody OrderDTO orderDTO) {
        return orderService.update(id, orderDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateStatus(@PathVariable UUID id, 
                                                @RequestParam String status) {
        return orderService.updateStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/{id}/payment-status")
    public ResponseEntity<OrderDTO> updatePaymentStatus(@PathVariable UUID id, 
                                                       @RequestParam String paymentStatus) {
        return orderService.updatePaymentStatus(id, paymentStatus)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/{id}/tracking")
    public ResponseEntity<OrderDTO> updateTrackingNumber(@PathVariable UUID id, 
                                                         @RequestParam String trackingNumber) {
        return orderService.updateTrackingNumber(id, trackingNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        if (orderService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

