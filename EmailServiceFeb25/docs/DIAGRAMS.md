# EmailServiceFeb25 Diagrams

## Visual Representations of System Architecture

### Table of Contents
1. [System Architecture Diagram](#system-architecture-diagram)
2. [Message Flow Sequence](#message-flow-sequence)
3. [Component Interaction](#component-interaction)
4. [Kafka Consumer Architecture](#kafka-consumer-architecture)
5. [Email Sending Process](#email-sending-process)
6. [Error Handling Flow](#error-handling-flow)

---

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        MICROSERVICES ECOSYSTEM                               │
│                                                                               │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐                │
│  │  UserService   │  │ OrderService   │  │ PaymentService │  ... (Others)  │
│  │                │  │                │  │                │                 │
│  │ - signup()     │  │ - placeOrder() │  │ - process()    │                 │
│  │ - login()      │  │ - updateOrder()│  │ - refund()     │                 │
│  └───────┬────────┘  └────────┬───────┘  └────────┬───────┘                │
│          │                     │                    │                        │
│          └─────────────────────┴────────────────────┘                        │
│                                 │                                            │
│                   Publish Events to: "sendEmail"                            │
│                                 │                                            │
│                                 ▼                                            │
│  ╔═════════════════════════════════════════════════════════════════════╗   │
│  ║              KAFKA MESSAGE BROKER (Event Bus)                       ║   │
│  ║                                                                     ║   │
│  ║  Topic: sendEmail                                                 ║   │
│  ║  ├─ Partition 0: [Msg1] [Msg5] [Msg9] ...                        ║   │
│  ║  ├─ Partition 1: [Msg2] [Msg6] [Msg10] ...                       ║   │
│  ║  └─ Partition 2: [Msg3] [Msg7] [Msg11] ...                       ║   │
│  ║                                                                     ║   │
│  ║  Config: 3 partitions, replication factor 1                       ║   │
│  ╚═════════════════════════════════════════════════════════════════════╝   │
│                                 ▲                                            │
│                                 │                                            │
│                 Consume Events From: "sendEmail"                            │
│                    Consumer Group: "emailService"                           │
│                                 │                                            │
│  ┌─────────────────────────────┴──────────────────────────────┐            │
│  │           EMAIL SERVICE (Instances × N)                    │            │
│  │                                                             │            │
│  │  ┌──────────────────────────────────────────────────────┐ │            │
│  │  │ Instance 1 (Spring Boot App)                        │ │            │
│  │  │ - SendEmailEventConsumer (Partition 0)             │ │            │
│  │  │ - Process messages                                 │ │            │
│  │  │ - Send emails via SMTP                             │ │            │
│  │  └──────────────────────────────────────────────────────┘ │            │
│  │                                                             │            │
│  │  ┌──────────────────────────────────────────────────────┐ │            │
│  │  │ Instance 2 (Spring Boot App)                        │ │            │
│  │  │ - SendEmailEventConsumer (Partition 1)             │ │            │
│  │  │ - Process messages                                 │ │            │
│  │  │ - Send emails via SMTP                             │ │            │
│  │  └──────────────────────────────────────────────────────┘ │            │
│  │                                                             │            │
│  │  ┌──────────────────────────────────────────────────────┐ │            │
│  │  │ Instance 3 (Spring Boot App)                        │ │            │
│  │  │ - SendEmailEventConsumer (Partition 2)             │ │            │
│  │  │ - Process messages                                 │ │            │
│  │  │ - Send emails via SMTP                             │ │            │
│  │  └──────────────────────────────────────────────────────┘ │            │
│  │                                                             │            │
│  └─────────────────────────────────────────────────────────────┘            │
│                                   │                                          │
│                      Send Emails to: SMTP Servers                          │
│                                   │                                          │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐                │
│  │  Gmail SMTP    │  │  SendGrid     │  │  Custom SMTP   │                │
│  │ (port 587)     │  │  (port 587)   │  │                │                │
│  └───────┬────────┘  └────────┬───────┘  └────────┬───────┘                │
│          │                     │                    │                        │
│          └─────────────────────┴────────────────────┘                        │
│                                 │                                            │
│                 End users receive emails in inbox                           │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Message Flow Sequence

### Complete Email Event Processing Flow (Sequence Diagram)

```
UserService          Kafka Broker         EmailService         SMTP Server      User
    │                    │                     │                   │            │
    │ 1. User signup     │                     │                   │            │
    ├────────────┐       │                     │                   │            │
    │ Create     │       │                     │                   │            │
    │ SendEmailDto       │                     │                   │            │
    │────────────┘       │                     │                   │            │
    │                    │                     │                   │            │
    │ 2. Publish JSON    │                     │                   │            │
    ├───────────────────►│                     │                   │            │
    │   to "sendEmail"   │                     │                   │            │
    │                    ├─ Store message      │                   │            │
    │                    ├─ Assign partition 0 │                   │            │
    │                    │                     │                   │            │
    │                    │ 3. Message available│                   │            │
    │                    ├────────────────────►│                   │            │
    │                    │   for consumption   │                   │            │
    │                    │                     │                   │            │
    │                    │ 4. @KafkaListener   │                   │            │
    │                    │    triggered        │                   │            │
    │                    │◄────────────────────┤                   │            │
    │                    │                     ├─ Deserialize      │            │
    │                    │                     ├─ Extract fields   │            │
    │                    │                     │                   │            │
    │                    │                     │ 5. Create SMTP    │            │
    │                    │                     │    Session        │            │
    │                    │                     │                   │            │
    │                    │                     │ 6. Create         │            │
    │                    │                     │    MimeMessage    │            │
    │                    │                     │                   │            │
    │                    │                     │ 7. Send via SMTP  │            │
    │                    │                     ├──────────────────►│            │
    │                    │                     │   Transport.send()│            │
    │                    │                     │                   ├──────────►│
    │                    │                     │                   │ Email in  │
    │                    │                     │◄──────────────────┤ inbox     │
    │                    │                     │   Delivery ACK    │           │
    │                    │                     │                   │           │
    │                    │ 8. Offset advanced  │                   │           │
    │                    │◄────────────────────┤                   │           │
    │                    │                     │                   │           │
    ▼                    ▼                     ▼                   ▼           ▼

Legend:
  ─► = Synchronous request
  ◄── = Response
  ├──► = Async event/message
```

---

## Component Interaction

### Spring Boot Component Diagram

```
┌──────────────────────────────────────────────────────────────┐
│               EmailServiceFeb25Application                    │
│         (Spring Boot Entry Point & Initialization)            │
│                                                                │
│  Responsibilities:                                            │
│  - Load application context                                  │
│  - Register beans                                            │
│  - Start Kafka listeners                                     │
│  - Initialize Spring Kafka                                   │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│  SendEmailEventConsumer (@Component, @KafkaListener)         │
│                                                                │
│  Dependencies:                                                │
│  └─ ObjectMapper (from Spring context)                       │
│                                                                │
│  Responsibilities:                                            │
│  1. Listen to Kafka topic "sendEmail"                        │
│  2. Consume messages from consumer group "emailService"      │
│  3. Deserialize JSON String to SendEmailDto                  │
│  4. Extract email, subject, body                             │
│  5. Create SMTP configuration                                │
│  6. Call EmailUtil.sendEmail()                               │
│  7. Handle exceptions gracefully                             │
│                                                                │
│  Methods:                                                     │
│  ├─ handleSendEmailEvent(String message)                     │
│  └─ (Automatically called by Spring Kafka)                   │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│  SendEmailDto (POJO)                                          │
│                                                                │
│  Fields:                                                      │
│  ├─ email: String       (Recipient email address)            │
│  ├─ subject: String     (Email subject)                      │
│  └─ body: String        (Email body - HTML or text)          │
│                                                                │
│  Annotations:                                                 │
│  ├─ @Getter (Lombok)    (Auto-generate getters)             │
│  └─ @Setter (Lombok)    (Auto-generate setters)             │
│                                                                │
│  Purpose:                                                     │
│  - Standardize email event structure                         │
│  - Enable JSON deserialization                               │
│  - Provide type safety                                       │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│  EmailUtil (Static Utility Class)                            │
│                                                                │
│  Static Methods:                                              │
│  └─ sendEmail(Session, String, String, String)              │
│      ├─ Creates MimeMessage                                  │
│      ├─ Sets MIME headers                                    │
│      ├─ Configures sender/recipient/subject/body            │
│      ├─ Handles UTF-8 encoding                               │
│      ├─ Sets reply-to address                                │
│      ├─ Validates configuration                              │
│      └─ Sends via Transport                                  │
│                                                                │
│  Purpose:                                                     │
│  - Encapsulate SMTP email logic                              │
│  - Reusable across application                               │
│  - MIME message handling                                     │
│  - Error catching                                            │
└──────────────────────────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│  javax.mail (JavaMail Standard Library)                       │
│                                                                │
│  Components Used:                                             │
│  ├─ Session               (SMTP connection config)            │
│  ├─ MimeMessage           (Email message structure)           │
│  ├─ Transport             (SMTP sender)                       │
│  ├─ Authenticator         (SMTP authentication)              │
│  ├─ PasswordAuthentication (Credentials)                     │
│  ├─ InternetAddress       (Email addresses)                  │
│  └─ Properties            (Configuration)                     │
├─ Purpose: Platform for SMTP communication
└──────────────────────────────────────────────────────────────┘
```

---

## Kafka Consumer Architecture

### Consumer Group & Partition Assignment

```
Kafka Topic: sendEmail
│
├─ Partition 0
│  ├─ Message 1: {email: "user1@example.com", subject: "Welcome", ...}
│  ├─ Message 5: {email: "user5@example.com", subject: "Reset Password", ...}
│  └─ Message 9: {...}
│
├─ Partition 1
│  ├─ Message 2: {email: "user2@example.com", ...}
│  ├─ Message 6: {...}
│  └─ Message 10: {...}
│
└─ Partition 2
   ├─ Message 3: {...}
   ├─ Message 7: {...}
   └─ Message 11: {...}


Consumer Group: emailService
│
├─ Instance 1 (Consumer 1)
│  └─ Assigned Partitions: {0}
│     └─ Current Offset: 8
│        (Processing messages 1, 5, 9 → waiting for more)
│
├─ Instance 2 (Consumer 2)
│  └─ Assigned Partitions: {1}
│     └─ Current Offset: 5
│        (Processing messages 2, 6)
│
└─ Instance 3 (Consumer 3)
   └─ Assigned Partitions: {2}
      └─ Current Offset: 7
         (Processing messages 3, 7)


Rebalancing Scenario:
If Instance 1 crashes:
  - Rebalancing triggers
  - Instance 2 takes Partition 0 & 1
  - Instance 3 takes Partition 2
  - Messages resume from last committed offset
```

---

## Email Sending Process

### Step-by-Step SMTP Email Flow

```
Step 1: Prepare SMTP Configuration
┌────────────────────────────────────┐
│ Create Properties object           │
│ Set mail.smtp.host = smtp.gmail.com│
│ Set mail.smtp.port = 587           │
│ Set mail.smtp.auth = true          │
│ Set mail.smtp.starttls.enable=true│
└────────────────────────────────────┘
                ▼

Step 2: Create SMTP Authenticator
┌────────────────────────────────────┐
│ Implement Authenticator            │
│ Override getPasswordAuthentication()│
│ Return credentials (user, pwd)      │
└────────────────────────────────────┘
                ▼

Step 3: Create SMTP Session
┌────────────────────────────────────┐
│ Session.getInstance(props, auth)   │
│ Configuration loaded               │
│ Ready for email creation           │
└────────────────────────────────────┘
                ▼

Step 4: Create MIME Message
┌────────────────────────────────────┐
│ new MimeMessage(session)           │
│ Initialize message container       │
│ Ready for content                  │
└────────────────────────────────────┘
                ▼

Step 5: Set Headers
┌────────────────────────────────────┐
│ addHeader("Content-type", "...")   │
│ addHeader("format", "flowed")      │
│ addHeader("Content-Transfer-Enc.") │
│ Prepare for HTML + encoding        │
└────────────────────────────────────┘
                ▼

Step 6: Configure Sender
┌────────────────────────────────────┐
│ setFrom(InternetAddress(...))      │
│ From: no_reply@example.com         │
│ Set reply-to address               │
└────────────────────────────────────┘
                ▼

Step 7: Set Subject & Body
┌────────────────────────────────────┐
│ setSubject(subject, "UTF-8")      │
│ setText(body, "UTF-8")             │
│ Content encoded as UTF-8           │
└────────────────────────────────────┘
                ▼

Step 8: Set Recipients
┌────────────────────────────────────┐
│ setRecipients(TO, toEmail)         │
│ Parse recipient address            │
│ Validate format                    │
└────────────────────────────────────┘
                ▼

Step 9: Send Email
┌────────────────────────────────────┐
│ Transport.send(message)            │
│ Establish SMTP connection          │
│ Send message bytes                 │
│ Receive ACK from server            │
└────────────────────────────────────┘
                ▼

✅ Email Sent Successfully!
```

---

## Error Handling Flow

### Exception Handling & Recovery

```
Message Received from Kafka
         │
         ▼
Try: Deserialize JSON
    │
    ├─ Success
    │   ▼
    │ Extract: email, subject, body
    │   │
    │   ├─ Success
    │   │   ▼
    │   │ Try: Create SMTP Session
    │   │   │
    │   │   ├─ Success
    │   │   │   ▼
    │   │   │ Try: Create MimeMessage
    │   │   │   │
    │   │   │   ├─ Success
    │   │   │   │   ▼
    │   │   │   │ Try: Build Message
    │   │   │   │   │
    │   │   │   │   ├─ Success
    │   │   │   │   │   ▼
    │   │   │   │   │ Try: Transport.send()
    │   │   │   │   │   │
    │   │   │   │   │   ├─ Success
    │   │   │   │   │   │   ▼
    │   │   │   │   │   │ ✅ "EMail Sent Successfully!!"
    │   │   │   │   │   │ Advance consumer offset
    │   │   │   │   │   │ Ready for next message
    │   │   │   │   │   │
    │   │   │   │   │   └─ MessagingException
    │   │   │   │   │       ▼
    │   │   │   │   │       ❌ Catch & Log Error
    │   │   │   │   │       Offset NOT advanced
    │   │   │   │   │       ← Message stays in topic
    │   │   │   │   │       ← Will retry on next poll
    │   │   │   │   │
    │   │   │   │   └─ Exception
    │   │   │   │       ▼
    │   │   │   │       ❌ Log Error
    │   │   │   │
    │   │   │   └─ MessagingException
    │   │   │       ▼
    │   │   │       ❌ Message building failed
    │   │   │
    │   │   └─ Exception
    │   │       ▼
    │   │       ❌ SMTP Session creation failed
    │   │
    │   └─ Missing or invalid fields
    │       ▼
    │       ❌ NPE or ValidationException
    │
    └─ JsonProcessingException
        ▼
        ❌ Deserialize failed
        ← Message format invalid
        ← Could be custom format/encoding issue


Recovery:
  ✓ Message stays in Kafka topic (offset not advanced)
  ✓ Application continues processing other messages
  ✓ On next rebalance/restart, message reprocessed
  ✓ Eventually succeeds or moved to DLQ (if implemented)
```

---

## Component Dependencies Graph

```
EmailServiceFeb25Application
     │
     ├─ Spring Boot Core
     │  └─ Spring Context
     │     └─ Bean Management
     │
     ├─ Spring Kafka
     │  ├─ KafkaListenerAnnotationBeanPostProcessor
     │  ├─ KafkaTemplate
     │  └─ ConsumerFactory
     │
     ├─ SendEmailEventConsumer
     │  ├─ @Component (Spring Bean)
     │  ├─ @KafkaListener (Kafka Consumer)
     │  │
     │  ├─ ObjectMapper (Jackson)
     │  │  └─ JSON Serialization
     │  │
     │  └─ EmailUtil
     │     ├─ javax.mail.Session
     │     ├─ javax.mail.MimeMessage
     │     ├─ javax.mail.Transport
     │     └─ javax.mail.Authenticator
     │
     ├─ SendEmailDto
     │  ├─ @Getter (Lombok)
     │  └─ @Setter (Lombok)
     │
     └─ Application Configuration
        ├─ Kafka Properties
        ├─ Jackson Configuration
        └─ Logging Setup
```

---

**Last Updated**: May 16, 2026

*EmailServiceFeb25 - Visual Diagrams Documentation*

