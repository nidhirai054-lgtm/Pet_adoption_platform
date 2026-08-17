package com.petadoption.billing.service;

import com.petadoption.billing.dto.PaymentRequest;
import com.petadoption.billing.dto.PaymentResponse;
import com.petadoption.billing.model.Payment;
import com.petadoption.billing.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    public PaymentResponse createPayment(PaymentRequest request) {
        Payment payment = new Payment(
            request.getAdoptionId(),
            request.getUserId(),
            request.getAmount(),
            request.getDescription()
        );
        
        // Generate transaction ID
        payment.setTransactionId("TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        // Set payment method if provided
        if (request.getMethod() != null) {
            try {
                payment.setMethod(Payment.PaymentMethod.valueOf(request.getMethod().toUpperCase()));
            } catch (IllegalArgumentException e) {
                payment.setMethod(Payment.PaymentMethod.RAZORPAY);
            }
        }
        
        Payment savedPayment = paymentRepository.save(payment);
        return convertToResponse(savedPayment);
    }
    
    public PaymentResponse updatePaymentStatus(Long paymentId, String status, String razorpayPaymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        try {
            payment.setStatus(Payment.PaymentStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid payment status: " + status);
        }
        
        if (razorpayPaymentId != null) {
            payment.setRazorpayPaymentId(razorpayPaymentId);
        }
        
        Payment updatedPayment = paymentRepository.save(payment);
        return convertToResponse(updatedPayment);
    }
    
    public List<PaymentResponse> getPaymentsByUser(Long userId) {
        return paymentRepository.findByUserId(userId)
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public List<PaymentResponse> getPaymentsByAdoption(Long adoptionId) {
        return paymentRepository.findByAdoptionId(adoptionId)
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        return convertToResponse(payment);
    }
    
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    private PaymentResponse convertToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setAdoptionId(payment.getAdoptionId());
        response.setUserId(payment.getUserId());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setStatus(payment.getStatus().toString());
        response.setMethod(payment.getMethod() != null ? payment.getMethod().toString() : null);
        response.setTransactionId(payment.getTransactionId());
        response.setDescription(payment.getDescription());
        response.setCreatedAt(payment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return response;
    }
}