package com.petadoption.adoption.client;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class BillingClientFallback implements BillingClient {
    
    @Override
    public PaymentResponse createPayment(PaymentRequest request) {
        PaymentResponse fallbackResponse = new PaymentResponse();
        fallbackResponse.setId(-1L);
        fallbackResponse.setStatus("FAILED");
        fallbackResponse.setDescription("Billing service unavailable");
        return fallbackResponse;
    }
    
    @Override
    public List<PaymentResponse> getPaymentsByAdoption(Long adoptionId) {
        return Collections.emptyList();
    }
    
    @Override
    public PaymentResponse updatePaymentStatus(Long id, Map<String, String> statusUpdate) {
        PaymentResponse fallbackResponse = new PaymentResponse();
        fallbackResponse.setId(id);
        fallbackResponse.setStatus("FAILED");
        fallbackResponse.setDescription("Billing service unavailable");
        return fallbackResponse;
    }
}