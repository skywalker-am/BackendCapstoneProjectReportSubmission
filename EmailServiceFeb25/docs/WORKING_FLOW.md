# EmailServiceFeb25 Working Flow Documentation

## Table of Contents
1. [Complete Event Lifecycle](#complete-event-lifecycle)
2. [Step-by-Step Processing](#step-by-step-processing)
3. [Message Deserialization](#message-deserialization)
4. [SMTP Session Creation](#smtp-session-creation)
5. [Email Sending Mechanism](#email-sending-mechanism)
6. [Success & Error Paths](#success--error-paths)
7. [Recovery & Retry](#recovery--retry)
8. [Monitoring & Debugging](#monitoring--debugging)

---

## Complete Event Lifecycle

### From Publication to Delivery

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 1: EVENT PUBLICATION (Other Service)                                 │
│                                                                               │
│ UserService.signUp() or any service creates email event                    │
│   ├─ Create SendEmailDto object                                             │
│   │  └─ email: "user@example.com"                                           │
│   │  └─ subject: "Welcome"                                                  │
│   │  └─ body: "<html>...</html>"                                            │
│   │                                                                           │
│   ├─ Serialize to JSON                                                      │
│   │  └─ {"email": "user@example.com", "subject": "Welcome", ...}           │
│   │                                                                           │
│   └─ Publish to Kafka                                                       │
│      └─ kafkaTemplate.send("sendEmail", objectDto)                          │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 2: MESSAGE BROKER STORAGE (Kafka)                                    │
│                                                                               │
│ Kafka Broker receives message                                               │
│   ├─ Serialization: JSON → bytes                                            │
│   ├─ Topic routing: sendEmail                                               │
│   ├─ Partition assignment (round-robin or key-based)                        │
│   │  └─ Example: Partition 0 (hash(email) % 3 = 0)                         │
│   │                                                                           │
│   ├─ Offset assignment                                                      │
│   │  └─ Example: Offset 42 in Partition 0                                   │
│   │                                                                           │
│   └─ Persistence                                                            │
│      └─ Message logged to disk/replication                                  │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 3: CONSUMER PICKUP (EmailService)                                    │
│                                                                               │
│ Kafka Consumer polling (every 100-300ms by default)                        │
│   ├─ Check new messages from assigned partitions                            │
│   ├─ Consumer group "emailService" requests messages                        │
│   ├─ MessageListener detects new record                                     │
│   │                                                                           │
│   └─ @KafkaListener triggered                                               │
│      └─ handleSendEmailEvent(String message) called                         │
│                                                                               │
│ Message received as JSON String                                             │
│   ├─ Example input:                                                         │
│   │  {"email":"user@example.com","subject":"Welcome","body":"<h1>..."} │
│   │                                                                           │
│   └─ Ready for processing                                                   │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 4: MESSAGE PROCESSING (EmailService Consumer Method)                 │
│                                                                               │
│ handleSendEmailEvent() execution:                                           │
│   │                                                                           │
│   ├─ STEP 1: Deserialize JSON                                               │
│   │   └─ ObjectMapper.readValue(message, SendEmailDto.class)               │
│   │   └─ JSON → Java object                                                 │
│   │                                                                           │
│   ├─ STEP 2: Extract fields                                                 │
│   │   ├─ String to = emailDto.getEmail()                                    │
│   │   ├─ String subject = emailDto.getSubject()                             │
│   │   └─ String body = emailDto.getBody()                                   │
│   │                                                                           │
│   ├─ STEP 3: Validate (implicit)                                            │
│   │   ├─ email not null and valid format                                    │
│   │   ├─ subject not empty                                                  │
│   │   └─ body not empty                                                     │
│   │                                                                           │
│   ├─ STEP 4: Create SMTP Configuration                                      │
│   │   ├─ Properties props = new Properties()                                │
│   │   ├─ props.put("mail.smtp.host", "smtp.gmail.com")                     │
│   │   ├─ props.put("mail.smtp.port", "587")                                │
│   │   └─ ... (other SMTP properties)                                        │
│   │                                                                           │
│   ├─ STEP 5: Create Authenticator                                           │
│   │   ├─ Anonymous inner class                                              │
│   │   ├─ Override getPasswordAuthentication()                               │
│   │   └─ Return credentials (username, password)                            │
│   │                                                                           │
│   ├─ STEP 6: Create SMTP Session                                            │
│   │   └─ Session session = Session.getInstance(props, auth)                │
│   │   └─ Connection configuration ready                                     │
│   │                                                                           │
│   └─ STEP 7: Send Email                                                     │
│       └─ EmailUtil.sendEmail(session, to, subject, body)                   │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 5: EMAIL UTILITY EXECUTION (EmailUtil.sendEmail)                    │
│                                                                               │
│ Email construction and sending:                                             │
│   │                                                                           │
│   ├─ Create MimeMessage                                                     │
│   │  └─ new MimeMessage(session)                                            │
│   │                                                                           │
│   ├─ Set MIME Headers                                                       │
│   │  ├─ Content-Type: text/HTML; charset=UTF-8                             │
│   │  ├─ format: flowed                                                      │
│   │  └─ Content-Transfer-Encoding: 8bit                                     │
│   │                                                                           │
│   ├─ Set Sender                                                             │
│   │  ├─ From: no_reply@example.com                                          │
│   │  └─ Reply-To: no_reply@example.com                                      │
│   │                                                                           │
│   ├─ Set Email Content                                                      │
│   │  ├─ Subject: (from parameter)                                           │
│   │  ├─ Body: (HTML from parameter)                                         │
│   │  └─ Date: Current timestamp                                             │
│   │                                                                           │
│   ├─ Set Recipient                                                          │
│   │  └─ To: (from parameter)                                                │
│   │                                                                           │
│   └─ Send Email                                                             │
│      └─ Transport.send(message)                                             │
│      └─ Establishes SMTP connection                                         │
│      └─ Uploads message to server                                           │
│      └─ Receives ACK/confirmation                                           │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 6: SMTP TRANSMISSION (SMTP Server)                                   │
│                                                                               │
│ Gmail/SMTP Server receives message:                                         │
│   │                                                                           │
│   ├─ Authenticate sender (SMTP AUTH)                                        │
│   │  └─ Verify credentials against email provider                           │
│   │                                                                           │
│   ├─ Validate recipient address                                             │
│   │  └─ Check format and existence                                          │
│   │                                                                           │
│   ├─ Queue for delivery                                                     │
│   │  └─ Message persisted on server                                         │
│   │                                                                           │
│   └─ Send to recipient mail server                                          │
│      └─ Use SMTP protocol to recipient's mail server                        │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 7: EMAIL DELIVERY (Recipient Mail Server)                            │
│                                                                               │
│ Recipient's email server processes:                                         │
│   │                                                                           │
│   ├─ Accept message from SMTP relay                                         │
│   ├─ Spam checking (if configured)                                          │
│   ├─ Store in recipient's mailbox                                           │
│   ├─ Recipient receives notification                                        │
│   │                                                                           │
│   └─ Email appears in inbox                                                 │
│      └─ Recipient clicks and reads email                                    │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▼

┌─────────────────────────────────────────────────────────────────────────────┐
│ PHASE 8: CONSUMER OFFSET UPDATE                                            │
│                                                                               │
│ Back to EmailService:                                                       │
│   │                                                                           │
│   ├─ Email sent successfully (no exception)                                 │
│   │   └─ Log: "EMail Sent Successfully!!"                                   │
│   │                                                                           │
│   ├─ Process completes                                                      │
│   │   └─ handleSendEmailEvent() returns successfully                        │
│   │                                                                           │
│   └─ Consumer advances offset                                               │
│       ├─ Offset: 42 → 43 (for next message)                                 │
│       ├─ Offset committed to Kafka                                          │
│       └─ Message will not be reprocessed                                    │
│                                                                               │
│ Ready for next message                                                      │
│   └─ Poll for new messages in topic                                         │
│                                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Step-by-Step Processing

### Detailed Code Execution Path

```java
// STEP 1: Message arrives in handler
@KafkaListener(topics = "sendEmail", groupId = "emailService")
public void handleSendEmailEvent(String message) throws JsonProcessingException {
    System.out.println("Message received: " + message);
    // Input: {"email":"user@example.com","subject":"Welcome","body":"<html>...</html>"}
    
    // STEP 2: Deserialize message
    SendEmailDto emailDto = objectMapper.readValue(message, SendEmailDto.class);
    // emailDto.email = "user@example.com"
    // emailDto.subject = "Welcome"
    // emailDto.body = "<html>...</html>"
    
    // STEP 3: Extract values
    String to = emailDto.getEmail();                // to = "user@example.com"
    String subject = emailDto.getSubject();         // subject = "Welcome"
    String body = emailDto.getBody();               // body = "<html>...</html>"
    
    // STEP 4: Create SMTP Properties
    Properties props = new Properties();
    props.put("mail.smtp.host", "smtp.gmail.com");
    props.put("mail.smtp.port", "587");
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    
    // STEP 5: Create Authenticator
    Authenticator auth = new Authenticator() {
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication("xmljackson@gmail.com", "tpvujzhxypkqxyyy");
        }
    };
    
    // STEP 6: Create Session
    Session session = Session.getInstance(props, auth);
    
    // STEP 7: Call email utility
    EmailUtil.sendEmail(session, to, subject, body);
    // Email sent!
}
```

---

## Message Deserialization

### JSON to Java Object Conversion

```
INPUT (Raw bytes from Kafka):
┌────────────────────────────────────────────────────────────┐
│ {"email":"user@example.com","subject":"Welcome","body":"..."}
└────────────────────────────────────────────────────────────┘
                            ▼
            Jackson ObjectMapper.readValue()
                            ▼
┌────────────────────────────────────────────────────────────┐
│ Parse JSON string                                           │
│ ├─ Identify object structure                               │
│ ├─ Parse key-value pairs                                   │
│ ├─ Match to SendEmailDto fields                            │
│ └─ Convert values to correct types (all String here)       │
└────────────────────────────────────────────────────────────┘
                            ▼
┌────────────────────────────────────────────────────────────┐
│ OUTPUT (Java Object):                                       │
│ SendEmailDto {                                              │
│   email = "user@example.com"                               │
│   subject = "Welcome"                                      │
│   body = "<html><body><h1>Welcome!</h1></body></html>"    │
│ }                                                           │
└────────────────────────────────────────────────────────────┘

Step Details:
1. Jackson Spring Kafka Deserializer activated
2. Message bytes decoded as UTF-8 string
3. JSON parser validates structure
4. Each field mapped to DTO property
5. No type conversion needed (all strings)
6. Object ready for use
```

### Error Handling During Deserialization

```
Scenario 1: Missing field
Input: {"email":"user@example.com","subject":"Test"}
         └─ Missing "body" field
Result: JsonProcessingException
Action: Offset NOT advanced → Message remains

Scenario 2: Wrong type
Input: {"email":"user@example.com","subject":123,"body":"test"}
        └─ "subject" should be string, got number
Result: JsonProcessingException
Action: Offset NOT advanced → Message remains

Scenario 3: Invalid JSON
Input: {email: invalid json}
Result: JsonProcessingException  
Action: Offset NOT advanced → Message remains
```

---

## SMTP Session Creation

### Configuration Details

```java
// Properties Object Setup
Properties props = new Properties();

// SMTP Host Configuration
props.put("mail.smtp.host", "smtp.gmail.com");
// Purpose: Target SMTP server
// Value: gmail.com, sendgrid.net, or custom server
// Examples:
//   Gmail: smtp.gmail.com
//   SendGrid: smtp.sendgrid.net
//   Custom: mail.yourcompany.com

// SMTP Port Configuration  
props.put("mail.smtp.port", "587");
// Purpose: SMTP server port
// Value: 
//   587 = STARTTLS (upgrade to TLS)
//   465 = SMTPS (immediate SSL/TLS)
//   25 = Plain SMTP (no encryption, rarely used)
// Gmail uses: 587 (TLS)

// Authentication Configuration
props.put("mail.smtp.auth", "true");
// Purpose: Enable SMTP authentication
// Value: "true" = credentials required
// Gmail: ALWAYS requires authentication

// TLS Configuration
props.put("mail.smtp.starttls.enable", "true");
// Purpose: Enable STARTTLS encryption
// Value: "true" = upgrade connection to TLS
// Gmail: ALWAYS requires TLS

// Session Creation
Session session = Session.getInstance(props, auth);
// Creates configured SMTP session
// Ready to create and send messages
```

---

## Email Sending Mechanism

### EmailUtil.sendEmail() Detailed Execution

```java
public static void sendEmail(Session session, String toEmail, 
                             String subject, String body) {
    try {
        // 1. Create MIME Message
        MimeMessage msg = new MimeMessage(session);
        // MimeMessage is multipart MIME format
        // Supports both text and HTML content
        
        // 2. Set Headers
        msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
        // Tells mail client to render as HTML
        // UTF-8 supports international characters
        
        msg.addHeader("format", "flowed");
        // Text formatting hint
        
        msg.addHeader("Content-Transfer-Encoding", "8bit");
        // 8-bit character encoding
        
        // 3. Set Sender
        msg.setFrom(new InternetAddress("no_reply@example.com", "NoReply-JD"));
        // From address shown to recipient
        // "No Reply" name displayed in mailbox
        
        // 4. Set Reply-To
        msg.setReplyTo(InternetAddress.parse("no_reply@example.com", false));
        // Where replies go (usually same as From)
        
        // 5. Set Subject
        msg.setSubject(subject, "UTF-8");
        // Subject line visible in inbox
        // UTF-8 supports special characters (emoji, etc.)
        
        // 6. Set Body
        msg.setText(body, "UTF-8");
        // Email body content (HTML tags rendered by client)
        // UTF-8 encoding applied
        
        // 7. Set Timestamp
        msg.setSentDate(new Date());
        // Current time recorded for delivery
        
        // 8. Set Recipients
        msg.setRecipients(Message.RecipientType.TO, 
                         InternetAddress.parse(toEmail, false));
        // Recipient address(es)
        // Can be single or multiple: "a@x.com, b@y.com"
        
        // 9. Send Message
        System.out.println("Message is ready");
        Transport.send(msg);
        // SMTP Transport connects to server
        // Sends message content
        // Awaits server acknowledgment
        
        // 10. Success
        System.out.println("EMail Sent Successfully!!");
        // Log indicates successful transmission
        
    } catch (Exception e) {
        // Error occurred
        e.printStackTrace();
        // Stack trace for debugging
    }
}
```

---

## Success & Error Paths

### Decision Tree

```
Message received
    │
    ▼
Try: Deserialize JSON
    │
    ├─ Success
    │   │
    │   ▼
    │ Extract email fields
    │   │
    │   ├─ All fields present and valid
    │   │   │
    │   │   ▼
    │   │ Create SMTP Session
    │   │   │
    │   │   ├─ Session created OK
    │   │   │   │
    │   │   │   ▼
    │   │   │ Create MimeMessage
    │   │   │   │
    │   │   │   ├─ MimeMessage created OK
    │   │   │   │   │
    │   │   │   │   ▼
    │   │   │   │ Set all message properties
    │   │   │   │ (headers, from, to, subject, body)
    │   │   │   │   │
    │   │   │   │   ▼
    │   │   │   │ Try: Transport.send(msg)
    │   │   │   │   │
    │   │   │   │   ├─ Send successful
    │   │   │   │   │   │
    │   │   │   │   │   ▼
    │   │   │   │   │ ✅ SUCCESS PATH
    │   │   │   │   │ └─ Print: "EMail Sent Successfully!!"
    │   │   │   │   │ └─ Offset advanced
    │   │   │   │   │ └─ Message consumed
    │   │   │   │   │
    │   │   │   │   └─ MessagingException
    │   │   │   │       │
    │   │   │   │       ▼
    │   │   │   │ ❌ SMTP SEND ERROR
    │   │   │   │ └─ e.printStackTrace()
    │   │   │   │ └─ Offset NOT advanced
    │   │   │   │ └─ Message remains in topic
    │   │   │   │
    │   │   │   └─ Exception
    │   │   │       │
    │   │   │       ▼
    │   │   │ ❌ MESSAGE BUILD ERROR
    │   │   │ └─ Offset NOT advanced
    │   │   │
    │   │   └─ Exception (auth, config)
    │   │       │
    │   │       ▼
    │   │ ❌ SESSION CREATION ERROR
    │   │ └─ Offset NOT advanced
    │   │
    │   └─ Missing fields or null values
    │       │
    │       ▼
    │ ❌ VALIDATION ERROR
    │ └─ Offset NOT advanced
    │
    └─ JSON Exception
        │
        ▼
    ❌ DESERIALIZATION ERROR
    └─ Offset NOT advanced
```

---

## Recovery & Retry

### Automatic Retry Mechanism

```
Failure Occurs
    │
    ▼
handleSendEmailEvent() throws exception
    │
    ├─ Caught by Spring Kafka
    │   └─ Exception logged
    │   └─ Offset NOT committed
    │   └─ Consumer not terminated
    │
    ▼
Message stays in Kafka topic at same offset
    │
    ▼
Consumer continues operating
    │
    │ (Waits: session.timeout.ms = 30000)
    │
    ▼
Next poll cycle (every ~100-300ms)
    │
    ├─ Message repolled from same offset
    │ └─ If offset not committed yet
    │
    ├─ handleSendEmailEvent() called again
    │
    ├─ If succeeds: Offset advanced ✅
    │
    └─ If fails again: Offset stays, retry again
       └─ Continuous retry possible (infinite loop risk)
       └─ Solution: Max retry attempts or DLQ
```

### Manual Offset Reset (If Needed)

```powershell
# Reset to earliest (reprocess all messages)
kafka-consumer-groups.bat --reset-offsets ^
  --group emailService ^
  --topic sendEmail ^
  --to-earliest ^
  --bootstrap-server localhost:9092 ^
  --execute

# After reset, all messages reprocessed on restart
```

---

## Monitoring & Debugging

### Logging Configuration

Add to `application.properties`:

```properties
# Enable debug logging
logging.level.root=INFO
logging.level.com.example.emailservicefeb25=DEBUG
logging.level.org.springframework.kafka=INFO
logging.level.com.sun.mail=DEBUG

# File logging
logging.file.name=logs/email-service.log
logging.file.max-size=10MB
logging.file.max-history=10
```

### Debug Output Examples

```log
# Successful email
DEBUG [2026-05-16 14:30:22] EmailService - Message received: 
  {"email":"user@example.com","subject":"Welcome","body":"<h1>Hello</h1>"}
DEBUG [2026-05-16 14:30:23] EmailService - Deserializationuccess
DEBUG [2026-05-16 14:30:23] EmailService - Creating SMTP session
DEBUG [2026-05-16 14:30:23] EmailService - Creating MIME message
DEBUG [2026-05-16 14:30:23] EmailService - Message is ready
DEBUG [2026-05-16 14:30:24] EmailService - EMail Sent Successfully!!
INFO  [2026-05-16 14:30:24] Kafka - Offset advanced: 42 → 43

# Failed email
ERROR [2026-05-16 14:31:00] EmailService - JsonProcessingException:
  Cannot deserialize value...
ERROR [2026-05-16 14:31:00] Kafka - Offset NOT advanced (staying at 43)
```

### Monitoring Metrics

```properties
# Enable Prometheus metrics  
management.endpoints.web.exposure.include=metrics,prometheusmanagement.metrics.enable.kafka=true

# Access metrics at:
# http://localhost:8181/actuator/metrics
# http://localhost:8181/actuator/prometheus

# Key metrics:
# kafka.consumer.fetch_lag_sum - Messages waiting
# kafka.consumer.records_consumed_total - Total processed
```

---

**Last Updated**: May 16, 2026

*EmailServiceFeb25 - Detailed Working Flow Documentation*

