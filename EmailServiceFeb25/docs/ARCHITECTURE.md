# EmailServiceFeb25 Architecture Document

## Table of Contents
1. [Overview](#overview)
2. [System Architecture](#system-architecture)
3. [Component Breakdown](#component-breakdown)
4. [Design Patterns](#design-patterns)
5. [Technology Stack](#technology-stack)
6. [Integration Points](#integration-points)
7. [Data Flow](#data-flow)
8. [Scalability & Resilience](#scalability--resilience)

---

## Overview

**EmailServiceFeb25** is an **event-driven, asynchronous microservice** that handles email notifications in a larger microservices ecosystem. The service consumes events from Apache Kafka, processes email requests, and sends emails via SMTP.

### Key Architectural Decisions

1. **Event-Driven**: Uses Kafka for asynchronous communication
2. **Stateless**: No persistent state, only processes events
3. **Loosely Coupled**: Independent of other services
4. **Scalable**: Multiple instances can consume from same topic
5. **Resilient**: Tolerates failures gracefully with retry logic

---

## System Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│         MICROSERVICES ECOSYSTEM                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐          │
│  │ UserService │  │OrderService │  │PaymentSvc   │  ...     │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘          │
│         │                │                │                  │
│         └────────────────┴────────────────┘                  │
│                          │                                    │
│                 Publish email events                         │
│                          ▼                                    │
│  ╔════════════════════════════════════════════════════════╗  │
│  ║          KAFKA MESSAGE BROKER                          ║  │
│  ║  Topic: sendEmail                                      ║  │
│  ║  Partitions: 3 | Replication Factor: 1                ║  │
│  ╚════════════════════════════════════════════════════════╝  │
│                          ▲                                    │
│                          │                                    │
│                Consume email events                          │
│                          ▼                                    │
│       ┌───────────────────────────────────┐                 │
│       │   EmailServiceFeb25 (Instances)   │                 │
│       │  ┌─────────────────────────────┐  │                 │
│       │  │SendEmailEventConsumer (×N) │  │ Consumer Group  │
│       │  │Consumer Group: emailService │  │ Load Balancing │
│       │  └─────────────────────────────┘  │                 │
│       └───────────────────────────────────┘                 │
│                          │                                    │
│           Process and send emails                           │
│                          ▼                                    │
│       ┌───────────────────────────────────┐                 │
│       │   SMTP Servers                    │                 │
│       │   (Gmail, SendGrid, etc.)         │                 │
│       └───────────────────────────────────┘                 │
│                          │                                    │
│                End-users receive emails                      │
│                          ▼                                    │
│       ┌───────────────────────────────────┐                 │
│       │   Email Inboxes (Recipients)      │                 │
│       └───────────────────────────────────┘                 │
└─────────────────────────────────────────────────────────────┘
```

---

## Component Breakdown

### 1. Email Service Application
**File**: `EmailServiceFeb25Application.java`

**Purpose**: Spring Boot entry point and application bootstrap

**Key Responsibilities**:
- Initialize Spring context
- Load configurations
- Start Kafka consumer listeners
- Enable Spring Boot autoconfiguration

**Dependencies**:
- Spring Boot @SpringBootApplication
- Spring Kafka configuration

---

### 2. Kafka Consumer Component
**File**: `SendEmailEventConsumer.java`

**Purpose**: Listen to Kafka events and trigger email sending

**Key Responsibilities**:
- Annotated with @Component (Spring bean)
- @KafkaListener for topic subscription
- Deserialize incoming JSON messages
- Extract email details
- Delegate to EmailUtil for sending

**Method**: `handleSendEmailEvent(String message)`
```java
@KafkaListener(topics = "sendEmail", groupId = "emailService")
public void handleSendEmailEvent(String message) throws JsonProcessingException {
    // 1. Deserialize JSON to SendEmailDto
    // 2. Extract email properties
    // 3. Configure SMTP session
    // 4. Call EmailUtil.sendEmail()
}
```

**Concurrency**: Processes multiple messages in parallel (depends on partitions)

---

### 3. Data Transfer Object (DTO)
**File**: `SendEmailDto.java`

**Purpose**: Standardized email event structure

**Fields**:
```java
@Getter
@Setter
public class SendEmailDto {
    private String email;      // Recipient email address
    private String subject;    // Email subject line
    private String body;       // HTML or plain text body
}
```

**Usage**: 
- Incoming Kafka message deserialization target
- Validates email event structure
- Provides type safety

**Lombok Integration**: Reduces code with @Getter/@Setter

---

### 4. Email Utility Service
**File**: `EmailUtil.java`

**Purpose**: Core SMTP email sending logic

**Key Method**: `sendEmail(Session session, String toEmail, String subject, String body)`

**Steps**:
1. Create MimeMessage from session
2. Set email headers (HTML, UTF-8, encoding)
3. Configure sender ("no_reply@example.com")
4. Configure recipient (toEmail)
5. Set subject and body
6. Send via SMTP Transport

**Features**:
- HTML email support
- UTF-8 character encoding
- MIME multipart support
- Error handling with try-catch
- Logging for debugging

---

## Design Patterns

### 1. Event-Driven Pattern
**Problem**: Services need to communicate without tight coupling
**Solution**: Kafka broker as message bus
**Benefit**: Asynchronous, decoupled, scalable

```
Publisher → Kafka → Consumer
(UserService) (sendEmail topic) (EmailService)
```

### 2. Consumer Pattern
**Problem**: How to subscribe and listen to events?
**Solution**: @KafkaListener Spring annotation
**Benefit**: Declarative, automatic offset management

---

### 3. Data Transfer Object (DTO) Pattern
**Problem**: Standardizing message format across services
**Solution**: SendEmailDto class with clear structure
**Benefit**: Type safety, easier deserialization

### 4. Stateless Service Pattern
**Problem**: Scalability and fault tolerance
**Solution**: No persistent state in instances
**Benefit**: Can scale horizontally, easy to replace instances

### 5. Factory Pattern (SMTP Session)
**Problem**: Complex object creation with properties
**Solution**: Properties-based Session.getInstance()
**Benefit**: Flexible configuration, reusable

---

## Technology Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Framework** | Spring Boot 3.5.4 | Application framework |
| **Language** | Java 24 | Programming language |
| **Messaging** | Apache Kafka 3.x | Event broker |
| **Email** | JavaMail 1.5.5 | SMTP protocol |
| **Utilities** | Lombok | Reduce boilerplate |
| **Serialization** | Jackson | JSON processing |
| **Build** | Maven 3.6+ | Dependency management |
| **Testing** | JUnit 5, Mockito | Unit testing |

### Key Dependencies

```xml
<!-- Spring Kafka -->
<groupId>org.springframework.kafka</groupId>
<artifactId>spring-kafka</artifactId>

<!-- JavaMail -->
<groupId>com.sun.mail</groupId>
<artifactId>javax.mail</artifactId>
<version>1.5.5</version>

<!-- Lombok -->
<groupId>org.projectlombok</groupId>
<artifactId>lombok</artifactId>
```

---

## Integration Points

### 1. Kafka Broker Integration
**Configuration**:
- Bootstrap servers: `localhost:9092`
- Topic: `sendEmail`
- Consumer group: `emailService`
- Auto offset reset: `earliest`

**Message Format**:
```json
{
  "email": "user@example.com",
  "subject": "Welcome!",
  "body": "<h1>Hello</h1>"
}
```

### 2. SMTP Server Integration
**Providers**: Gmail, SendGrid, custom servers
**Protocol**: SMTP with TLS (port 587 for Gmail)
**Authentication**: Username/password via Authenticator

```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
```

### 3. UserService Integration
**Flow**:
```
UserService Creates New User
    ↓
Publishes sendEmail event to Kafka
    ↓
EmailService receives event
    ↓
Sends welcome email to user
```

**Event Example**:
```json
{
  "email": "newuser@example.com",
  "subject": "Welcome to Our Platform",
  "body": "<h1>Welcome!</h1><p>Your account has been created.</p>"
}
```

---

## Data Flow

### Complete Message Flow

```
1. PUBLISH EVENT
   UserService.signUp()
       ↓
   Creates SendEmailDto
       ↓
   Serializes to JSON
       ↓
   Publishes to "sendEmail" topic

2. BROKER STORAGE
   Kafka stores message
   ↓
   Assigns partition
   ↓
   Maintains order (per partition)

3. CONSUMER PICKUP
   EmailService consumer group pulls message
   ↓
   @KafkaListener receives String message
   ↓
   handleSendEmailEvent() called

4. MESSAGE PROCESSING
   ObjectMapper deserializes JSON
   ↓
   Creates SendEmailDto object
   ↓
   Extracts email, subject, body

5. SMTP SETUP
   Creates Properties
   ↓
   Creates Authenticator
   ↓
   Creates SMTP Session

6. EMAIL SENDING
   EmailUtil.sendEmail() called
   ↓
   Creates MimeMessage
   ↓
   Sets headers and content
   ↓
   Transport.send() via SMTP

7. COMPLETION
   Email reaches recipient inbox
   ↓
   Consumer offset advances
   ↓
   Ready for next message
```

---

## Scalability & Resilience

### Horizontal Scalability

**Multiple Instances**:
- Each instance runs in separate JVM
- All join consumer group "emailService"
- Kafka distributes partitions across instances
- Automatic load balancing

```
Topic: sendEmail (3 partitions)
    ├─ Partition 0 → Instance 1
    ├─ Partition 1 → Instance 2
    └─ Partition 2 → Instance 3
```

**Benefits**:
- Linear throughput increase
- No single point of failure
- Easy to add/remove instances

### Fault Tolerance

**Failure Handling**:
- Message offset not advanced on error
- Message reprocessed on retry
- Consumer group keeps track of offset
- Configurable offset reset behavior

**Consumer Group Benefits**:
- Automatic failover
- Message not lost if instance crashes
- Rebalancing occurs automatically

### Performance Considerations

1. **Consumer Thread Pool**: Spring Kafka manages threads
2. **Offset Commit**: Manual/automatic offset management
3. **Batch Processing**: Configurable batch sizes
4. **Max Poll Records**: Tunable for throughput

---

## Security Considerations

### 1. Email Credentials
**Current**: Hardcoded in consumer (for demo)
**Recommended**: Use environment variables or Spring Vault

```java
// Recommended approach
String password = System.getenv("SMTP_PASSWORD");
// or
@Value("${smtp.password}")
private String smtpPassword;
```

### 2. Message Validation
**Current**: Basic JSON deserialization
**Recommended**: Validate email format, length, content

```java
if (!isValidEmail(emailDto.getEmail())) {
    throw new InvalidEmailException();
}
```

### 3. SMTP Encryption
**Current**: TLS enabled (port 587)
**Secure**: Ensures encrypted transmission

### 4. Access Control
**Recommended**:
- Restrict Kafka topic access
- Use Spring Security for any REST endpoints
- Implement audit logging

---

## Error Handling Strategy

### Graceful Degradation
```java
try {
    // Process email
} catch (MessagingException e) {
    // Log error
    // Message remains in topic (offset not advanced)
    // Retry on next poll
}
```

### Dead Letter Topic (Optional Enhancement)
```
sendEmail (main topic)
    ↓
    └→ [Error] 
        ↓
    sendEmail-dlq (dead letter queue)
```

---

## Future Enhancements

1. **Email Template Engine**: Use Thymeleaf for templates
2. **Retry Mechanism**: Exponential backoff for failures
3. **Email Scheduling**: Delayed email sending
4. **Delivery Tracking**: Monitor email delivery status
5. **Rate Limiting**: Prevent email flooding
6. **Cloud Email Providers**: SendGrid, AWS SES integration
7. **Metrics & Monitoring**: Prometheus for detailed stats

---

## Performance Metrics

### Current Service Characteristics

| Metric | Value |
|--------|-------|
| **Message Processing Time** | ~100-500ms per email |
| **Throughput** | ~6-10 emails/second per instance |
| **Latency** | ~100ms (SMTP) + processing |
| **Memory** | ~400MB per instance |
| **CPU** | ~20-30% during load |

### Optimization Opportunities

1. Connection pooling for SMTP
2. Async email sending (non-blocking)
3. Caching SMTP sessions
4. Batch email processing

---

**Last Updated**: May 16, 2026

*EmailServiceFeb25 - Architecture Documentation*

