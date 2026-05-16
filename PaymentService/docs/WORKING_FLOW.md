# PaymentService — Working Flow Documentation

> 📖 This document details the complete working flow, sequence diagrams, and step-by-step execution paths.

---

## Table of Contents

1. [High-Level Flow](#high-level-flow)
2. [Detailed Sequence Diagrams](#detailed-sequence-diagrams)
3. [Payment Link Generation Flow](#payment-link-generation-flow)
4. [Webhook Handling Flow](#webhook-handling-flow)
5. [Error Handling Flow](#error-handling-flow)
6. [Data Transformation](#data-transformation)

---

## High-Level Flow

### System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                        CLIENT LAYER                         │
│  (Frontend / Mobile App / External Service)                 │
└────────────────────┬────────────────────────────────────────┘
                     │
                     │ HTTP Request
                     │ POST /payments/generate-link
                     │
                     ▼
            ┌─────────────────────┐
            │  PaymentService     │
            │  (Spring Boot App)  │
            └─────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
   Razorpay      Stripe      Webhook
   Gateway       Gateway     Handler
        │            │            │
        └────────────┼────────────┘
                     │
                     ▼
         ┌──────────────────────┐
         │ External Payment API │
         │ (Razorpay/Stripe)    │
         └──────────────────────┘
```

### Request/Response Cycle

```
Request Phase:
1. Client → POST to /payments/generate-link
2. PaymentService receives request
3. Select payment gateway
4. Call gateway SDK
5. External API processes request

Response Phase:
1. External API generates payment link
2. SDK returns link data
3. PaymentService wraps response
4. HTTP 200 response to client
5. Client displays payment link

Webhook Phase:
1. User completes/fails payment
2. External API sends webhook
3. PaymentService receives webhook
4. Updates internal state (optional)
5. Sends HTTP 200 confirmation
```

---

## Detailed Sequence Diagrams

### Sequence 1: Generate Payment Link (Happy Path)

```
Client                  PaymentController       PaymentService          Razorpay API
  │                            │                     │                      │
  │ POST /payments/generate-link                     │                      │
  ├────────────────────────────►                     │                      │
  │                            │                     │                      │
  │                   Deserialize JSON               │                      │
  │                   Extract request params         │                      │
  │                            │                     │                      │
  │                   Validate gateway type          │                      │
  │                   (razorpay / stripe)            │                      │
  │                            │                     │                      │
  │                   Set strategy:                  │                      │
  │                   PaymentService = RazorpayGW   │                      │
  │                            │                     │                      │
  │                            ├────generatePaymentLink(123)─►             │
  │                            │                     │                      │
  │                            │              Prepare SDK request          │
  │                            │              Create JSONObject            │
  │                            │                     │                      │
  │                            │              call razorpayClient.         │
  │                            │              paymentLink.create()          │
  │                            │                     │                      │
  │                            │                     ├─ HTTP POST ─────────►│
  │                            │                     │  /api/payment-links   │
  │                            │                     │                      │
  │                            │                     │◄─ HTTP 200 OK ──────┤
  │                            │                     │  {                   │
  │                            │                     │    "id": "plink_...",│
  │                            │                     │    "url": "https://..│
  │                            │                     │    "status": "created"
  │                            │                     │  }                   │
  │                            │                     │                      │
  │                            │              Parse response                │
  │                            │              Extract URL                   │
  │                            │              Return link URL              │
  │                            │◄────────────────────────────             │
  │                            │ "https://rzp.io/i/w2CEwbU"                │
  │                            │                     │                      │
  │              Create ResponseEntity                │                      │
  │              Status: 200 OK                       │                      │
  │              Body: URL                            │                      │
  │◄────────────────────────────                      │                      │
  │ HTTP 200 OK                 │                     │                      │
  │ {                           │                     │                      │
  │   "payment_link_url":       │                     │                      │
  │   "https://rzp.io/..."      │                     │                      │
  │ }                           │                     │                      │
  │                             │                     │                      │
```

### Sequence 2: Webhook Reception and Processing

```
Razorpay API          PaymentService         Payment Handler      OrderService
     │                      │                      │                    │
     │ Payment completed    │                      │                    │
     │ at Razorpay         │                      │                    │
     │                      │                      │                    │
     │ POST /payments/      │                      │                    │
     │      webhook/razorpay                       │                    │
     │ {                    │                      │                    │
     │   event: "payment...",                      │                    │
     │   payload: {...}     │                      │                    │
     │ }                    │                      │                    │
     ├─────────────────────►│                      │                    │
     │                      │                      │                    │
     │              Route to handler               │                    │
     │              @PostMapping(                  │                    │
     │                "/webhook/razorpay")        │                    │
     │                      │                      │                    │
     │                      ├─────────────────────►│                    │
     │                      │  handleWebhook(obj)  │                    │
     │                      │                      │                    │
     │                      │              Parse payload               │
     │                      │              Extract: order_id, status  │
     │                      │              amount, transaction_id      │
     │                      │                      │                    │
     │                      │              Verify webhook signature   │
     │                      │              (HMAC validation)           │
     │                      │                      │                    │
     │                      │                      ├───────────────────►│
     │                      │                      │ update(order_id,   │
     │                      │                      │  payment_status)   │
     │                      │                      │                    │
     │                      │                      │◄───────────────────┤
     │                      │              Confirmation               │
     │                      │◄─────────────────────┤                    │
     │                      │  Webhook processed    │                    │
     │                      │                       │                    │
     │ HTTP 200 OK          │                      │                    │
     │◄─────────────────────┤                      │                    │
     │ Webhook confirmed    │                      │                    │
     │                      │                      │                    │
```

### Sequence 3: Error Scenario - Invalid Gateway

```
Client                  PaymentController       PaymentService
  │                            │                     │
  │ POST /payments/generate-link                     │
  │ {                          │                     │
  │   orderId: 123,            │                     │
  │   paymentGateway: "paypal" │ ← Invalid!          │
  │ }                          │                     │
  ├────────────────────────────►                     │
  │                            │                     │
  │                   Deserialize & validate        │
  │                   Check if gateway is           │
  │                   "stripe" or "razorpay"        │
  │                            │                     │
  │                   ✗ Neither found!              │
  │                            │                     │
  │                   throw RuntimeException        │
  │                   ("Invalid payment gateway")   │
  │                            │                     │
  │              Create ErrorResponse               │
  │              Status: 400 Bad Request            │
  │              Body: Error message                │
  │◄────────────────────────────                    │
  │ HTTP 400 Bad Request       │                     │
  │ {                          │                     │
  │   "error": "Invalid        │                     │
  │   payment gateway"         │                     │
  │ }                          │                     │
  │                            │                     │
```

---

## Payment Link Generation Flow

### Step-by-Step Execution

```
1. USER INITIATES CHECKOUT
   └─ Clicks "Pay Now" button
   └─ Frontend prepares payment request
   └─ orderId: 12345, gateway: "razorpay"

2. HTTP REQUEST SENT
   └─ POST /payments/generate-link
   └─ Content-Type: application/json
   └─ Body: { "orderId": 12345, "paymentGateway": "razorpay" }

3. SPRING DISPATCHER SERVLET
   └─ Accepts HTTP request
   └─ Maps to PaymentController
   └─ Routes to @PostMapping("/generate-link")

4. REQUEST DESERIALIZATION
   └─ Jackson deserializes JSON to GeneratePaymentLinkRequestDto
   └─ paymentService field validates JSON structure

5. CONTROLLER LOGIC
   └─ Check gateway type:
      ├─ if "stripe" → paymentService = stripeGateway
      ├─ else if "razorpay" → paymentService = razorpayGateway
      └─ else throw RuntimeException

6. SERVICE EXECUTION
   └─ Call paymentService.generatePaymentLink(123)
   └─ RazorpayPaymentGateway.generatePaymentLink():
      ├─ Create JSONObject for API request
      ├─ Set orderId, currency, description
      ├─ Call razorpayClient.paymentLink.create(jsonObj)

7. EXTERNAL API CALL
   └─ RazorpayClient sends HTTP POST:
      ├─ URL: https://api.razorpay.com/v1/payment_links
      ├─ Headers: Authorization (Basic Auth with API key)
      ├─ Body: { orderId: 123, ... }

8. RAZORPAY RESPONSE
   └─ HTTP 200 OK with:
      ├─ Payment link ID: plink_FHrZiAubEzDdaq
      ├─ Payment URL: https://rzp.io/i/w2CEwbU
      ├─ Status: created
      ├─ Expiry: timestamp

9. RESPONSE PARSING
   └─ SDK extracts payment URL from response
   └─ Service returns URL string

10. CONTROLLER RESPONSE
    └─ Wrap in ResponseEntity
    └─ Status: HttpStatus.OK (200)
    └─ Body: JSON { "payment_link_url": "https://rzp.io/..." }

11. RESPONSE SERIALIZATION
    └─ Jackson serializes ResponseEntity to JSON
    └─ HTTP Content-Type: application/json

12. HTTP RESPONSE SENT
    └─ Status: 200 OK
    └─ Body: { "payment_link_url": "https://rzp.io/i/w2CEwbU" }

13. CLIENT RECEIVES RESPONSE
    └─ Frontend receives payment link URL
    └─ JavaScript redirects user to Razorpay hosted page

14. USER PAYS
    └─ User enters payment details on Razorpay page
    └─ Razorpay processes payment
    └─ Payment gateway calls configured webhooks

15. WEBHOOK RECEIVED (Async)
    └─ Razorpay sends POST to /payments/webhook/razorpay
    └─ Headers include webhook signature
    └─ Body includes payment status update
```

---

## Webhook Handling Flow

### Payment Status Update

```
PAYMENT GATEWAY EVENTS
├─ payment.authorized
├─ payment.failed
├─ payment.captured
└─ payment.refunded

WEBHOOK FLOW:
1. Payment status changes at Razorpay
2. Razorpay server triggers webhook

3. Sends HTTP POST to configured URL:
   ├─ POST http://your-domain.com/payments/webhook/razorpay
   ├─ Headers:
   │  ├─ X-Razorpay-Signature: verify(webhook_body, secret)
   │  └─ Content-Type: application/json
   └─ Body:
      ├─ event: "payment.authorized"
      └─ payload: { payment: { ... } }

4. PaymentService receives webhook
   ├─ PaymentController.handleWebhook() triggered
   ├─ @PostMapping("/webhook/razorpay")

5. Webhook Validation (Security)
   ├─ Retrieve X-Razorpay-Signature header
   ├─ Calculate HMAC-SHA256:
   │  └─ sign(webhook_body, api_secret)
   ├─ Compare calculated vs received signature
   └─ If mismatch → reject (return 403 Forbidden)

6. Process Payment Event
   ├─ Extract from payload:
   │  ├─ payment_id
   │  ├─ order_id
   │  ├─ amount
   │  └─ status
   └─ Determine action:
      ├─ if authorized → mark order as pending
      ├─ if captured → mark order as paid
      ├─ if failed → mark order as payment_failed
      └─ if refunded → mark order as refunded

7. Update Internal State (Optional)
   ├─ If database enabled:
   │  ├─ Insert/update payment_transaction table
   │  └─ Update order status
   └─ If message queue enabled:
      └─ Publish event to Kafka/RabbitMQ

8. Send HTTP 200 Response
   ├─ Confirmation to Razorpay
   ├─ Status: 200 OK
   └─ Body: { "status": "processed" }

9. Razorpay Acknowledges
   ├─ Stores webhook delivery confirmation
   └─ May retry if 403 received
```

---

## Error Handling Flow

### Exception Scenarios

#### Scenario 1: RazorpayException

```
Razorpay API returns error
    │
    ├─ Authentication failed
    ├─ Rate limit exceeded
    ├─ Invalid request format
    └─ Network timeout

RazorpayPaymentGateway catches exception
    │
    ├─ Log full exception stacktrace
    ├─ Extract error message
    └─ Re-throw or wrap exception

PaymentController catches exception
    │
    ├─ catch (RazorpayException e)
    ├─ Log error with correlation ID
    ├─ Create error response:
    │  ├─ Status: 502 Bad Gateway
    │  ├─ Error message: e.getMessage()
    │  └─ Timestamp: now()
    └─ Return to client

Client receives 502 response
    │
    └─ Displays error to user
       └─ "Payment service temporarily unavailable"
```

#### Scenario 2: StripeException

```
Similar to RazorpayException
    │
    ├─ Authentication error
    ├─ Network error
    ├─ Invalid parameters
    └─ Card declined

StripePaymentGateway catches
    │
    └─ throw StripeException

PaymentController catches
    │
    ├─ catch (StripeException e)
    ├─ Create error response
    └─ Return 502 error

Client receives response
    │
    └─ Display error: "Stripe payment failed"
```

#### Scenario 3: Invalid Input

```
Client sends invalid JSON
    │
    ├─ malformed JSON
    ├─ missing required fields
    └─ invalid data types

Spring Jackson deserializer
    │
    ├─ Parse JSON
    ├─ if invalid → throw HttpMessageNotReadableException
    └─ Return 400 Bad Request

Client receives 400 response
    │
    └─ Display error: "Invalid request format"
```

---

## Data Transformation

### Request DTO

```java
GeneratePaymentLinkRequestDto
├─ orderId: Long          (e.g., 12345)
└─ paymentGateway: String (e.g., "razorpay" or "stripe")
```

### Internal Representation

```
RazorpayPaymentGateway creates:
├─ JSONObject
│  ├─ orderId: 12345
│  ├─ amount: 50000 (in paise)
│  ├─ currency: "INR"
│  ├─ customer_notify: 1
│  └─ description: "Order #12345"

StripePaymentGateway creates:
├─ PaymentLinkCreateParams
│  ├─ lineItems[]:
│  │  ├─ price: "price_xxxxx"
│  │  └─ quantity: 1
│  └─ successUrl, cancelUrl
```

### Response Format

```
HTTP Response
├─ Status: 200 OK
├─ Content-Type: application/json
└─ Body:
   {
     "payment_link_id": "plink_FHrZiAubEzDdaq",
     "payment_link_url": "https://rzp.io/i/w2CEwbU",
     "order_id": 12345,
     "status": "created",
     "expiry": "2026-05-23T10:30:00Z"
   }
```

---

## Summary

| Phase | Component | Action |
|-------|-----------|--------|
| **Input** | Client | POST with orderId, gateway |
| **Routing** | Controller | Route to strategy |
| **Selection** | Controller | Choose gateway impl |
| **Execution** | Service | Call external API |
| **Response** | Service | Parse result |
| **Transformation** | Controller | Create HTTP response |
| **Output** | HTTP | 200 OK with link URL |
| **Async** | Webhook | Receive status updates |

---

*Last Updated: May 16, 2026*

