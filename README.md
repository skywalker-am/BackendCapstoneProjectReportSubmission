### Module:- Backend Capstone Project
#### Project Report Submission

This report explains how `ProductService`, `PaymentService`, `UserServiceFeb25`, and `EmailServiceFeb25` work together in the By-Me microservices project, with step-by-step execution flow in a structured format.

---
## 1) Project Overview

The By-Me project is organized as a microservices system where each service has a focused responsibility:

- `UserServiceFeb25`: user registration, login, token validation, logout, role support.
- `ProductService`: product and category catalog management (CRUD + pagination).
- `PaymentService`: payment-link generation with gateway strategy (Razorpay/Stripe) and webhook handling.
- `EmailServiceFeb25`: asynchronous email dispatch by consuming Kafka events.

### Architectural Style

- **Synchronous communication** for client-facing operations (HTTP REST APIs).
- **Asynchronous communication** for email notifications (Kafka topic `sendEmail`).
- **Database per service principle** (User/Product own persistence; Payment currently stateless as documented; Email is event-consumer focused).

---

## 2) Service Interaction Map

## 2.1 High-Level Interaction Diagram

```text
Client / Frontend
   |
   |-- HTTP --> UserServiceFeb25 (signup/login/validate/logout)
   |                |
   |                |-- Kafka Event (sendEmail) --> EmailServiceFeb25 --> SMTP --> End User Mailbox
   |
   |-- HTTP --> ProductService (product/category browse and CRUD)
   |
   |-- HTTP --> PaymentService (generate payment link / webhook callback)
                     |
                     |-- External Gateway APIs (Razorpay / Stripe)
```

## 2.2 Interaction Summary Table

| Source Service | Target Service | Mode | Purpose |
|---|---|---|---|
| Client | `UserServiceFeb25` | HTTP | Signup, login, token lifecycle |
| `UserServiceFeb25` | `EmailServiceFeb25` | Kafka event (`sendEmail`) | Welcome/notification emails |
| Client | `ProductService` | HTTP | Product/category operations |
| Client | `PaymentService` | HTTP | Generate payment links |
| `PaymentService` | Razorpay/Stripe | HTTPS SDK/API | Payment link creation and payment processing |
| Razorpay (Webhook) | `PaymentService` | HTTP webhook | Payment status callbacks |
| `EmailServiceFeb25` | SMTP Provider | SMTP | Actual email sending |

---

## 3) End-to-End Working Flow (Step by Step)

## 3.1 User Onboarding and Email Notification Flow

1. Client sends `POST /users/signup` to `UserServiceFeb25` with name, email, password.
2. `UserServiceFeb25` validates request and encrypts password.
3. User data is persisted in User service database.
4. `UserServiceFeb25` creates an email event payload (`SendEmailDto` shape).
5. Event is published to Kafka topic `sendEmail`.
6. `EmailServiceFeb25` consumes the event using `@KafkaListener`.
7. `EmailServiceFeb25` deserializes payload and builds SMTP message.
8. Email is sent through configured SMTP server.
9. User receives welcome/notification email in mailbox.

## 3.2 Authentication Flow (Login and Token Validation)

1. Client sends `POST /users/login` to `UserServiceFeb25`.
2. Service verifies user credentials using stored encrypted password.
3. On success, token is generated and stored with expiry.
4. Token is returned to client.
5. For protected flows, client submits token to validation endpoint.
6. `UserServiceFeb25` checks token existence, expiry, and deletion state.
7. If valid, user context is returned; otherwise unauthorized/invalid response is returned.

## 3.3 Product Discovery / Catalog Flow

1. Client requests product/category data from `ProductService` (for example: `GET /products`, `GET /categories`).
2. `ProductService` controller delegates request to service layer.
3. Service layer applies business rules, pagination, sorting.
4. Repository layer fetches data from Product database.
5. JSON response is returned to client.

## 3.4 Payment Link Generation Flow

1. Client initiates checkout and calls `POST /payments/generate-link` in `PaymentService` with `orderId` and gateway.
2. `PaymentService` selects strategy implementation (Razorpay or Stripe).
3. Selected gateway service calls external payment provider APIs.
4. Payment provider creates payment link and returns metadata.
5. `PaymentService` sends payment link response to client.
6. Client redirects user to payment page.

## 3.5 Payment Status / Webhook Flow

1. After payment action, gateway triggers webhook callback (for Razorpay path in current docs).
2. `PaymentService` receives webhook payload via webhook endpoint.
3. Service validates and interprets payment status data.
4. Payment status is acknowledged (and can be persisted if optional local tracking is enabled).
5. Client/business layer can use this status to complete order lifecycle.

---

## 4) Combined Business Journey (User -> Product -> Payment -> Notification)

A practical full journey in structured order:

1. **Register/Login**: User creates account and authenticates via `UserServiceFeb25`.
2. **Email Trigger**: Signup event goes to Kafka and is processed by `EmailServiceFeb25`.
3. **Browse Catalog**: User fetches products/categories from `ProductService`.
4. **Choose Product + Checkout**: Client creates order context and requests payment link from `PaymentService`.
5. **Pay via Gateway**: User pays on Razorpay/Stripe hosted flow.
6. **Webhook Confirmation**: Gateway notifies `PaymentService` with final status.
7. **Post-Payment Actions**: System can mark order successful and optionally emit downstream notifications.

---

## 5) Technical Integration Notes (Important for Report Accuracy)

- Based on current project structure and service READMEs:
  - **Direct implemented inter-service asynchronous coupling confirmed**: `UserServiceFeb25` -> Kafka -> `EmailServiceFeb25`.
  - `ProductService` and `PaymentService` are exposed as independent REST microservices and are typically orchestrated by client/BFF/API gateway.
- This means the overall system integration is **API-driven + event-driven**, not a monolith with direct in-process calls.

---

## 6) Sequence View (Condensed)

```text
Client -> UserServiceFeb25: signup/login
UserServiceFeb25 -> Kafka(sendEmail): publish email event
Kafka -> EmailServiceFeb25: consume event
EmailServiceFeb25 -> SMTP: send email
SMTP -> User: deliver email

Client -> ProductService: browse/select product
Client -> PaymentService: generate payment link
PaymentService -> Razorpay/Stripe: create link
Razorpay/Stripe -> Client/User: payment UI
Razorpay/Stripe -> PaymentService: webhook status
```

---

## 7) Why This Design Works

- Clear separation of concerns across services.
- Independent deployment and scaling per service.
- Email processing is offloaded asynchronously for better response time.
- Payment gateway strategy pattern keeps integrations extensible.
- Product and user domains remain decoupled and maintainable.

---

## 8) Suggested Run/Validation Order for Demo

```powershell
# 1) Start infrastructure first (Kafka, DB, etc. as needed per service configs)
# 2) Start UserServiceFeb25
cd UserServiceFeb25
./mvnw spring-boot:run

# 3) Start EmailServiceFeb25
cd ..\EmailServiceFeb25
./mvnw spring-boot:run

# 4) Start ProductService
cd ..\ProductService
./mvnw spring-boot:run

# 5) Start PaymentService
cd ..\PaymentService
./mvnw spring-boot:run
```

Use Postman/cURL to execute this demo scenario:

1. Signup user (`UserServiceFeb25`)
2. Verify email event is consumed (`EmailServiceFeb25` logs)
3. Fetch products (`ProductService`)
4. Generate payment link (`PaymentService`)
5. Simulate/receive webhook callback (`PaymentService`)

---

## 9) Conclusion

The By-Me project demonstrates a practical microservices architecture where identity, catalog, payments, and notifications are separated into dedicated services. The main interaction model combines synchronous REST APIs for user/product/payment operations and asynchronous Kafka messaging for email events. This design supports clean boundaries, easier maintenance, and production-style extensibility for real-world e-commerce backend systems.

---

*Prepared for Semester Project Report Submission*  
*Last updated: May 16, 2026*
