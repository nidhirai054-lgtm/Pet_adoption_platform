package com.petadoption.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PaymentRequest {
    @NotNull(message = "Adoption ID is required")
    private Long adoptionId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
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