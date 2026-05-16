# PaymentService — API Documentation

> 📖 Complete API reference with examples, request/response formats, and error handling.

---

## Table of Contents

1. [API Overview](#api-overview)
2. [Base Information](#base-information)
3. [Endpoints](#endpoints)
4. [Error Responses](#error-responses)
5. [Examples](#examples)
6. [Testing](#testing)

---

## API Overview

### Purpose
PaymentService provides RESTful APIs for generating payment links and handling payment webhooks across multiple payment gateways (Razorpay and Stripe).

### Key Features
- ✅ Multi-gateway support (Razorpay & Stripe)
- ✅ Simple JSON API
- ✅ Webhook integration
- ✅ Error handling with descriptive messages
- ✅ Environment-based configuration

---

## Base Information

### Base URL
```
http://localhost:8080
```

### Default Port
```
8080
```

### Content-Type
All requests and responses use:
```
Content-Type: application/json
```

### Authentication
Currently, no authentication is required. Future versions may include:
- API Keys
- OAuth 2.0
- JWT Tokens

---

## Endpoints

### 1. Generate Payment Link

**Endpoint:** `POST /payments/generate-link`

**Description:** Generate a payment link for an order using the specified payment gateway.

#### Request

**Method:** POST

**URL:** `/payments/generate-link`

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "orderId": 12345,
  "paymentGateway": "razorpay"
}
```

**Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `orderId` | Long | Yes | Unique order identifier |
| `paymentGateway` | String | Yes | Payment gateway: "razorpay" or "stripe" |

#### Response

**Status Code:** 200 OK

**Success Response (Razorpay):**
```json
{
  "payment_link_id": "plink_FHrZiAubEzDdaq",
  "payment_link_url": "https://rzp.io/i/w2CEwbU",
  "order_id": 12345,
  "status": "created",
  "expiry": "2026-05-23T10:30:00Z"
}
```

**Success Response (Stripe):**
```json
{
  "payment_link_id": "plink_1Iu7r1IiQ5Dk5EJ4",
  "payment_link_url": "https://buy.stripe.com/test_14g02B1234567",
  "order_id": 12345,
  "status": "created",
  "expiry": "2026-06-15T10:30:00Z"
}
```

#### Error Responses

**Status Code:** 400 Bad Request
```json
{
  "error": "Invalid payment gateway",
  "message": "Supported gateways: razorpay, stripe",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

**Status Code:** 502 Bad Gateway
```json
{
  "error": "Payment gateway error",
  "message": "Razorpay API returned: Authentication failed",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

**Status Code:** 500 Internal Server Error
```json
{
  "error": "Internal server error",
  "message": "An unexpected error occurred",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

---

### 2. Razorpay Webhook

**Endpoint:** `POST /payments/webhook/razorpay`

**Description:** Webhook endpoint for Razorpay to send payment status updates.

#### Request

**Method:** POST

**URL:** `/payments/webhook/razorpay`

**Headers:**
```
Content-Type: application/json
X-Razorpay-Signature: v2=<signature>
```

**Body (Payment Authorized):**
```json
{
  "event": "payment.authorized",
  "payload": {
    "payment": {
      "entity": {
        "id": "pay_1Iu7r1IiQ5Dk5EJ4",
        "entity": "payment",
        "amount": 50000,
        "currency": "INR",
        "status": "authorized",
        "method": "card",
        "description": "Order #12345",
        "amount_refunded": 0,
        "refund_status": null,
        "captured": false,
        "description": "Order #12345",
        "card_id": "card_xxxxx",
        "bank": null,
        "wallet": null,
        "vpa": null,
        "email": "customer@example.com",
        "contact": "+919876543210",
        "fee": null,
        "tax": null,
        "error_code": null,
        "error_description": null,
        "error_source": null,
        "error_reason": null,
        "error_step": null,
        "error_field": null,
        "acquirer_data": { "auth_code": "123456" },
        "notes": {},
        "fee": 1180,
        "tax": 180,
        "error_code": null,
        "error_description": null,
        "order_id": "order_1Iu7r0IiQ5Dk5EJ2",
        "invoice_id": null,
        "international": false,
        "recurring": false,
        "recurring_details": { "status": null, "failure_reason": null },
        "payout_type": null,
        "created_at": 1610865000
      }
    }
  }
}
```

**Body (Payment Captured):**
```json
{
  "event": "payment.captured",
  "payload": {
    "payment": {
      "entity": {
        "id": "pay_1Iu7r1IiQ5Dk5EJ4",
        "status": "captured",
        "amount": 50000,
        "order_id": "order_1Iu7r0IiQ5Dk5EJ2",
        "created_at": 1610865000
      }
    }
  }
}
```

**Body (Payment Failed):**
```json
{
  "event": "payment.failed",
  "payload": {
    "payment": {
      "entity": {
        "id": "pay_1Iu7r1IiQ5Dk5EJ4",
        "status": "failed",
        "error_code": "BAD_REQUEST_ERROR",
        "error_description": "Invalid Card",
        "order_id": "order_1Iu7r0IiQ5Dk5EJ2"
      }
    }
  }
}
```

#### Response

**Status Code:** 200 OK

```json
{
  "status": "processed",
  "message": "Webhook received and processed successfully",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

#### Error Responses

**Status Code:** 403 Forbidden (Invalid Signature)
```json
{
  "error": "Invalid webhook signature",
  "message": "Webhook signature verification failed",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

**Status Code:** 400 Bad Request (Invalid Payload)
```json
{
  "error": "Invalid webhook payload",
  "message": "Missing required fields in webhook payload",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

---

## Error Responses

### Common Error Codes

| Code | Status | Description |
|------|--------|-------------|
| 200 | OK | Request successful |
| 400 | Bad Request | Invalid input or malformed request |
| 403 | Forbidden | Webhook signature verification failed |
| 502 | Bad Gateway | External payment gateway error |
| 500 | Internal Server Error | Unexpected server error |

### Error Response Format

```json
{
  "error": "Error type",
  "message": "Detailed error message",
  "timestamp": "2026-05-16T10:30:00Z",
  "path": "/payments/generate-link",
  "status": 400
}
```

### Handling Errors

#### Example: Invalid Gateway
```json
POST /payments/generate-link
{
  "orderId": 12345,
  "paymentGateway": "paypal"
}

Response (400):
{
  "error": "Invalid payment gateway",
  "message": "Supported gateways: razorpay, stripe",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

#### Example: Gateway API Error
```json
POST /payments/generate-link
{
  "orderId": 12345,
  "paymentGateway": "razorpay"
}

Response (502):
{
  "error": "Payment gateway error",
  "message": "Razorpay API authentication failed",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

---

## Examples

### Example 1: Generate Payment Link (Razorpay)

**cURL Command:**
```bash
curl -X POST http://localhost:8080/payments/generate-link \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 12345,
    "paymentGateway": "razorpay"
  }'
```

**Response:**
```json
{
  "payment_link_id": "plink_FHrZiAubEzDdaq",
  "payment_link_url": "https://rzp.io/i/w2CEwbU",
  "order_id": 12345,
  "status": "created",
  "expiry": "2026-05-23T10:30:00Z"
}
```

**JavaScript Fetch:**
```javascript
fetch('http://localhost:8080/payments/generate-link', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    orderId: 12345,
    paymentGateway: 'razorpay'
  })
})
.then(response => response.json())
.then(data => {
  console.log('Payment Link:', data.payment_link_url);
  window.location.href = data.payment_link_url;
})
.catch(error => console.error('Error:', error));
```

---

### Example 2: Generate Payment Link (Stripe)

**cURL Command:**
```bash
curl -X POST http://localhost:8080/payments/generate-link \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 67890,
    "paymentGateway": "stripe"
  }'
```

**Response:**
```json
{
  "payment_link_id": "plink_1Iu7r1IiQ5Dk5EJ4",
  "payment_link_url": "https://buy.stripe.com/test_14g02B1234567",
  "order_id": 67890,
  "status": "created",
  "expiry": "2026-06-15T10:30:00Z"
}
```

---

### Example 3: Razorpay Webhook

**Webhook Received from Razorpay:**
```bash
POST /payments/webhook/razorpay HTTP/1.1
Host: your-domain.com
Content-Type: application/json
X-Razorpay-Signature: v2=<encrypted_signature>

{
  "event": "payment.authorized",
  "payload": {
    "payment": {
      "entity": {
        "id": "pay_1Iu7r1IiQ5Dk5EJ4",
        "status": "authorized",
        "amount": 50000,
        "order_id": "order_1Iu7r0IiQ5Dk5EJ2"
      }
    }
  }
}
```

**Webhook Processing Code:**
```java
@PostMapping("/webhook/razorpay")
public ResponseEntity<?> handleWebhook(@RequestBody WebhookPayload payload,
                                       @RequestHeader("X-Razorpay-Signature") String signature) {
    // Verify signature
    if (!verifySignature(payload, signature)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid signature");
    }
    
    // Extract event
    String event = payload.getEvent();
    
    // Handle different payment events
    switch (event) {
        case "payment.authorized":
            handlePaymentAuthorized(payload);
            break;
        case "payment.captured":
            handlePaymentCaptured(payload);
            break;
        case "payment.failed":
            handlePaymentFailed(payload);
            break;
    }
    
    return ResponseEntity.ok("Webhook processed");
}
```

---

### Example 4: Error Handling

**Invalid Gateway:**
```bash
curl -X POST http://localhost:8080/payments/generate-link \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 12345,
    "paymentGateway": "paypal"
  }'
```

**Response (400):**
```json
{
  "error": "Invalid payment gateway",
  "message": "Supported gateways: razorpay, stripe",
  "timestamp": "2026-05-16T10:30:00Z"
}
```

---

## Testing

### Unit Testing with MockMvc

```java
@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private RazorpayPaymentGateway razorpayGateway;
    
    @Test
    public void testGeneratePaymentLink() throws Exception {
        GeneratePaymentLinkRequestDto request = new GeneratePaymentLinkRequestDto();
        request.setOrderId(12345L);
        request.setPaymentGateway("razorpay");
        
        when(razorpayGateway.generatePaymentLink(12345L))
            .thenReturn("https://rzp.io/i/w2CEwbU");
        
        mockMvc.perform(post("/payments/generate-link")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.payment_link_url").exists());
    }
}
```

### Integration Testing with TestRestTemplate

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PaymentServiceIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    public void testPaymentLinkGeneration() {
        GeneratePaymentLinkRequestDto request = new GeneratePaymentLinkRequestDto();
        request.setOrderId(12345L);
        request.setPaymentGateway("razorpay");
        
        ResponseEntity<Map> response = restTemplate.postForEntity(
            "/payments/generate-link",
            request,
            Map.class
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().get("payment_link_url"));
    }
}
```

### Load Testing with Apache JMeter

```
1. Create HTTP POST request:
   - URL: http://localhost:8080/payments/generate-link
   - Method: POST
   - Headers: Content-Type: application/json
   - Body: { "orderId": 12345, "paymentGateway": "razorpay" }

2. Create Thread Group:
   - Number of Threads: 10
   - Ramp-Up Period: 5 seconds
   - Loop Count: 100

3. Run test and monitor response times
```

---

*Last Updated: May 16, 2026*

