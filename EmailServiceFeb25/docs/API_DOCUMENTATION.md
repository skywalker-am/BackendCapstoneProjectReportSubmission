# EmailServiceFeb25 API Documentation

## Table of Contents
1. [Event API Overview](#event-api-overview)
2. [Kafka Topic Specification](#kafka-topic-specification)
3. [Message Schema](#message-schema)
4. [SendEmailDto Structure](#sendemaildto-structure)
5. [Sample Messages](#sample-messages)
6. [Error Scenarios](#error-scenarios)
7. [Integration Examples](#integration-examples)

---

## Event API Overview

### Service Type
**Event-Driven Microservice** (Consumer Pattern)

### Communication Method
**Apache Kafka** - Asynchronous Message Queue

### Purpose
Consumes email events from Kafka and sends emails via SMTP

### Protocol
- **Serialization**: JSON
- **Transport**: Kafka Broker
- **Authentication**: None (internal service communication)

---

## Kafka Topic Specification

### Topic: "sendEmail"

#### Configuration
```properties
Topic Name: sendEmail
Partitions: 3-5 (configurable)
Replication Factor: 1-3 (depends on deployment)
Retention Policy: 7 days (default)
Compression: none
```

#### Consumer Group
```properties
Group ID: emailService
Auto Offset Reset: earliest
Session Timeout: 30000 ms
Max Poll Records: 10
```

#### Topic Structure
```
Topic: sendEmail
├─ Partition 0
│  ├─ Offset 0: {"email":"user1@gmail.com", ...}
│  ├─ Offset 1: {"email":"user2@gmail.com", ...}
│  ├─ Offset 2: {"email":"user3@gmail.com", ...}
│  └─ Offset N: {...}
│
├─ Partition 1
│  ├─ Offset 0: {...}
│  └─ Offset M: {...}
│
└─ Partition 2
   ├─ Offset 0: {...}
   └─ Offset K: {...}
```

### Message Ordering

**Within a Partition**: FIFO (First-In-First-Out)
- Messages processed in order
- Partition key maintains order for related messages
- No ordering guarantee across partitions

**Across Partitions**: No guaranteed order
- Parallel processing across partitions
- Use partition key if ordering required

---

## Message Schema

### JSON Schema (SendEmailDto)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "title": "SendEmailDto",
  "description": "Email event message for Kafka",
  "properties": {
    "email": {
      "type": "string",
      "description": "Recipient email address",
      "format": "email",
      "example": "recipient@example.com"
    },
    "subject": {
      "type": "string",
      "description": "Email subject line",
      "minLength": 1,
      "maxLength": 200,
      "example": "Welcome to Our Platform"
    },
    "body": {
      "type": "string",
      "description": "Email body (HTML or plain text)",
      "minLength": 1,
      "maxLength": 50000,
      "example": "<html><body><h1>Hello!</h1><p>Welcome.</p></body></html>"
    }
  },
  "required": ["email", "subject", "body"],
  "additionalProperties": false
}
```

### Field Validation Rules

| Field | Type | Required | Min Length | Max Length | Format | Notes |
|-------|------|----------|-----------|-----------|--------|-------|
| email | String | YES | 5 | 254 | RFC 5322 | Valid email required |
| subject | String | YES | 1 | 200 | Any | Visible in inbox |
| body | String | YES | 1 | 50000 | HTML/Text | Supports HTML tags |

---

## SendEmailDto Structure

### Java Class Definition

```java
package com.example.emailservicefeb25.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter  
public class SendEmailDto {
    
    /**
     * Recipient email address
     * Must be valid email format
     * Example: "user@example.com"
     */
    private String email;
    
    /**
     * Email subject line
     * Appears in recipient inbox
     * Example: "Welcome to Our Platform"
     */
    private String subject;
    
    /**
     * Email body content
     * Supports HTML and plain text
     * Will be displayed in email client
     * Example: "<html><body><h1>Hello!</h1></body></html>"
     */
    private String body;
}
```

### Lombok Annotations

| Annotation | Effect | Generated Methods |
|-----------|--------|-------------------|
| @Getter | Auto-generate getters | getEmail(), getSubject(), getBody() |
| @Setter | Auto-generate setters | setEmail(), setSubject(), setBody() |

### JSON Deserialization

```java
// Jackson ObjectMapper deserializes incoming JSON
ObjectMapper mapper = new ObjectMapper();
SendEmailDto emailDto = mapper.readValue(jsonString, SendEmailDto.class);

// Field names must match (case-sensitive)
// Field order does not matter
// Extra fields are ignored (if additionalProperties=false not enforced)
```

---

## Sample Messages

### Example 1: Welcome Email (HTML)

**Kafka Topic**: sendEmail

**Message**:
```json
{
  "email": "john.doe@gmail.com",
  "subject": "Welcome to Our Platform!",
  "body": "<html><body><h1>Welcome, John!</h1><p>Thank you for signing up. Your account is ready to use.</p><p>Click <a href='https://example.com/login'>here</a> to login.</p></body></html>"
}
```

**Expected Result**:
- Email received: john.doe@gmail.com
- Subject: "Welcome to Our Platform!"
- Body rendered as HTML with headings and links
- Status: ✅ Sent Successfully

---

### Example 2: Password Reset Email

**Kafka Topic**: sendEmail

**Message**:
```json
{
  "email": "sarah.smith@yahoo.com",
  "subject": "Password Reset Request",
  "body": "<html><body><h2>Password Reset</h2><p>We received a request to reset your password.</p><p><strong>Reset Link:</strong> <a href='https://example.com/reset?token=abc123def456'>Click here to reset password</a></p><p><em>This link expires in 24 hours.</em></p><p>If you didn't request this, please ignore this email.</p></body></html>"
}
```

**Expected Result**:
- Email received: sarah.smith@yahoo.com
- Formatted with HTML
- Reset link clickable
- Status: ✅ Sent Successfully

---

### Example 3: Order Confirmation (Plain Text)

**Kafka Topic**: sendEmail

**Message**:
```json
{
  "email": "order@customer.com",
  "subject": "Order Confirmation #12345",
  "body": "<!DOCTYPE html><html><body><p>Thank you for your order!</p><p>Order ID: 12345</p><p>Items Ordered:<br/>- Product A (Qty: 1) - $99.99<br/>- Product B (Qty: 2) - $49.99 each</p><p>Total: $199.97</p><p>Your order will be shipped within 48 hours.</p></body></html>"
}
```

**Expected Result**:
- Email received with full HTML rendering
- Formatted table with order details  
- Status: ✅ Sent Successfully

---

### Example 4: Promotional Email

**Kafka Topic**: sendEmail

**Message**:
```json
{
  "email": "subscriber@email.com",
  "subject": "Special Offer - 50% Off This Weekend!",
  "body": "<html><body style='font-family: Arial;'><table style='width:100%;'><tr><td style='background-color: #f0f0f0; padding: 20px;'><h1>🎉 Limited Time Offer!</h1><p>Get <strong>50% OFF</strong> on all products this weekend only!</p><p><a href='https://example.com/sale' style='background-color: #ff6600; color: white; padding: 10px 20px; text-decoration: none;'>Shop Now</a></p></td></tr></table></body></html>"
}
```

**Expected Result**:
- Promotional email with styled HTML
- Call-to-action button
- Status: ✅ Sent Successfully

---

## Error Scenarios

### Error 1: Invalid Email Format

**Message**:
```json
{
  "email": "not-a-valid-email",
  "subject": "Test",
  "body": "Test body"
}
```

**Result**:
```
❌ Exception: javax.mail.SendFailedException
Message: Invalid email address format
Action: Offset NOT advanced → Message remains in queue
Log: Error sending email to invalid email address
```

---

### Error 2: Empty Body

**Message**:
```json
{
  "email": "user@example.com",
  "subject": "Subject",
  "body": ""
}
```

**Result**:
```
❌ Exception: Validation or Business Logic Error
Message: Email body cannot be empty
Action: Offset NOT advanced → Message reprocessed
Log: Empty body detected, email not sent
```

---

### Error 3: Missing Required Field

**Message** (missing subject):
```json
{
  "email": "user@example.com",
  "body": "Body text"
}
```

**Result**:
```
❌ Exception: JsonProcessingException
Message: Missing field 'subject'
Action: Offset NOT advanced → Message stays in queue
Log: Deserialization failed - field mismatch
```

---

### Error 4: SMTP Connection Failure

**Message**:
```json
{
  "email": "user@example.com",
  "subject": "Test",
  "body": "Body"
}
```

**Scenario**: SMTP server down or unreachable

**Result**:
```
❌ Exception: javax.mail.MessagingException
Message: Connection timeout to smtp.gmail.com:587
Action: Offset NOT advanced → Message reprocessed
Log: Failed to connect to SMTP server, retrying...
Recovery: Message reprocessed on next consumer poll
```

---

### Error 5: Invalid Subject Line

**Message**:
```json
{
  "email": "user@example.com",
  "subject": null,
  "body": "Body"
}
```

**Result**:
```
❌ Exception: NullPointerException
Message: Subject cannot be null
Action: Offset NOT advanced → Message remains in topic
Log: NullPointerException: subject field is null
```

---

## Integration Examples

### Integration 1: UserService Publishing Email Event

**UserService Code** (publishing email event):

```java
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private KafkaTemplate<String, SendEmailDto> kafkaTemplate;
    
    public UserDto signUp(SignUpRequestDto request) {
        // Create user in database
        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        // ... other fields
        userRepository.save(user);
        
        // Publish email event to Kafka
        SendEmailDto emailEvent = new SendEmailDto();
        emailEvent.setEmail(user.getEmail());
        emailEvent.setSubject("Welcome to Our Platform!");
        emailEvent.setBody("<html><body><h1>Welcome, " + user.getName() + 
                          "!</h1><p>Your account is ready.</p></body></html>");
        
        // Send to Kafka topic
        kafkaTemplate.send("sendEmail", user.getEmail(), emailEvent);
        
        return new UserDto(user);
    }
}
```

**Flow**:
```
SignUp Request
    ↓
Create User in DB
    ↓
Create SendEmailDto
    ↓
Send to Kafka (topic: sendEmail)
    ↓
EmailService Receives & Processes
    ↓
Email Sent to Recipient
    ↓
SignUp Response Returned
```

---

### Integration 2: PaymentService Publishing Payment Confirmation

**PaymentService Code**:

```java
@Component
public class PaymentEventPublisher {
    
    @Autowired
    private KafkaTemplate<String, SendEmailDto> kafkaTemplate;
    
    public void publishPaymentConfirmation(Payment payment) {
        SendEmailDto emailDto = new SendEmailDto();
        emailDto.setEmail(payment.getUserEmail());
        emailDto.setSubject("Payment Confirmation - Order #" + payment.getOrderId());
        
        String htmlBody = String.format("""
            <html><body>
                <h2>Payment Received!</h2>
                <p>Amount: $%s</p>
                <p>Order ID: %s</p>
                <p>Thank you for your purchase.</p>
            </body></html>
            """, payment.getAmount(), payment.getOrderId());
        
        emailDto.setBody(htmlBody);
        
        kafkaTemplate.send("sendEmail", payment.getUserEmail(), emailDto);
    }
}
```

---

### Integration 3: OrderService Publishing Order Status Updates

**OrderService Code**:

```java
public class OrderService {
    
    public void updateOrderStatus(Order order, String newStatus) {
        order.setStatus(newStatus);
        orderRepository.save(order);
        
        // Publish order status email
        SendEmailDto emailDto = new SendEmailDto();
        emailDto.setEmail(order.getCustomerEmail());
        emailDto.setSubject("Order #" + order.getId() + " - Status: " + newStatus);
        emailDto.setBody(generateOrderStatusHtml(order, newStatus));
        
        kafkaTemplate.send("sendEmail", order.getCustomerEmail(), emailDto);
    }
    
    private String generateOrderStatusHtml(Order order, String status) {
        return String.format("""
            <html><body>
                <h2>Order Status Update</h2>
                <p>Your order #%s status is now: <strong>%s</strong></p>
                <p>Tracking: <a href='https://example.com/track/%s'>Track Here</a></p>
            </body></html>
            """, order.getId(), status, order.getId());
    }
}
```

---

## REST Endpoints (If Added in Future)

### Note: Current Implementation is Event-Driven Only

The EmailService is currently an event-driven consumer without REST endpoints. However, future enhancements could include:

```
GET  /health                    - Health check
GET  /metrics                   - Prometheus metrics
GET  /actuator/health          - Spring Boot actuator health
POST /admin/sendEmail           - Manual email sending (future)
GET  /admin/stats              - Email statistics (future)
```

---

## Rate Limiting (Future Enhancement)

```properties
# Proposed configuration
email.rate.limit.enabled=true
email.rate.limit.per.minute=100
email.rate.limit.per.hour=10000
email.rate.limit.action=queue  # queue or reject
```

---

## Dead Letter Queue (Future Enhancement)

```
sendEmail (main topic)
    ├─ Success → Process
    └─ Failure → sendEmail-dlq (dead letter queue)
    
DLQ Messages:
  - Invalid format
  - Repeated failures (10+ retries)
  - Permanent SMTP errors
```

---

**Last Updated**: May 16, 2026

*EmailServiceFeb25 - Event API Documentation*

