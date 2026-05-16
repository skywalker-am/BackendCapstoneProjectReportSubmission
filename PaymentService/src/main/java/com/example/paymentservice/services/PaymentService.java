package com.example.paymentservice.services;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;

import java.util.ArrayList;
import java.util.List;

public interface PaymentService {
    String generatePaymentLink(Long orderId) throws RazorpayException, StripeException;
    // Other payment-related methods can be added here
}
