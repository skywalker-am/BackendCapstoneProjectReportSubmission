package com.example.paymentservice.services;

import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service("razorpay")
public class RazorpayPaymentGateway implements PaymentService{
    private RazorpayClient razorpayClient;

    public RazorpayPaymentGateway(RazorpayClient razorpayClient) {
        this.razorpayClient = razorpayClient;
    }

    @Override
    public String generatePaymentLink(Long orderId) throws RazorpayException {
        // Logic to generate a payment link using Razorpay API
        // Will I need to make a call to order details?
        // We will learn this in authentication module after machine coding is done(LLD-4)
        // hrough rest template we can make a call to order service

        // Create a JSON object for the payment link request
        JSONObject paymentLinkRequest = new JSONObject();
        paymentLinkRequest.put("amount",1000); // 10 Rs.
        paymentLinkRequest.put("currency","INR");
        //paymentLinkRequest.put("accept_partial",true);
        //paymentLinkRequest.put("first_min_partial_amount",100);
        paymentLinkRequest.put("expire_by", System.currentTimeMillis() + 10); //epoch
        paymentLinkRequest.put("reference_id", orderId.toString());
        paymentLinkRequest.put("description","Payment for excited batch discussion");

        // Add customer details
        JSONObject customer = new JSONObject();
        customer.put("name","Abhishek Mishra");
        customer.put("contact","=918932029993");
        customer.put("email","mishra100abhi@gmail.com");
        paymentLinkRequest.put("customer",customer);

        // Add notification details
        JSONObject notify = new JSONObject();
        notify.put("sms",true);
        notify.put("email",true);
        paymentLinkRequest.put("notify",notify);

        paymentLinkRequest.put("reminder_enable",true);

        // Add notes details
        JSONObject notes = new JSONObject();
        notes.put("policy_name","Jeevan Bima");
        paymentLinkRequest.put("notes",notes);

        // Add callback details
        paymentLinkRequest.put("callback_url","https://google.com");
        paymentLinkRequest.put("callback_method","get");

        // Create the payment link using paymentLinkRequest
        PaymentLink payment = razorpayClient.paymentLink.create(paymentLinkRequest);

        // Return the payment link URL
        return payment.toString();



    }

    // Other payment-related methods can be implemented here

}
