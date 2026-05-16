# PaymentService — Diagrams & Visualizations

> 📊 Comprehensive ASCII and PlantUML diagrams for visual understanding of the architecture, flows, and relationships.

---

## Table of Contents

1. [System Architecture Diagram](#system-architecture-diagram)
2. [Component Diagram](#component-diagram)
3. [Sequence Diagrams](#sequence-diagrams)
4. [Class Diagram](#class-diagram)
5. [Deployment Diagram](#deployment-diagram)
6. [Data Flow Diagrams](#data-flow-diagrams)

---

## System Architecture Diagram

### High-Level System

```
┌─────────────────────────────────────────────────────────────────────┐
│                           CLIENT LAYER                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │
│  │ Web Browser  │  │ Mobile App   │  │ Other Service│               │
│  └──────────────┘  └──────────────┘  └──────────────┘               │
└────────────────────┬─────────────────────────────────────────────────┘
                     │ HTTP/REST
                     │
         ┌───────────▼────────────┐
         │   Nginx/Load Balancer  │
         └───────────┬────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
   ╔═════════╗ ╔═════════╗ ╔═════════╗
   ║ PaySvc  ║ ║ PaySvc  ║ ║ PaySvc  ║
   ║Instance ║ ║Instance ║ ║Instance ║
   ║   #1    ║ ║   #2    ║ ║   #3    ║
   ╚════┬════╝ ╚════┬════╝ ╚════┬════╝
        │            │            │
        └────────────┼────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
   ┌─────────┐ ┌─────────┐ ┌─────────┐
   │Razorpay │ │ Stripe  │ │  Webhook│
   │ Gateway │ │ Gateway │ │ Handler │
   └────┬────┘ └────┬────┘ └────┬────┘
        │            │            │
        ├────────────┼────────────┤
        │            │            │
        ▼            ▼            ▼
   ┌────────────────────────────────┐
   │  External Payment APIs         │
   │ (Razorpay & Stripe Servers)   │
   └────────────────────────────────┘
```

---

## Component Diagram

### PaymentService Components

```
┌──────────────────────────────────────────────────────────────────┐
│                    PaymentService                                │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │          API Gateway / Load Balancer                    │    │
│  │ (Handles routing, rate limiting, authentication)       │    │
│  └──────────────────┬──────────────────────────────────────┘    │
│                     │                                            │
│  ┌──────────────────▼──────────────────────────────────────┐    │
│  │       PRESENTATION LAYER                               │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │ PaymentController                               │   │    │
│  │  │ • @PostMapping("/generate-link")                │   │    │
│  │  │ • @PostMapping("/webhook/razorpay")             │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  └──────────────────┬──────────────────────────────────────┘    │
│                     │                                            │
│  ┌──────────────────▼──────────────────────────────────────┐    │
│  │       SERVICE LAYER                                    │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │ PaymentService (Interface)                       │   │    │
│  │  │ • generatePaymentLink(orderId)                   │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  │                        ▲                                 │    │
│  │         ┌──────────────┼──────────────┐                 │    │
│  │         │              │              │                 │    │
│  │  ┌──────▼───┐   ┌──────▼────┐   ┌─────▼──┐             │    │
│  │  │Razorpay  │   │Stripe     │   │Webhook │             │    │
│  │  │Gateway   │   │Gateway    │   │Handler │             │    │
│  │  └──────────┘   └───────────┘   └────────┘             │    │
│  └──────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │       DATA LAYER                                        │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │ DTO: GeneratePaymentLinkRequestDto             │   │    │
│  │  │ • orderId: Long                                 │   │    │
│  │  │ • paymentGateway: String                        │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  └──────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │       CONFIGURATION LAYER                              │    │
│  │  ┌──────────────────────────────────────────────────┐   │    │
│  │  │ SpringBootApplication Configuration             │   │    │
│  │  │ • @SpringBootApplication                        │   │    │
│  │  │ • @ComponentScan                                │   │    │
│  │  │ • @EnableAutoConfiguration                      │   │    │
│  │  └──────────────────────────────────────────────────┘   │    │
│  └──────────────────────────────────────────────────────────┘    │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

---

## Sequence Diagrams

### Sequence 1: Generate Payment Link (Happy Path)

```
User          Frontend         PaymentController    Service         API
 │               │                  │                 │              │
 │ Click Pay Now │                  │                 │              │
 ├──────────────►│                  │                 │              │
 │               │ POST /payments/  │                 │              │
 │               │   generate-link  │                 │              │
 │               ├─────────────────►│                 │              │
 │               │                  │ Validate Input  │              │
 │               │                  ├────────┐        │              │
 │               │                  │        │        │              │
 │               │                  │◄───────┘        │              │
 │               │                  │                 │              │
 │               │                  │ Select Gateway  │              │
 │               │                  │ (Strategy)      │              │
 │               │                  │                 │              │
 │               │                  │ Call            │              │
 │               │                  │ generatePayment │              │
 │               │                  │ Link()          │              │
 │               │                  ├────────────────►│              │
 │               │                  │                 │              │
 │               │                  │                 │ API Call    │
 │               │                  │                 │ (HTTP POST) │
 │               │                  │                 ├─────────────►│
 │               │                  │                 │              │
 │               │                  │                 │ API Response│
 │               │                  │                 │ (200 OK)    │
 │               │                  │                 │◄─────────────┤
 │               │                  │                 │              │
 │               │                  │ Parse Response  │              │
 │               │                  │◄────────────────┤              │
 │               │                  │                 │              │
 │               │ 200 OK + Link URL│                 │              │
 │               │◄─────────────────┤                 │              │
 │               │                  │                 │              │
 │ Redirect to   │                  │                 │              │
 │ Payment Link  │                  │                 │              │
 │◄──────────────┤                  │                 │              │
 │               │                  │                 │              │
```

### Sequence 2: Webhook Reception

```
Razorpay API     PaymentService       OrderService
     │                  │                  │
     │ Payment Complete │                  │
     │ POST /webhook    │                  │
     ├─────────────────►│                  │
     │                  │ Verify Signature │
     │                  ├────────┐         │
     │                  │        │         │
     │                  │◄───────┘         │
     │                  │                  │
     │                  │ Parse Payload    │
     │                  ├────────┐         │
     │                  │        │         │
     │                  │◄───────┘         │
     │                  │                  │
     │                  │ Update Order     │
     │                  │ Status           │
     │                  ├─────────────────►│
     │                  │                  │
     │                  │ Confirmation OK  │
     │                  │◄─────────────────┤
     │                  │                  │
     │ HTTP 200 OK      │                  │
     │◄─────────────────┤                  │
     │                  │                  │
```

---

## Class Diagram

### PaymentService Classes

```
┌─────────────────────────────────────────────────────┐
│ <<interface>>                                       │
│ PaymentService                                      │
├─────────────────────────────────────────────────────┤
│ + generatePaymentLink(orderId: Long): String        │
└─────────────────────────────────────────────────────┘
                         ▲
                         │ implements
        ┌────────────────┼────────────────┐
        │                │                │
        ▼                ▼                ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ Razorpay     │  │ Stripe       │  │ Webhook      │
│ PaymentGw    │  │ PaymentGw    │  │ Handler      │
├──────────────┤  ├──────────────┤  ├──────────────┤
│ - client     │  │ - apiKey     │  │ - service    │
├──────────────┤  ├──────────────┤  ├──────────────┤
│ + generate() │  │ + generate() │  │ + handle()   │
└──────────────┘  └──────────────┘  └──────────────┘

┌─────────────────────────────────┐
│ PaymentController               │
├─────────────────────────────────┤
│ - razorpayGateway               │
│ - stripeGateway                 │
├─────────────────────────────────┤
│ + generatePaymentLink()         │
│ + handleWebhook()               │
└─────────────────────────────────┘

┌─────────────────────────────────┐
│ GeneratePaymentLinkRequestDto   │
├─────────────────────────────────┤
│ - orderId: Long                 │
│ - paymentGateway: String        │
├─────────────────────────────────┤
│ + getters/setters               │
└─────────────────────────────────┘
```

---

## Deployment Diagram

### Production Deployment Architecture

```
┌────────────────────────────────────────────────────────────────┐
│                      INTERNET                                  │
│                                                                │
└────────────────┬─────────────────────────────────────────────┬─┘
                 │                                             │
         ┌───────▼─────────┐                         ┌─────────▼──────┐
         │  CDN / DNS      │                         │ DNS Records    │
         │  (CloudFlare)   │                         │ (Route 53)     │
         └───────┬─────────┘                         └─────────┬──────┘
                 │                                            │
         ┌───────▼────────────────────────────────────────────▼────────┐
         │           AWS / Cloud Provider                              │
         │                                                              │
         │  ┌──────────────────────────────────────────────────────┐  │
         │  │ Load Balancer (ELB / ALB)                           │  │
         │  │ • Round-robin routing                              │  │
         │  │ • SSL/TLS termination                              │  │
         │  │ • Health checks                                    │  │
         │  └──────────────────────────────────────────────────────┘  │
         │                     │                                       │
         │      ┌──────────────┼──────────────┐                       │
         │      │              │              │                       │
         │      ▼              ▼              ▼                       │
         │  ┌────────┐     ┌────────┐     ┌────────┐                │
         │  │ PaySvc │     │ PaySvc │     │ PaySvc │                │
         │  │Srv #1  │     │Srv #2  │     │Srv #3  │                │
         │  │Port    │     │Port    │     │Port    │                │
         │  │8080    │     │8080    │     │8080    │                │
         │  └────────┘     └────────┘     └────────┘                │
         │      │              │              │                       │
         │      └──────────────┼──────────────┘                       │
         │                     │                                       │
         │  ┌──────────────────▼──────────────────┐                │
         │  │ Application Configuration           │                │
         │  │ (Environment Variables / Secrets)   │                │
         │  │ • RAZORPAY_API_KEY                  │                │
         │  │ • STRIPE_API_KEY                    │                │
         │  │ • Database connections (if added)   │                │
         │  └─────────────────────────────────────┘                │
         │                                                            │
         │  ┌──────────────────────────────────┐                   │
         │  │ Optional: Database Layer (RDS)   │                   │
         │  │ • MySQL / PostgreSQL             │                   │
         │  │ • For transaction logging        │                   │
         │  └──────────────────────────────────┘                   │
         │                                                            │
         │  ┌──────────────────────────────────┐                   │
         │  │ Optional: Cache Layer (ElastiCache)
         │  │ • Redis                          │                   │
         │  │ • For payment link caching       │                   │
         │  └──────────────────────────────────┘                   │
         │                                                            │
         │  ┌──────────────────────────────────┐                   │
         │  │ Optional: Message Queue (SQS)    │                   │
         │  │ • For async processing           │                   │
         │  │ • Webhook handling               │                   │
         │  └──────────────────────────────────┘                   │
         │                                                            │
         └────────────────────────────────────────────────────────────┘
                 │                              │
         ┌───────▼──────────┐          ┌────────▼──────────┐
         │  Razorpay API    │          │   Stripe API      │
         │  Servers         │          │   Servers         │
         └──────────────────┘          └───────────────────┘
```

---

## Data Flow Diagrams

### Payment Link Generation Data Flow

```
┌─────────┐
│ Client  │
└────┬────┘
     │
     │ orderId: 12345
     │ gateway: "razorpay"
     │
     ▼
┌──────────────────┐
│ PaymentController│
└────┬─────────────┘
     │
     │ Deserialize → GeneratePaymentLinkRequestDto
     │ Validate input
     │
     ▼
┌──────────────────┐
│ Strategy Select  │
│ (if/else)        │
└────┬─────────────┘
     │
     │ gateway == "razorpay"
     │
     ▼
┌────────────────────┐
│ RazorpayPaymentGW  │
└────┬───────────────┘
     │
     │ Prepare JSONObject:
     │  - orderId: 12345
     │  - amount: 50000
     │  - currency: "INR"
     │
     ▼
┌────────────────────┐
│ RazorpayClient SDK │
└────┬───────────────┘
     │
     │ HTTP POST to api.razorpay.com
     │
     ▼
┌────────────────────┐
│ Razorpay API       │
└────┬───────────────┘
     │
     │ Create payment link
     │ Generate unique link ID
     │ Return response:
     │  {
     │    "id": "plink_...",
     │    "url": "https://rzp.io/i/..."
     │  }
     │
     ▼
┌────────────────────┐
│ Response received  │
│ by SDK             │
└────┬───────────────┘
     │
     │ Extract URL
     │ Return to service
     │
     ▼
┌────────────────────┐
│ Service returns URL│
└────┬───────────────┘
     │
     │ "https://rzp.io/i/..."
     │
     ▼
┌────────────────────┐
│ Controller wraps   │
│ response in JSON   │
└────┬───────────────┘
     │
     │ {
     │   "payment_link_url": "https://..."
     │ }
     │
     ▼
┌────────────────────┐
│ HTTP Response      │
│ 200 OK             │
└────┬───────────────┘
     │
     ▼
┌────────┐
│ Client │
└────────┘
```

---

*Last Updated: May 16, 2026*

