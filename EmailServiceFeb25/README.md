# EmailServiceFeb25
**Capstone Project of Backend Project Module (Scaler + Woolf)**

> 🔗 Quick navigation: [NAVIGATION.md](./NAVIGATION.md) — open this file to jump to sections and detailed docs.

---

## 📋 Table of Contents
1. [Quick Start](#quick-start)
2. [Project Overview](#project-overview)
3. [Architecture Highlights](#architecture-highlights)
4. [Technologies & Stack](#technologies--stack)
5. [Project Structure](#project-structure)
6. [Consumer Configuration](#consumer-configuration)
7. [Event Processing](#event-processing)
8. [Working Flow - Step by Step](#working-flow---step-by-step)
9. [Build, Run & Test](#build-run--test)
10. [Documentation Links](#documentation-links)
11. [Verification Checklist](#verification-checklist)

---

## 🚀 Quick Start

```powershell
# Navigate to the project
cd EmailServiceFeb25

# Configure Kafka and SMTP (edit application.properties)
$env:KAFKA_BROKER = "localhost:9092"
$env:SMTP_HOST = "smtp.gmail.com"

# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Access the service
# Base URL: http://localhost:8181 (health check)
# Kafka Topic: sendEmail (listens for events)
```

---

## 📖 Project Overview

**EmailServiceFeb25** is a comprehensive **event-driven microservice** designed for an e-commerce/SaaS platform that manages email notifications. It consumes email events from Kafka and sends emails using SMTP. This service is part of a larger microservices ecosystem where other services (like UserService) publish email events.

### Core Purpose:
- Asynchronous email event consumption from Kafka
- Email sending via SMTP (Gmail, custom SMTP servers)
- Event-driven architecture with scalable message processing
- Support for HTML and plain text emails
- Configurable SMTP authentication
- Kafka consumer group for distributed processing

### Key Features:
✅ Kafka consumer for "sendEmail" topic  
✅ SMTP email sending with authentication  
✅ HTML and plain text email support  
✅ Configurable email properties (host, port, authentication)  
✅ Event deserialization from JSON  
✅ Jackson ObjectMapper for message serialization  
✅ Lombok for reducing boilerplate code  
✅ Spring Boot 3.5.4 with Java 24  
✅ Production-ready email utility class  
✅ Integration with UserService and other microservices  

---

## 🏗️ Architecture Highlights

### Event-Driven Architecture

```
┌──────────────────────────────────────────────────────────┐
│              External Services (UserService, etc.)        │
│         (Publish email events to Kafka)                   │
└────────┬─────────────────────────────────────────────────┘
         │ Email Event
         │ {email, subject, body}
         ▼
┌──────────────────────────────────────────────────────────┐
│           Kafka Broker                                    │
│           Topic: "sendEmail"                              │
│           Group: "emailService"                           │
└────────┬─────────────────────────────────────────────────┘
         │ Message
         ▼
┌──────────────────────────────────────────────────────────┐
│        CONSUMER LAYER (@Component)                        │
│        SendEmailEventConsumer                             │
│  (@KafkaListener annotation for topic subscription)       │
└────────┬─────────────────────────────────────────────────┘
         │
         ▼
┌──────────────────────────────────────────────────────────┐
│     MESSAGE PROCESSING (handleSendEmailEvent)             │
│  - Deserialize JSON to SendEmailDto                       │
│  - Extract email, subject, body                           │
│  - Validate email address                                 │
└────────┬─────────────────────────────────────────────────┘
         │
         ▼
┌──────────────────────────────────────────────────────────┐
│     SMTP CONFIGURATION                                    │
│  - Create Session with SMTP properties                    │
│  - Set authentication credentials                         │
│  - Configure TLS/SSL encryption                           │
└────────┬─────────────────────────────────────────────────┘
         │
         ▼
┌──────────────────────────────────────────────────────────┐
│     EMAIL UTILITY LAYER (EmailUtil)                       │
│  - Create MIME message                                    │
│  - Set headers (HTML, charset, encoding)                  │
│  - Configure sender, recipient, subject, body             │
│  - Send via SMTP Transport                                │
└────────┬─────────────────────────────────────────────────┘
         │
         ▼
┌──────────────────────────────────────────────────────────┐
│        SMTP Server (gmail.com, custom server)             │
│        Sends email to recipient                           │
└──────────────────────────────────────────────────────────┘
```

### Design Patterns Used
- **Event-Driven Pattern**: Kafka for asynchronous communication
- **Consumer Pattern**: KafkaListener for event consumption
- **Utility Pattern**: EmailUtil for reusable email sending logic
- **Data Transfer Pattern**: DTOs for message serialization
- **Singleton Pattern**: Spring components as singletons
- **Decorator Pattern**: MIME headers for email formatting

---

## 🛠️ Technologies & Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 24 |
| **Framework** | Spring Boot | 3.5.4 |
| **Messaging** | Apache Kafka | 3.x+ |
| **Email Protocol** | SMTP | Standard |
| **Email Library** | JavaMail (javax.mail) | 1.5.5 |
| **Serialization** | Jackson | 2.x+ |
| **Utilities** | Lombok | 1.18.x+ |
| **Build Tool** | Maven | 3.6+ |
| **Testing** | JUnit 5, Mockito | 3.5.4 |
| **Container** | Spring Kafka Test | 3.x+ |

---

## 📁 Project Structure

```
EmailServiceFeb25/
├── src/
│   ├── main/
│   │   ├── java/com/example/emailservicefeb25/
│   │   │   ├── EmailServiceFeb25Application.java         (Main entry point)
│   │   │   ├── consumers/
│   │   │   │   └── SendEmailEventConsumer.java          (Kafka listener)
│   │   │   ├── dtos/
│   │   │   │   └── SendEmailDto.java                    (Email event DTO)
│   │   │   └── utils/
│   │   │       └── EmailUtil.java                       (Email sending utility)
│   │   └── resources/
│   │       ├── application.properties                    (Configuration file)
│   │       ├── static/                                   (Static resources)
│   │       └── templates/                                (Template files)
│   └── test/
│       └── java/com/example/emailservicefeb25/
│           └── (Unit and integration tests)
├── pom.xml                                               (Maven configuration)
├── mvnw & mvnw.cmd                                      (Maven wrapper)
├── README.md                                             (This file)
├── NAVIGATION.md                                         (Navigation guide)
├── docs/                                                 (Detailed documentation)
│   ├── ARCHITECTURE.md
│   ├── DIAGRAMS.md
│   ├── CONFIGURATION.md
│   ├── API_DOCUMENTATION.md
│   ├── WORKING_FLOW.md
│   └── INDEX.md
└── target/                                               (Build output)
```

---

## ⚙️ Consumer Configuration

### Kafka Consumer Properties

**application.properties:**
```properties
spring.application.name=EmailServiceFeb25
server.port=8181

# Kafka Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=emailService
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*
```

### SMTP Configuration

**SendEmailEventConsumer.java:**
```java
Properties props = new Properties();
props.put("mail.smtp.host", "smtp.gmail.com");      // SMTP Host
props.put("mail.smtp.port", "587");                 // TLS Port
props.put("mail.smtp.auth", "true");                // Enable authentication
props.put("mail.smtp.starttls.enable", "true");     // Enable STARTTLS

Authenticator auth = new Authenticator() {
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication("your-email@gmail.com", "your-app-password");
    }
};

Session session = Session.getInstance(props, auth);
```

---

## 📬 Event Processing

### SendEmailDto Structure

```java
public class SendEmailDto {
    private String email;         // Recipient email address
    private String subject;       // Email subject
    private String body;          // Email body (HTML or plain text)
}
```

### Kafka Message Format

**Topic: sendEmail**
```json
{
  "email": "recipient@example.com",
  "subject": "Welcome to Our Platform",
  "body": "<html><body><h1>Welcome!</h1><p>Thank you for signing up.</p></body></html>"
}
```

---

## 🔄 Working Flow - Step by Step

### Complete Email Event Flow Diagram

```
┌────────────────────────────────────────┐
│ Other Microservice (e.g., UserService) │
│ Publishes Email Event to Kafka         │
│ Topic: "sendEmail"                     │
└────────┬─────────────────────────────┘
         │ JSON Message
         │ {email, subject, body}
         ▼
┌────────────────────────────────────────┐
│        Kafka Broker                     │
│        Topic: sendEmail                │
│        Group: emailService             │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Spring Kafka Consumer                   │
│ @KafkaListener(topics = "sendEmail")   │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ SendEmailEventConsumer                 │
│ handleSendEmailEvent() method          │
│ Receives String message from Kafka     │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ JSON Deserialization                    │
│ ObjectMapper.readValue() to SendEmailDto│
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Extract Email Properties                │
│ - toEmail = emailDto.getEmail()        │
│ - subject = emailDto.getSubject()      │
│ - body = emailDto.getBody()            │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Create SMTP Session                     │
│ - Set mail.smtp.host = smtp.gmail.com  │
│ - Set mail.smtp.port = 587 (TLS)       │
│ - Create Authenticator with credentials│
│ - Session.getInstance(props, auth)     │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Create MIME Message                     │
│ - Set From: no_reply@example.com       │
│ - Set To: recipient email              │
│ - Set Subject: email subject           │
│ - Set Body: HTML content               │
│ - Set Headers: Content-Type, Encoding  │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Send Email via SMTP                     │
│ Transport.send(message)                │
│ Connection to SMTP server established  │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Email Delivered Successfully            │
│ Recipient receives email in inbox      │
└────────────────────────────────────────┘
```

---

## 🏗️ Build, Run & Test

### Prerequisites
- JDK 24+ installed
- Maven 3.6+ (or use embedded `mvnw`)
- Apache Kafka running locally or accessible
- SMTP server credentials (Gmail or custom)

### Build Steps

```powershell
# 1. Navigate to project directory
cd EmailServiceFeb25

# 2. Configure Kafka and SMTP (edit application.properties)
# spring.kafka.bootstrap-servers=localhost:9092
# Update SendEmailEventConsumer.java with valid SMTP credentials

# 3. Start Kafka (if running locally)
# Windows: bin\windows\kafka-server-start.bat config\server.properties
# Linux: bin/kafka-server-start.sh config/server.properties

# 4. Create Kafka Topic (optional, auto-created on first message)
# kafka-topics.bat --create --topic sendEmail --bootstrap-server localhost:9092

# 5. Clean and build (skip tests)
./mvnw clean package -DskipTests

# 6. Build with tests
./mvnw clean package

# View build output
# Build artifacts: target/EmailServiceFeb25-0.0.1-SNAPSHOT.jar
```

### Run Application

```powershell
# Option 1: Maven plugin
./mvnw spring-boot:run

# Option 2: JAR execution
java -jar target/EmailServiceFeb25-0.0.1-SNAPSHOT.jar

# Option 3: IDE (IntelliJ/Eclipse)
# Right-click EmailServiceFeb25Application.java → Run
```

### Run Tests

```powershell
# All tests
./mvnw test

# Single test class
./mvnw test -Dtest=EmailServiceFeb25ApplicationTests

# With coverage report
./mvnw clean test jacoco:report
```

### Access Application

- **Base URL**: http://localhost:8181
- **Health Check**: http://localhost:8181/actuator/health
- **Kafka Topic**: sendEmail (consumed by the service)
- **Consumer Group**: emailService

---

## 📚 Documentation Links

Detailed documentation is available in the `docs/` folder:

- **[ARCHITECTURE.md](docs/ARCHITECTURE.md)** - Detailed architecture, design patterns, and component interactions
- **[DIAGRAMS.md](docs/DIAGRAMS.md)** - Comprehensive ASCII and PlantUML diagrams (sequence, class, component)
- **[CONFIGURATION.md](docs/CONFIGURATION.md)** - SMTP and Kafka configuration guide
- **[API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md)** - Event API reference and message formats
- **[WORKING_FLOW.md](docs/WORKING_FLOW.md)** - Detailed working flow with sequence diagrams
- **[INDEX.md](docs/INDEX.md)** - Documentation index and navigation guide

---

## ✅ Verification Checklist (for Semester Submission)

Before submitting your project report, verify:

- [ ] Project builds successfully → `./mvnw clean package`
- [ ] Kafka broker is running on localhost:9092
- [ ] Application starts without errors → `./mvnw spring-boot:run`
- [ ] All unit and integration tests PASS → `./mvnw test`
- [ ] Kafka consumer properly configured
  - [ ] Consumer group: emailService
  - [ ] Topic subscription: sendEmail
  - [ ] Auto offset reset: earliest
- [ ] SMTP configuration correct
  - [ ] Host: smtp.gmail.com (or custom)
  - [ ] Port: 587 (TLS)
  - [ ] Authentication enabled
  - [ ] Credentials valid
- [ ] Email sending working correctly
  - [ ] MIME message created properly
  - [ ] Headers set correctly (HTML, charset, encoding)
  - [ ] Email successfully transmitted via SMTP
- [ ] Event deserialization working
  - [ ] JSON to SendEmailDto conversion successful
  - [ ] ObjectMapper properly configured
- [ ] Integration with UserService verified
  - [ ] UserService publishes sendEmail events
  - [ ] EmailService receives and processes events
  - [ ] Emails delivered successfully
- [ ] Spring Kafka integration working
- [ ] Lombok annotations functioning
- [ ] Jackson serialization/deserialization working
- [ ] Source code is clean, well-commented, follows naming conventions
- [ ] README.md updated with working flow (✓ Done)
- [ ] Documentation folder with diagrams created (✓ Done)
- [ ] Application accessible at http://localhost:8181

---

## 📞 Notes & References

### Kafka Configuration
Update `application.properties` to configure Kafka connection:
```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=emailService
spring.kafka.consumer.auto-offset-reset=earliest
```

### SMTP Configuration
Update `SendEmailEventConsumer.java` with valid SMTP credentials:
```java
Authenticator auth = new Authenticator() {
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication("your-email@gmail.com", "your-app-password");
    }
};
```

### Key Features Implementation

| Feature | Files |
|---------|-------|
| Kafka consumption | `SendEmailEventConsumer.java`, `@KafkaListener` |
| Event deserialization | `SendEmailEventConsumer.handleSendEmailEvent()` |
| Email sending | `EmailUtil.sendEmail()` |
| SMTP configuration | `SendEmailEventConsumer.handleSendEmailEvent()` |
| Email event structure | `SendEmailDto.java` |
| Message processing | `SendEmailEventConsumer.java` |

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
./mvnw test -Dtest=EmailServiceFeb25ApplicationTests  # Run specific test

# Kafka Commands (Windows)
# Start Kafka
bin\windows\kafka-server-start.bat config\server.properties

# Create Topic
kafka-topics.bat --create --topic sendEmail --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

# Produce Test Message
kafka-console-producer.bat --broker-list localhost:9092 --topic sendEmail
# Then type: {"email":"test@example.com","subject":"Test","body":"<h1>Test Email</h1>"}

# Consume Messages
kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic sendEmail --from-beginning
```

---

**Good luck with your semester submission! 🎓**

*Last Updated: May 16, 2026*
