package com.petadoption.adoption.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@FeignClient(name = "billing-service", fallback = BillingClientFallback.class)
public interface BillingClient {
    
    @PostMapping("/payments")
    PaymentResponse createPayment(@RequestBody PaymentRequest request);
    
    @GetMapping("/payments/adoption/{adoptionId}")
    List<PaymentResponse> getPaymentsByAdoption(@PathVariable Long adoptionId);
    
    @PutMapping("/payments/{id}/status")
    PaymentResponse updatePaymentStatus(@PathVariable Long id, @RequestBody Map<String, String> statusUpdate);
}

class PaymentRequest {
    private Long adoptionId;
    private Long userId;
    private BigDecimal amount;
    private String description;
    private String method;
    
    public PaymentRequest() {}
    
    public PaymentRequest(Long adoptionId, Long userId, BigDecimal amount, String description) {
        this.adoptionId = adoptionId;
        this.userId = userId;
        this.amount = amount;
        this.description = description;
    }
    
    // Getters and Setters
    public Long getAdoptionId() { return adoptionId; }
    public void setAdoptionId(Long adoptionId) { this.adoptionId = adoptionId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}

class PaymentResponse {
    private Long id;
    private Long adoptionId;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String method;
    private String transactionId;
    private String description;
    private String createdAt;
    
    public PaymentResponse() {}
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getAdoptionId() { return adoptionId; }
    public void setAdoptionId(Long adoptionId) { this.adoptionId = adoptionId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}