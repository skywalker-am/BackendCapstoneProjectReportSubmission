# PaymentService
**Capstone Project of Backend Project Module (Scaler + Woolf)**

> 🔗 Quick navigation: [NAVIGATION.md](./NAVIGATION.md) — open this file to jump to sections and detailed docs.

---

## 📋 Table of Contents
1. [Quick Start](#quick-start)
2. [Project Overview](#project-overview)
3. [Architecture Highlights](#architecture-highlights)
4. [Technologies & Stack](#technologies--stack)
5. [Project Structure](#project-structure)
6. [Database Design](#database-design)
7. [API Endpoints](#api-endpoints)
8. [Working Flow - Step by Step](#working-flow---step-by-step)
9. [Build, Run & Test](#build-run--test)
10. [Documentation Links](#documentation-links)
11. [Verification Checklist](#verification-checklist)

---

## 🚀 Quick Start

```powershell
# Navigate to the project
cd PaymentService

# Set environment variables (or edit application.properties)
$env:RAZORPAY_API_KEY = "rzp_test_yrhAAiRSPDU0pr"
$env:RAZORPAY_API_SECRET = "BsvCm1h94MWyEGcOIz3OI49S"
$env:STRIPE_API_KEY = "sk_test_your_stripe_key_here"

# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Access the API
# Base URL: http://localhost:8080
# Generate Payment Link: POST http://localhost:8080/payments/generate-link
```

---

## 📖 Project Overview

**PaymentService** is a comprehensive **microservice** designed for an e-commerce platform that manages payment processing and integrations with multiple payment gateways. It follows a **strategy pattern** to support multiple payment providers (Razorpay and Stripe) and implements **RESTful APIs** for payment operations.

### Core Purpose:
- Generate payment links for orders
- Integrate with multiple payment gateways (Razorpay, Stripe)
- Handle payment webhooks and status updates
- Support extensible payment gateway architecture
- Provide robust error handling and validation

### Key Features:
✅ Multi-gateway payment processing (Razorpay & Stripe)  
✅ Strategy pattern for gateway abstraction  
✅ RESTful API design  
✅ Webhook support for payment status updates  
✅ Exception handling with custom exceptions  
✅ Spring Data integration  
✅ OpenAPI/Swagger documentation (infrastructure ready)  
✅ Spring Boot 3.4.4 with Java 17

---

## 🏗️ Architecture Highlights

### Strategy Pattern Architecture

```
┌─────────────────────────────────────────────────────────┐
│           HTTP Request (REST Clients / Browser)          │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│        CONTROLLER LAYER (@RestController)               │
│              PaymentController                           │
│  (Handle HTTP Requests, Route to Payment Gateways)     │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
        ┌─────────────────────────────────────┐
        │  PaymentService (Strategy Interface)│
        │  + generatePaymentLink(orderId)     │
        └─────────────────────────────────────┘
                 ▲              ▲
                 │              │
        ┌────────┴──────┐  ┌────┴─────────┐
        │   implements  │  │  implements  │
        ▼               ▼  ▼
┌──────────────────┐  ┌────────────────────┐
│ Razorpay Gateway │  │ Stripe Gateway     │
│ Payment Logic    │  │ Payment Logic      │
└──────────────────┘  └────────────────────┘
        │                    │
        ▼                    ▼
┌──────────────────┐  ┌────────────────────┐
│ Razorpay SDK     │  │ Stripe SDK         │
│ API Integration  │  │ API Integration    │
└──────────────────┘  └────────────────────┘
        │                    │
        ▼                    ▼
┌──────────────────────────────────────────┐
│  External Payment Gateway Services       │
│  (Razorpay API / Stripe API)             │
└──────────────────────────────────────────┘
```

### Design Patterns Used
- **Strategy Pattern**: Multiple payment gateway implementations
- **Dependency Injection**: Spring IoC container manages service instances
- **Webhook Pattern**: Asynchronous payment status updates

---

## 🛠️ Technologies & Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 17 |
| **Framework** | Spring Boot | 3.4.4 |
| **Payment Gateway** | Razorpay SDK | 1.4.8 |
| **Payment Gateway** | Stripe SDK | 29.1.0-beta.3 |
| **Build Tool** | Maven | 3.0+ |
| **DevTools** | Spring Boot DevTools | 3.4.4 |
| **Code Generation** | Lombok | latest |
| **Testing** | JUnit 5, Mockito | 3.4.4 |

---

## 📁 Project Structure

```
PaymentService/
├── src/
│   ├── main/
│   │   ├── java/com/example/paymentservice/
│   │   │   ├── PaymentServiceApplication.java       (Main entry point)
│   │   │   ├── controllers/
│   │   │   │   └── PaymentController.java          (Payment HTTP endpoints)
│   │   │   ├── services/
│   │   │   │   ├── PaymentService.java             (Strategy Interface)
│   │   │   │   ├── RazorpayPaymentGateway.java     (Razorpay implementation)
│   │   │   │   └── StripePaymentGateway.java       (Stripe implementation)
│   │   │   ├── models/
│   │   │   │   └── (Models for payment data)
│   │   │   ├── dtos/
│   │   │   │   └── GeneratePaymentLinkRequestDto.java
│   │   │   ├── configs/
│   │   │   │   └── (Configuration classes)
│   │   │   └── misc/
│   │   └── resources/
│   │       ├── application.properties          (Configuration file)
│   │       ├── static/                         (Static resources)
│   │       └── templates/                      (Template files)
│   └── test/
│       └── java/com/example/paymentservice/
│           ├── PaymentServiceApplicationTests.java
│           ├── controllers/                    (Controller tests)
│           └── services/                       (Service tests)
├── pom.xml                                     (Maven configuration)
├── mvnw & mvnw.cmd                            (Maven wrapper)
├── README.md                                   (This file)
├── docs/                                       (Detailed documentation)
│   ├── ARCHITECTURE.md
│   ├── DIAGRAMS.md
│   ├── DATABASE_SCHEMA.md
│   ├── API_DOCUMENTATION.md
│   └── WORKING_FLOW.md
├── rzp.csv                                     (Sample data)
└── target/                                     (Build output)
```

---

## 🗄️ Database Design

### Note on Database Integration
PaymentService is currently stateless and does not require a persistent database. It integrates with external payment gateways (Razorpay and Stripe) that maintain their own transaction records.

### Optional Database for Future Enhancements
If you want to track payment histories locally, you can add:

**payment_transaction table:**
```sql
CREATE TABLE payment_transaction (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  payment_gateway VARCHAR(50) NOT NULL,
  payment_link_id VARCHAR(255),
  status VARCHAR(50),
  amount DECIMAL(10, 2),
  currency VARCHAR(10),
  created_at DATETIME,
  updated_at DATETIME
);
```

### Current Architecture
```
┌──────────────────────────────────────┐
│     PaymentService Application       │
│  (Stateless, No Local Database)      │
└────────────┬─────────────────────────┘
             │
             ├─────────────┬────────────────┐
             ▼             ▼                ▼
      ┌──────────┐  ┌────────────┐  ┌─────────────┐
      │ Razorpay │  │   Stripe   │  │ Webhook     │
      │   SDK    │  │    SDK     │  │ Data        │
      └──────────┘  └────────────┘  └─────────────┘
             │             │                │
             ▼             ▼                ▼
      ┌─────────────────────────────────────────┐
      │  External Payment Gateway Services      │
      │  (Razorpay API / Stripe API)            │
      └─────────────────────────────────────────┘
```

---

## 🔌 API Endpoints

### Payment Endpoints

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| POST | `/payments/generate-link` | Generate payment link for an order | 200 OK |
| POST | `/payments/webhook/razorpay` | Razorpay webhook for payment status | 200 OK |

### Supported Payment Gateways
- **Razorpay**: Full integration with payment link generation
- **Stripe**: Full integration with payment link generation

### Example Requests/Responses

**Generate Payment Link (Razorpay):**
```
POST /payments/generate-link
Content-Type: application/json

{
  "orderId": 12345,
  "paymentGateway": "razorpay"
}
```

**Response (200 OK):**
```json
{
  "payment_link_id": "plink_FHrZiAubEzDdaq",
  "payment_link_url": "https://rzp.io/i/w2CEwbU",
  "order_id": 12345,
  "status": "created"
}
```

**Generate Payment Link (Stripe):**
```
POST /payments/generate-link
Content-Type: application/json

{
  "orderId": 67890,
  "paymentGateway": "stripe"
}
```

**Response (200 OK):**
```json
{
  "payment_link_id": "plink_1Iu7r1IiQ5Dk5EJ4",
  "payment_link_url": "https://buy.stripe.com/test_14g02B1234567",
  "order_id": 67890,
  "status": "created"
}
```

**Razorpay Webhook:**
```
POST /payments/webhook/razorpay
Content-Type: application/json

{
  "event": "payment.authorized",
  "payload": {
    "payment": {
      "entity": {
        "id": "pay_1Iu7r1IiQ5Dk5EJ4",
        "status": "authorized",
        "order_id": "order_1Iu7r0IiQ5Dk5EJ2",
        "amount": 5000
      }
    }
  }
}
```

---

## 🔄 Working Flow - Step by Step

### Complete Request Flow Diagram

```
┌──────────────────────────┐
│ Client Request           │ (POST /payments/generate-link)
└────────┬─────────────────┘
         │
         ▼
    ┌─────────────────────────────────────────┐
    │ DispatcherServlet (Spring)              │
    │ URL Mapped to PaymentController          │
    └────────┬────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ PaymentController.generatePaymentLink()    │
    │ @PostMapping("/generate-link")             │
    │ Extract JSON body: orderId, paymentGateway │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ Determine Payment Gateway Strategy         │
    │ if (gateway == "stripe")                   │
    │   paymentService = stripeGateway           │
    │ else if (gateway == "razorpay")            │
    │   paymentService = razorpayGateway         │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ PaymentService Implementation              │
    │ generatePaymentLink(orderId)               │
    │ - Prepare payment request                  │
    │ - Set amount, order ID, metadata           │
    │ - Call gateway SDK                         │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ External Payment Gateway                   │
    │ (Razorpay API / Stripe API)                │
    │ - Authenticate with API keys               │
    │ - Create payment link                      │
    │ - Generate unique link URL                 │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ Gateway Response                           │
    │ {                                          │
    │   "id": "plink_xxxxx",                     │
    │   "url": "https://gateway.com/...",        │
    │   "status": "created"                      │
    │ }                                          │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ Controller Wraps Response                  │
    │ Status: HttpStatus.OK (200)                │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ HTTP Response to Client                    │
    │ Status: 200 OK                             │
    │ Body: { "payment_link_url": "...", ... }   │
    └────────┬─────────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────────┐
    │ Client Receives Payment Link               │
    │ Redirects user to payment link             │
    └────────────────────────────────────────────┘
```

### Core Operations Flow

**1. Generate Payment Link**
```
POST Request with Order ID & Gateway
    ↓
Controller validates input
    ↓
Select payment gateway (Razorpay or Stripe)
    ↓
Service: Create payment link request
    ↓
Call external payment gateway API
    ↓
Payment Gateway: Generate unique link
    ↓
Return payment link URL & metadata
    ↓
Response: JSON with link (200 OK)
```

**2. Handle Webhook**
```
External Payment Gateway sends webhook
    ↓
POST /payments/webhook/razorpay
    ↓
Controller receives webhook payload
    ↓
Validate webhook signature (if enabled)
    ↓
Service: Process payment status change
    ↓
Update local records (if database enabled)
    ↓
Send confirmation response
```

---

## 🏗️ Build, Run & Test

### Prerequisites
- JDK 17+ installed
- Maven 3.6+ (or use embedded `mvnw`)
- Razorpay test account with API keys
- Stripe test account with API keys

### Build Steps

```powershell
# 1. Navigate to project directory
cd PaymentService

# 2. Set environment variables
$env:RAZORPAY_API_KEY = "rzp_test_yrhAAiRSPDU0pr"
$env:RAZORPAY_API_SECRET = "BsvCm1h94MWyEGcOIz3OI49S"
$env:STRIPE_API_KEY = "sk_test_your_stripe_key_here"

# 3. Clean and build (skip tests)
./mvnw clean package -DskipTests

# 4. Build with tests
./mvnw clean package

# View build output
# Build artifacts: target/PaymentService-0.0.1-SNAPSHOT.jar
```

### Run Application

```powershell
# Option 1: Maven plugin
./mvnw spring-boot:run

# Option 2: JAR execution
java -jar target/PaymentService-0.0.1-SNAPSHOT.jar

# Option 3: IDE (IntelliJ/Eclipse)
# Right-click PaymentServiceApplication.java → Run
```

### Run Tests

```powershell
# All tests
./mvnw test

# Single test class
./mvnw test -Dtest=PaymentServiceApplicationTests

# With coverage report
./mvnw clean test jacoco:report
```

### Access Application

- **Base URL**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html (if enabled)
- **API Docs**: http://localhost:8080/v3/api-docs (if enabled)

---

## 📚 Documentation Links

Detailed documentation is available in the `docs/` folder:

- **[ARCHITECTURE.md](docs/ARCHITECTURE.md)** - Detailed architecture, design patterns, and component interactions
- **[DIAGRAMS.md](docs/DIAGRAMS.md)** - Comprehensive ASCII and PlantUML diagrams (sequence, class, component)
- **[DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md)** - Database schema for optional local tracking
- **[API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md)** - Complete API reference with curl examples
- **[WORKING_FLOW.md](docs/WORKING_FLOW.md)** - Detailed working flow with sequence diagrams

---

## ✅ Verification Checklist (for Semester Submission)

Before submitting your project report, verify:

- [ ] Project builds successfully → `./mvnw clean package`
- [ ] Application starts without errors → `./mvnw spring-boot:run`
- [ ] All unit and integration tests PASS → `./mvnw test`
- [ ] CRUD endpoints working
  - [ ] POST /payments/generate-link (Razorpay)
  - [ ] POST /payments/generate-link (Stripe)
  - [ ] POST /payments/webhook/razorpay (webhook)
- [ ] Payment gateway integrations working
  - [ ] Razorpay SDK properly configured
  - [ ] Stripe SDK properly configured
- [ ] API keys properly configured via environment variables
- [ ] Exception handling working (gateway errors, invalid requests)
- [ ] Strategy pattern correctly implemented
- [ ] Source code is clean, well-commented, follows naming conventions
- [ ] README.md updated with working flow (✓ Done)
- [ ] Documentation folder with diagrams created (✓ Done)
- [ ] Application accessible at http://localhost:8080

---

## 📞 Notes & References

### Configuration
The project requires environment variables (or can be set in `application.properties`):
- `RAZORPAY_API_KEY` - Razorpay API key (test key provided)
- `RAZORPAY_API_SECRET` - Razorpay API secret (test secret provided)
- `STRIPE_API_KEY` - Stripe API key (test key)

### Test Credentials
- **Razorpay**: `rzp_test_yrhAAiRSPDU0pr` / `BsvCm1h94MWyEGcOIz3OI49S`
- **Stripe**: Use test keys from your Stripe dashboard

### Key Files by Functionality

| Functionality | Files |
|---------------|-------|
| HTTP Endpoints | `PaymentController.java` |
| Payment Gateway Integration | `PaymentService.java`, `RazorpayPaymentGateway.java`, `StripePaymentGateway.java` |
| Request DTOs | `GeneratePaymentLinkRequestDto.java` |
| Configuration | `application.properties`, `configs/` |

---

## 📋 Quick Commands Reference

```powershell
# Build & Test
./mvnw clean package                    # Full build with tests
./mvnw package -DskipTests             # Build without tests

# Run
./mvnw spring-boot:run                 # Run with Maven
java -jar target/*.jar                  # Run JAR directly

# Test
./mvnw test                            # Run all tests
./mvnw test -Dtest=PaymentServiceApplicationTests  # Run specific test

# Generate Payment Link (cURL example)
curl -X POST http://localhost:8080/payments/generate-link ^
  -H "Content-Type: application/json" ^
  -d "{\"orderId\": 12345, \"paymentGateway\": \"razorpay\"}"

# View Logs
# Logs output to console during mvnw spring-boot:run
# Check application.properties for logging config
```

---

**Good luck with your semester submission! 🎓**

*Last Updated: May 16, 2026*

