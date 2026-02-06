package com.mybuz.quotetocash.service;

import com.mybuz.quotetocash.dto.ConvertOrderToInvoiceRequest;
import com.mybuz.quotetocash.dto.ConvertQuoteToOrderRequest;
import com.mybuz.quotetocash.dto.ConversionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class QuoteToCashService {
    
    @Autowired
    private WebClient.Builder webClientBuilder;
    
    @Value("${services.quote.url:http://quote-service:8007}")
    private String quoteServiceUrl;
    
    @Value("${services.order.url:http://order-service:8006}")
    private String orderServiceUrl;
    
    @Value("${services.invoice.url:http://invoice-service:8008}")
    private String invoiceServiceUrl;
    
    private WebClient getWebClient(String baseUrl) {
        return webClientBuilder.baseUrl(baseUrl).build();
    }
    
    public ConversionResponse convertQuoteToOrder(ConvertQuoteToOrderRequest request) {
        try {
            // Fetch quote from quote service
            Map<String, Object> quote = getWebClient(quoteServiceUrl)
                    .get()
                    .uri("/api/quotes/{id}", request.getQuoteId())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (quote == null) {
                return new ConversionResponse(
                    request.getQuoteId(),
                    null,
                    "Quote",
                    "Order",
                    "Failed",
                    "Quote not found"
                );
            }
            
            // Check if quote is in valid status for conversion
            String quoteStatus = (String) quote.get("status");
            if (!"Accepted".equals(quoteStatus) && !"Approved".equals(quoteStatus)) {
                return new ConversionResponse(
                    request.getQuoteId(),
                    null,
                    "Quote",
                    "Order",
                    "Failed",
                    "Quote must be Accepted or Approved to convert to Order. Current status: " + quoteStatus
                );
            }
            
            // Create order from quote
            Map<String, Object> orderData = new HashMap<>();
            orderData.put("subject", quote.get("subject"));
            orderData.put("description", quote.get("description"));
            orderData.put("status", "Pending");
            orderData.put("orderDate", LocalDate.now().toString());
            orderData.put("subtotal", quote.get("subtotal"));
            orderData.put("taxAmount", quote.get("taxAmount"));
            orderData.put("discountAmount", quote.get("discountAmount"));
            orderData.put("discountPercent", quote.get("discountPercent"));
            orderData.put("totalAmount", quote.get("totalAmount"));
            orderData.put("currencyId", quote.get("currencyId"));
            orderData.put("billingAddress", quote.get("billingAddress"));
            orderData.put("shippingAddress", quote.get("shippingAddress"));
            orderData.put("accountId", quote.get("accountId"));
            orderData.put("contactId", quote.get("contactId"));
            orderData.put("opportunityId", quote.get("opportunityId"));
            orderData.put("quoteId", quote.get("id"));
            orderData.put("assignedUserId", quote.get("assignedUserId"));
            
            if (request.getShippingMethod() != null) {
                orderData.put("shippingMethod", request.getShippingMethod());
            }
            if (request.getPaymentMethod() != null) {
                orderData.put("paymentMethod", request.getPaymentMethod());
            }
            if (request.getTerms() != null) {
                orderData.put("terms", request.getTerms());
            } else if (quote.get("terms") != null) {
                orderData.put("terms", quote.get("terms"));
            }
            
            // Copy line items if requested
            if (Boolean.TRUE.equals(request.getCopyLineItems()) && quote.get("lineItems") != null) {
                orderData.put("lineItems", quote.get("lineItems"));
            }
            
            // Create order via order service
            Map<String, Object> createdOrder = getWebClient(orderServiceUrl)
                    .post()
                    .uri("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(orderData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (createdOrder == null || createdOrder.get("id") == null) {
                return new ConversionResponse(
                    request.getQuoteId(),
                    null,
                    "Quote",
                    "Order",
                    "Failed",
                    "Failed to create order"
                );
            }
            
            // Update quote status to "Converted"
            getWebClient(quoteServiceUrl)
                    .patch()
                    .uri("/api/quotes/{id}/status?status=Converted", request.getQuoteId())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            
            UUID orderId = UUID.fromString((String) createdOrder.get("id"));
            
            return new ConversionResponse(
                request.getQuoteId(),
                orderId,
                "Quote",
                "Order",
                "Success",
                "Quote successfully converted to Order"
            );
            
        } catch (Exception e) {
            return new ConversionResponse(
                request.getQuoteId(),
                null,
                "Quote",
                "Order",
                "Failed",
                "Error converting quote to order: " + e.getMessage()
            );
        }
    }
    
    public ConversionResponse convertOrderToInvoice(ConvertOrderToInvoiceRequest request) {
        try {
            // Fetch order from order service
            Map<String, Object> order = getWebClient(orderServiceUrl)
                    .get()
                    .uri("/api/orders/{id}", request.getOrderId())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (order == null) {
                return new ConversionResponse(
                    request.getOrderId(),
                    null,
                    "Order",
                    "Invoice",
                    "Failed",
                    "Order not found"
                );
            }
            
            // Check if order is in valid status for conversion
            String orderStatus = (String) order.get("status");
            if (!"Processing".equals(orderStatus) && !"Shipped".equals(orderStatus) && !"Delivered".equals(orderStatus)) {
                return new ConversionResponse(
                    request.getOrderId(),
                    null,
                    "Order",
                    "Invoice",
                    "Failed",
                    "Order must be Processing, Shipped, or Delivered to convert to Invoice. Current status: " + orderStatus
                );
            }
            
            // Create invoice from order
            Map<String, Object> invoiceData = new HashMap<>();
            invoiceData.put("subject", order.get("subject"));
            invoiceData.put("description", order.get("description"));
            invoiceData.put("status", "Draft");
            invoiceData.put("invoiceDate", request.getInvoiceDate() != null 
                    ? request.getInvoiceDate().toString() 
                    : LocalDate.now().toString());
            
            // Calculate due date
            LocalDate dueDate = request.getDueDate();
            if (dueDate == null && request.getPaymentTerms() != null) {
                LocalDate invoiceDate = request.getInvoiceDate() != null 
                        ? request.getInvoiceDate() 
                        : LocalDate.now();
                dueDate = invoiceDate.plusDays(request.getPaymentTerms());
            } else if (dueDate == null) {
                LocalDate invoiceDate = request.getInvoiceDate() != null 
                        ? request.getInvoiceDate() 
                        : LocalDate.now();
                dueDate = invoiceDate.plusDays(30); // Default 30 days
            }
            invoiceData.put("dueDate", dueDate.toString());
            
            invoiceData.put("subtotal", order.get("subtotal"));
            invoiceData.put("taxAmount", order.get("taxAmount"));
            invoiceData.put("discountAmount", order.get("discountAmount"));
            invoiceData.put("discountPercent", order.get("discountPercent"));
            invoiceData.put("totalAmount", order.get("totalAmount"));
            invoiceData.put("currencyId", order.get("currencyId"));
            invoiceData.put("billingAddress", order.get("billingAddress"));
            invoiceData.put("shippingAddress", order.get("shippingAddress"));
            invoiceData.put("accountId", order.get("accountId"));
            invoiceData.put("contactId", order.get("contactId"));
            invoiceData.put("opportunityId", order.get("opportunityId"));
            invoiceData.put("quoteId", order.get("quoteId"));
            invoiceData.put("assignedUserId", order.get("assignedUserId"));
            
            if (request.getTerms() != null) {
                invoiceData.put("terms", request.getTerms());
            } else if (order.get("terms") != null) {
                invoiceData.put("terms", order.get("terms"));
            }
            
            // Copy line items if requested
            if (Boolean.TRUE.equals(request.getCopyLineItems()) && order.get("lineItems") != null) {
                invoiceData.put("lineItems", order.get("lineItems"));
            }
            
            // Create invoice via invoice service
            Map<String, Object> createdInvoice = getWebClient(invoiceServiceUrl)
                    .post()
                    .uri("/api/invoices")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(invoiceData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (createdInvoice == null || createdInvoice.get("id") == null) {
                return new ConversionResponse(
                    request.getOrderId(),
                    null,
                    "Order",
                    "Invoice",
                    "Failed",
                    "Failed to create invoice"
                );
            }
            
            UUID invoiceId = UUID.fromString((String) createdInvoice.get("id"));
            
            return new ConversionResponse(
                request.getOrderId(),
                invoiceId,
                "Order",
                "Invoice",
                "Success",
                "Order successfully converted to Invoice"
            );
            
        } catch (Exception e) {
            return new ConversionResponse(
                request.getOrderId(),
                null,
                "Order",
                "Invoice",
                "Failed",
                "Error converting order to invoice: " + e.getMessage()
            );
        }
    }
    
    public ConversionResponse convertQuoteToInvoice(UUID quoteId, ConvertOrderToInvoiceRequest invoiceRequest) {
        // First convert quote to order
        ConvertQuoteToOrderRequest orderRequest = new ConvertQuoteToOrderRequest();
        orderRequest.setQuoteId(quoteId);
        
        ConversionResponse orderResponse = convertQuoteToOrder(orderRequest);
        
        if (!"Success".equals(orderResponse.getStatus())) {
            return new ConversionResponse(
                quoteId,
                null,
                "Quote",
                "Invoice",
                "Failed",
                "Failed to convert quote to order: " + orderResponse.getMessage()
            );
        }
        
        // Then convert order to invoice
        invoiceRequest.setOrderId(orderResponse.getTargetId());
        ConversionResponse invoiceResponse = convertOrderToInvoice(invoiceRequest);
        
        if (!"Success".equals(invoiceResponse.getStatus())) {
            return new ConversionResponse(
                quoteId,
                null,
                "Quote",
                "Invoice",
                "Failed",
                "Failed to convert order to invoice: " + invoiceResponse.getMessage()
            );
        }
        
        return new ConversionResponse(
            quoteId,
            invoiceResponse.getTargetId(),
            "Quote",
            "Invoice",
            "Success",
            "Quote successfully converted to Invoice via Order"
        );
    }
}

