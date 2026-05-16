package com.example.paymentservice.controllers;

import com.example.paymentservice.dtos.GeneratePaymentLinkRequestDto;
import com.example.paymentservice.services.PaymentService;
import com.example.paymentservice.services.RazorpayPaymentGateway;
import com.example.paymentservice.services.StripePaymentGateway;
import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import lombok.Builder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private PaymentService paymentService;
    private RazorpayPaymentGateway razorpayPaymentGateway;
    private StripePaymentGateway stripePaymentGateway;


    // Constructor injection for services can be added here if needed
//    public PaymentController(@Qualifier("stripe") PaymentService paymentService) {
//        this.paymentService = paymentService;
//    }

    public PaymentController(RazorpayPaymentGateway razorpayPaymentGateway, StripePaymentGateway stripePaymentGateway) {
        this.razorpayPaymentGateway = razorpayPaymentGateway;
        this.stripePaymentGateway = stripePaymentGateway;
    }

    @PostMapping("/generate-link")
    public String generatePaymentLink(@RequestBody GeneratePaymentLinkRequestDto generatePaymentLinkRequestDto) throws RazorpayException, StripeException {
        // Logic to create a payment link
        if(generatePaymentLinkRequestDto.getPaymentGateway().equalsIgnoreCase("stripe")){
            paymentService = stripePaymentGateway;
        } else if(generatePaymentLinkRequestDto.getPaymentGateway().equalsIgnoreCase("razorpay")){
            paymentService = razorpayPaymentGateway;
        } else {
            throw new RuntimeException("Invalid payment gateway");
        }

        return paymentService.generatePaymentLink(generatePaymentLinkRequestDto.getOrderId());
    }

    @PostMapping("/webhook/razorpay")//PG will call this api on change of payment status
    public void handleWebHook(@RequestBody Object object){
        //here is where you decide what you want to do
        //you can go to razorpay dashboard and set these webhooks
    }
}
