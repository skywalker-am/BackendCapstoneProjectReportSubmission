# PaymentService — Architecture Documentation

> 📖 This document provides a deep dive into the architecture, design patterns, and component interactions of PaymentService.

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Design Patterns](#design-patterns)
3. [Component Architecture](#component-architecture)
4. [Payment Gateway Integration](#payment-gateway-integration)
5. [Request/Response Flow](#requestresponse-flow)
6. [Exception Handling](#exception-handling)
7. [Configuration Management](#configuration-management)
8. [Scalability Considerations](#scalability-considerations)

---

## Architecture Overview

### High-Level Architecture

PaymentService follows a **microservice architecture** with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT LAYER                             │
│  (Web Browser, Mobile App, Frontend Service)                    │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         ▼
         ┌───────────────────────────────────┐
         │  HTTP/REST Interface              │
         │  Content-Type: application/json   │
         └────────────┬──────────────────────┘
                      │
                      ▼
╔══════════════════════════════════════════════════════════════════╗
║              PAYMENTSERVICE MICROSERVICE                         ║
║                                                                  ║
║  ┌────────────────────────────────────────────────────────────┐  ║
║  │ CONTROLLER LAYER                                           │  ║
║  │ • PaymentController                                        │  ║
║  │ • HTTP request handling                                    │  ║
║  │ • Input validation & routing                              │  ║
║  └────────────────┬─────────────────────────────────────────┘  ║
║                   │                                             ║
║  ┌────────────────▼─────────────────────────────────────────┐  ║
║  │ SERVICE LAYER                                            │  ║
║  │ • PaymentService (Strategy Interface)                    │  ║
║  │ • RazorpayPaymentGateway (Strategy Impl)                 │  ║
║  │ • StripePaymentGateway (Strategy Impl)                   │  ║
║  │ • Business logic + gateway selection                     │  ║
║  └────────────────┬──────────────────────────────────────┘  ║
║                   │                                           ║
║  ┌────────────────▼──────────────────────────────────────┐  ║
║  │ DTO LAYER                                             │  ║
║  │ • GeneratePaymentLinkRequestDto                        │  ║
║  │ • Request/Response serialization                       │  ║
║  └──────────────────────────────────────────────────────┘  ║
║                                                              ║
║  ┌──────────────────────────────────────────────────────┐  ║
║  │ CONFIGURATION LAYER                                  │  ║
║  │ • application.properties                             │  ║
║  │ • Environment variables                              │  ║
║  │ • Spring configuration                               │  ║
║  └──────────────────────────────────────────────────────┘  ║
╚══════════════════════════════════════════════════════════════════╝
                      │
            ┌─────────┴──────────────┐
            ▼                        ▼
┌──────────────────────────┐  ┌──────────────────────────┐
│  RAZORPAY SDK            │  │  STRIPE SDK              │
│  (External Library)      │  │  (External Library)      │
└────────────┬─────────────┘  └────────────┬─────────────┘
             │                             │
             ▼                             ▼
   ┌──────────────────┐            ┌──────────────────┐
   │ Razorpay API     │            │ Stripe API       │
   │ (External SaaS)  │            │ (External SaaS)  │
   └──────────────────┘            └──────────────────┘
```

---

## Design Patterns

### 1. Strategy Pattern (Primary)

The **Strategy Pattern** is the core of PaymentService architecture. It allows runtime selection of payment gateway implementations.

#### Benefits:
- ✅ Abstraction of payment gateway differences
- ✅ Easy addition of new payment gateways
- ✅ Runtime switching between gateways
- ✅ Principle of Open/Closed Design (OCP)

#### Implementation:

**Strategy Interface:**
```java
public interface PaymentService {
    String generatePaymentLink(Long orderId) throws RazorpayException, StripeException;
}
```

**Concrete Strategies:**
```java
public class RazorpayPaymentGateway implements PaymentService {
    @Override
    public String generatePaymentLink(Long orderId) { /* ... */ }
}

public class StripePaymentGateway implements PaymentService {
    @Override
    public String generatePaymentLink(Long orderId) { /* ... */ }
}
```

**Strategy Selection (Context):**
```java
@PostMapping("/generate-link")
public String generatePaymentLink(@RequestBody GeneratePaymentLinkRequestDto request) {
    // Strategy selection
    if (request.getPaymentGateway().equalsIgnoreCase("stripe")) {
        paymentService = stripePaymentGateway;
    } else if (request.getPaymentGateway().equalsIgnoreCase("razorpay")) {
        paymentService = razorpayPaymentGateway;
    }
    
    return paymentService.generatePaymentLink(request.getOrderId());
}
```

### 2. Dependency Injection Pattern

All services are injected via Spring's IoC container.

```java
@RestController
@RequestMapping("/payments")
public class PaymentController {
    private RazorpayPaymentGateway razorpayPaymentGateway;
    private StripePaymentGateway stripePaymentGateway;

    public PaymentController(RazorpayPaymentGateway razorpayPaymentGateway, 
                           StripePaymentGateway stripePaymentGateway) {
        this.razorpayPaymentGateway = razorpayPaymentGateway;
        this.stripePaymentGateway = stripePaymentGateway;
    }
}
```

### 3. Factory Pattern (Optional Enhancement)

Future implementation could use a factory to create payment gateways:

```java
@Component
public class PaymentGatewayFactory {
    @Autowired
    private RazorpayPaymentGateway razorpayGateway;
    
    @Autowired
    private StripePaymentGateway stripeGateway;
    
    public PaymentService getGateway(String gatewayName) {
        switch (gatewayName.toLowerCase()) {
            case "razorpay":
                return razorpayGateway;
            case "stripe":
                return stripeGateway;
            default:
                throw new IllegalArgumentException("Unknown gateway: " + gatewayName);
        }
    }
}
```

### 4. Webhook Pattern

PaymentService implements the webhook pattern for asynchronous payment status updates:

```
Payment Gateway (Razorpay)
        │
        ├─ User completes payment
        │
        └─→ Sends HTTP POST to PaymentService
               /payments/webhook/razorpay
                   ↓
            PaymentController.handleWebhook()
                   ↓
            Update local records
                   ↓
            Send acknowledgment
```

---

## Component Architecture

### Layer Breakdown

#### 1. Controller Layer (`controllers/`)

**Responsibility:** Handle HTTP requests, validate input, route to services

```java
@RestController
@RequestMapping("/payments")
public class PaymentController {
    
    @PostMapping("/generate-link")
    public String generatePaymentLink(@RequestBody GeneratePaymentLinkRequestDto dto) {
        // 1. Input validation
        // 2. Determine gateway
        // 3. Call service
        // 4. Return response
    }
    
    @PostMapping("/webhook/razorpay")
    public void handleWebhook(@RequestBody Object payload) {
        // Process webhook payload
    }
}
```

**Responsibilities:**
- HTTP request/response handling
- Path parameter extraction
- Body deserialization
- Response serialization
- Status code management

#### 2. Service Layer (`services/`)

**Responsibility:** Implement business logic and gateway integration

**Files:**
- `PaymentService.java` - Strategy interface
- `RazorpayPaymentGateway.java` - Razorpay implementation
- `StripePaymentGateway.java` - Stripe implementation

**Key Methods:**
```java
public interface PaymentService {
    String generatePaymentLink(Long orderId) throws RazorpayException, StripeException;
}
```

**Implementation Pattern:**
```java
@Service
public class RazorpayPaymentGateway implements PaymentService {
    
    private final RazorpayClient razorpayClient;
    
    @Override
    public String generatePaymentLink(Long orderId) {
        // 1. Create payment request
        // 2. Call Razorpay API
        // 3. Parse response
        // 4. Return link
    }
}
```

#### 3. DTO Layer (`dtos/`)

**Responsibility:** Data serialization/deserialization

```java
public class GeneratePaymentLinkRequestDto {
    private Long orderId;
    private String paymentGateway; // "razorpay" or "stripe"
    // getters & setters
}
```

#### 4. Configuration Layer

**Responsibility:** Spring Boot configuration, environment variables

**files:**
- `application.properties` - Application configuration
- `configs/` folder - Custom configuration classes

**Configuration Source:**
```properties
razorpay.key.id=${RAZORPAY_API_KEY}
razorpay.key.secret=${RAZORPAY_API_SECRET}
stripe.key=${STRIPE_API_KEY}
```

---

## Payment Gateway Integration

### Razorpay Integration

#### Flow:
```
1. Create RazorpayClient with API credentials
2. Build payment link payload
3. Call Razorpay API: createPaymentLink()
4. Parse response JSON
5. Extract payment link URL
6. Return to client
```

#### SDK Usage:
```java
RazorpayClient razorpay = new RazorpayClient(apiKey, apiSecret);
JSONObject paymentLinkRequest = new JSONObject();
paymentLinkRequest.put("orderId", orderId);
paymentLinkRequest.put("amount", amount);
paymentLinkRequest.put("currency", "INR");

PaymentLink paymentLink = razorpay.paymentLink.create(paymentLinkRequest);
String url = paymentLink.get("url"); // https://rzp.io/i/...
```

### Stripe Integration

#### Flow:
```
1. Initialize Stripe with API key
2. Create payment link request
3. Call Stripe API: create()
4. Parse response JSON
5. Extract payment link URL
6. Return to client
```

#### SDK Usage:
```java
Stripe.apiKey = stripeApiKey;
PaymentLinkCreateParams params = PaymentLinkCreateParams.builder()
  .addLineItem(
    PaymentLinkCreateParams.LineItem.builder()
      .setPrice("price_xxxxx")
      .setQuantity(1L)
      .build()
  )
  .build();

PaymentLink paymentLink = PaymentLink.create(params);
String url = paymentLink.getUrl(); // https://buy.stripe.com/test_...
```

---

## Request/Response Flow

### Generate Payment Link Request Flow

```
Client HTTP Request
    │
    ├─ Method: POST
    ├─ Path: /payments/generate-link
    ├─ Body: { "orderId": 123, "paymentGateway": "razorpay" }
    │
    ▼
DispatcherServlet finds PaymentController
    │
    ▼
@PostMapping("/generate-link") method invoked
    │
    ├─ Parameter: GeneratePaymentLinkRequestDto
    │  ├─ Deserialized by Jackson
    │  └─ Validated by Spring
    │
    ▼
PaymentController.generatePaymentLink(dto)
    │
    ├─ Logic:
    │  ├─ Check gateway type (dto.getPaymentGateway())
    │  ├─ Set paymentService to HttpStatus strategy
    │  └─ Call paymentService.generatePaymentLink(orderId)
    │
    ▼
PaymentService implementation (Razorpay or Stripe)
    │
    ├─ Prepare API request
    ├─ Call external gateway SDK
    ├─ Parse response
    └─ Return payment link URL
    │
    ▼
Controller receives response
    │
    ├─ Wrap in ResponseEntity
    ├─ Set HTTP status (200 OK)
    ├─ Serialize to JSON
    │
    ▼
HTTP Response sent to client
    │
    └─ Body: { "payment_link_url": "https://..." }
```

### Webhook Flow

```
Razorpay (or Stripe) detects payment status change
    │
    ├─ Payment completed / failed
    │
    ▼
Sends POST request to configured webhook URL
    │
    └─ POST /payments/webhook/razorpay
    │  ├─ Headers: X-Razorpay-Signature (for verification)
    │  └─ Body: Webhook payload with payment details
    │
    ▼
@PostMapping("/webhook/razorpay") method invoked
    │
    ├─ Parameter: Object payload
    │  └─ Could be typed as specific DTO
    │
    ▼
PaymentController.handleWebhook(payload)
    │
    ├─ Optional: Verify webhook signature
    ├─ Process payment event
    ├─ Update local database (if enabled)
    ├─ Notify order service (if integrated)
    └─ Send confirmation response
    │
    ▼
HTTP 200 OK sent to Razorpay
    │
    └─ Confirms receipt of webhook
```

---

## Exception Handling

PaymentService uses exception handling for error scenarios:

### Exception Types

```
RazorpayException
├─ Network errors
├─ API errors
└─ Invalid responses

StripeException
├─ Authentication errors
├─ Rate limiting
└─ Invalid requests

RuntimeException
└─ Invalid gateway selection
```

### Handling Strategy

```java
try {
    paymentService.generatePaymentLink(orderId);
} catch (RazorpayException | StripeException e) {
    // Log error
    logger.error("Payment gateway error", e);
    
    // Return error response
    return ResponseEntity
        .status(HttpStatus.BAD_GATEWAY)
        .body(new ErrorResponse("Payment gateway failed", e.getMessage()));
} catch (Exception e) {
    // Generic error handling
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse("Internal server error", e.getMessage()));
}
```

---

## Configuration Management

### Environment Variables

PaymentService uses Spring property resolution:

```properties
# Razorpay Configuration (from environment variables)
razorpay.key.id=${RAZORPAY_API_KEY}
razorpay.key.secret=${RAZORPAY_API_SECRET}

# Stripe Configuration
stripe.key=${STRIPE_API_KEY}

# Server Configuration
server.port=8080
spring.application.name=PaymentService
```

### Configuration Loading Priority

```
1. Environment Variables (highest priority)
   └─ ${RAZORPAY_API_KEY}
   └─ ${STRIPE_API_KEY}

2. System Properties
   └─ java -D arguments

3. application.properties file
   └─ src/main/resources/application.properties

4. Default values (lowest priority)
   └─ Hardcoded defaults (if any)
```

---

## Scalability Considerations

### Current State
- ✅ Stateless service (no local state)
- ✅ Horizontal scalability ready
- ✅ Multiple instances can run simultaneously
- ✅ No shared resources between instances

### Future Enhancements

#### 1. Caching Layer
```
┌─────────────────────┐
│ Client Request      │
└──────────┬──────────┘
           │
           ▼
    ┌─────────────┐
    │ Redis Cache │ ← Cache payment link (optional)
    └──────┬──────┘
           │
           ▼
    PaymentService
```

#### 2. Message Queue Integration
```
PaymentService
    │
    ├─ Generate payment link
    ├─ Send to Kafka/RabbitMQ
    │
    └─ OrderService listens
       └─ Update order status
```

#### 3. Database Logging
```
PaymentService
    │
    ├─ Generate payment link
    │  
    └─ Log transaction to DB
       ├─ order_id
       ├─ gateway_id
       ├─ link_url
       └─ timestamp
```

#### 4. Load Balancing
```
┌──────────────────┐
│ Load Balancer    │
│  (Nginx/HAProxy) │
└────────┬─────────┘
         │
    ┌────┼────┐
    │    │    │
    ▼    ▼    ▼
Instance 1, 2, 3 (PaymentService running on distinct ports)
```

---

## Summary

| Aspect | Details |
|--------|---------|
| **Architecture Pattern** | Microservice + Strategy Pattern |
| **Framework** | Spring Boot 3.4.4 |
| **Language** | Java 17 |
| **External APIs** | Razorpay SDK 1.4.8, Stripe SDK 29.1.0 |
| **Scalability** | Horizontal (stateless) |
| **Database** | Optional (currently stateless) |
| **API Type** | RESTful (JSON over HTTP) |
| **Async Support** | Webhook patterns |

---

*Last Updated: May 16, 2026*

