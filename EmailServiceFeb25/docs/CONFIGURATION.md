# EmailServiceFeb25 Configuration Guide

## Table of Contents
1. [Environment Setup](#environment-setup)
2. [Kafka Configuration](#kafka-configuration)
3. [SMTP Configuration](#smtp-configuration)
4. [Application Properties](#application-properties)
5. [Environment Variables](#environment-variables)
6. [Connection Testing](#connection-testing)
7. [Troubleshooting](#troubleshooting)

---

## Environment Setup

### Prerequisites
- **JDK 24+**: Java Development Kit
- **Maven 3.6+**: Build tool
- **Apache Kafka**: Message broker
- **SMTP Server**: Gmail, SendGrid, or custom

### Installation Steps

#### 1. Install JDK 24
```powershell
# Windows: Download from oracle.com or use chocolatey
choco install openjdk24

# Verify
java -version
```

#### 2. Install Maven
```powershell
# Windows: Download from maven.apache.org or use chocolatey
choco install maven

# Verify
mvn -version
```

#### 3. Install Kafka
```powershell
# Download from kafka.apache.org
# Extract to C:\kafka (or desired location)
# Add bin\windows to PATH (optional)

# Start Zookeeper (in separate terminal)
bin\windows\zookeeper-server-start.bat config\zookeeper.properties

# Start Kafka Broker (in another terminal)
bin\windows\kafka-server-start.bat config\server.properties
```

---

## Kafka Configuration

### Kafka Broker Setup

#### Default Configuration
**File**: `config/server.properties`

```properties
# Basic configuration (usually pre-configured)
broker.id=0
listeners=PLAINTEXT://localhost:9092
log.dirs=/tmp/kafka-logs
```

#### Topic Creation

```powershell
# Create sendEmail topic
kafka-topics.bat --create ^
  --topic sendEmail ^
  --bootstrap-server localhost:9092 ^
  --partitions 3 ^
  --replication-factor 1

# Verify topic
kafka-topics.bat --list --bootstrap-server localhost:9092

# View topic details
kafka-topics.bat --describe --topic sendEmail --bootstrap-server localhost:9092
```

### Application Kafka Configuration

**File**: `src/main/resources/application.properties`

```properties
# Spring Kafka Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=emailService
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*

# Optional: For distributed setup
spring.kafka.consumer.max-poll-records=10
spring.kafka.consumer.session.timeout.ms=30000
spring.kafka.consumer.heartbeat.interval.ms=10000
```

### Consumer Group Management

**View Active Consumer Groups**:
```powershell
kafka-consumer-groups.bat --list --bootstrap-server localhost:9092
```

**View Consumer Group Details**:
```powershell
kafka-consumer-groups.bat --describe ^
  --group emailService ^
  --bootstrap-server localhost:9092
```

**Reset Offset** (if needed):
```powershell
# Reset to earliest
kafka-consumer-groups.bat --reset-offsets ^
  --group emailService ^
  --topic sendEmail ^
  --to-earliest ^
  --bootstrap-server localhost:9092 ^
  --execute
```

---

## SMTP Configuration

### Gmail SMTP Setup

#### Step 1: Enable 2-Factor Authentication
1. Go to myaccount.google.com
2. Select "Security"
3. Enable 2-Step Verification

#### Step 2: Generate App Password
1. Go to myaccount.google.com/apppasswords
2. Select "Mail" and "Windows Computer"
3. Google generates a 16-character app password
4. Copy and save this password

#### Step 3: Configure SMTP Credentials

**In SendEmailEventConsumer.java**:
```java
Authenticator auth = new Authenticator() {
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(
            "your-email@gmail.com",           // Your Gmail address
            "xxxx xxxx xxxx xxxx"              // Your 16-char app password
        );
    }
};
```

### Standard SMTP Configuration

#### Gmail Configuration
```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.smtp.starttls.required=true
mail.smtp.connectiontimeout=5000
mail.smtp.timeout=5000
```

#### SendGrid Configuration
```properties
mail.smtp.host=smtp.sendgrid.net
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
# Username: apikey
# Password: SG.xxxxxxxxxxxxxx (API key)
```

#### Custom SMTP Server
```properties
mail.smtp.host=your-smtp-server.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
# Configure username and password in Authenticator
```

### SMTP Properties Explanation

| Property | Value | Explanation |
|----------|-------|-------------|
| `mail.smtp.host` | smtp.gmail.com | SMTP server hostname |
| `mail.smtp.port` | 587 | SMTP port (587 for TLS, 465 for SSL) |
| `mail.smtp.auth` | true | Enable authentication |
| `mail.smtp.starttls.enable` | true | Enable TLS encryption |
| `mail.smtp.starttls.required` | true | Require TLS (secure) |
| `mail.smtp.connectiontimeout` | 5000 | Connection timeout in ms |
| `mail.smtp.timeout` | 5000 | Read timeout in ms |

---

## Application Properties

### application.properties Configuration

```properties
# Application
spring.application.name=EmailServiceFeb25
server.port=8181

# Kafka Settings
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=emailService
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.max-poll-records=10

# JSON Deserialization
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*

# Logging
logging.level.root=INFO
logging.level.com.example.emailservicefeb25=DEBUG
logging.level.org.springframework.kafka=INFO

# Actuator (optional, for health checks)
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=always
```

### Customizing Port

Change the server port via:

**application.properties**:
```properties
server.port=8182
```

**Environment variable**:
```powershell
$env:SERVER_PORT = "8182"
./mvnw spring-boot:run
```

**Command line**:
```powershell
java -jar target/EmailServiceFeb25-0.0.1-SNAPSHOT.jar --server.port=8182
```

---

## Environment Variables

### Setting Environment Variables

#### PowerShell
```powershell
# For current session
$env:KAFKA_BROKER = "localhost:9092"
$env:SMTP_HOST = "smtp.gmail.com"
$env:SMTP_PORT = "587"
$env:SMTP_USER = "your-email@gmail.com"
$env:SMTP_PASSWORD = "your-app-password"

# Verify
Get-ChildItem env:KAFKA* | Format-Table Name, Value
```

#### Windows Command Prompt
```cmd
setx KAFKA_BROKER localhost:9092
setx SMTP_HOST smtp.gmail.com
setx SMTP_PASSWORD your-app-password

# Restart terminal for changes to take effect
```

#### Linux/Mac (Bash)
```bash
export KAFKA_BROKER=localhost:9092
export SMTP_HOST=smtp.gmail.com
export SMTP_PASSWORD=your-app-password

# Or add to ~/.bashrc for persistence
```

### Using Environment Variables in Code

**Option 1: Via Properties**
```properties
# application.properties
spring.kafka.bootstrap-servers=${KAFKA_BROKER:localhost:9092}
email.smtp.host=${SMTP_HOST:smtp.gmail.com}
```

**Option 2: Via Annotations**
```java
@Value("${SMTP_PASSWORD}")
private String smtpPassword;
```

**Option 3: Via System.getenv()**
```java
String password = System.getenv("SMTP_PASSWORD");
```

---

## Connection Testing

### Test Kafka Connection

```powershell
# Produce test message
kafka-console-producer.bat --broker-list localhost:9092 --topic sendEmail

# In producer console, type:
{"email":"test@example.com","subject":"Test","body":"<h1>Test Email</h1>"}

# Press Enter

# In another terminal, consume to verify:
kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic sendEmail --from-beginning
```

### Test SMTP Connection

**Using Telnet** (if available):
```powershell
# Connect to Gmail SMTP
telnet smtp.gmail.com 587

# Expected response: "220 smtp.gmail.com ... Ready"

# Type QUIT to exit
QUIT
```

**Using PowerShell** (more reliable):
```powershell
$smtpClient = New-Object Net.Mail.SmtpClient("smtp.gmail.com", 587)
$smtpClient.EnableSsl = $true
$smtpClient.Credentials = New-Object System.Net.NetworkCredential("your-email@gmail.com", "your-app-password")

try {
    $smtpClient.Send("your-email@gmail.com", "test@example.com", "Test Subject", "Test Body")
    Write-Host "Email sent successfully!"
} catch {
    Write-Host "Error: $_"
}
```

### Test Full Service

```powershell
# 1. Start application
cd EmailServiceFeb25
./mvnw spring-boot:run

# 2. Publish test message to Kafka
kafka-console-producer.bat --broker-list localhost:9092 --topic sendEmail
> {"email":"recipient@gmail.com","subject":"Test Email","body":"<h1>Hello</h1><p>This is a test.</p>"}
# Press Ctrl+C

# 3. Check application logs
# Look for: "EMail Sent Successfully!!" message

# 4. Verify email received in recipient inbox
```

---

## Troubleshooting

### Kafka Connection Issues

**Problem**: "Connection refused" when connecting to Kafka
```
Solution:
1. Verify Kafka is running: Check broker process
2. Check port 9092 is open: netstat -an | find "9092"
3. Verify bootstrap servers config: spring.kafka.bootstrap-servers=localhost:9092
4. Check firewall: Disable temporarily or add exception
```

### SMTP Connection Issues

**Problem**: SMTP connection timeout
```
Solution:
1. Verify SMTP host is correct: smtp.gmail.com
2. Check port is accessible: Test-NetConnection -ComputerName smtp.gmail.com -Port 587
3. For Gmail: Enable 2FA and generate app password
4. Check network connection: ping smtp.gmail.com
5. Verify TLS enabled: mail.smtp.starttls.enable=true
```

**Problem**: "535 Authentication failed"
```
Solution:
1. Verify Gmail credentials are correct
2. For Gmail: Use generated app password, not account password
3. Enable 2-Factor Authentication in Gmail
4. Check username/password in Authenticator class
5. Try simple password testing first
```

**Problem**: "No relay host" or "Mail server rejected"
```
Solution:
1. Check "From" address visibility to relay
2. For Gmail: Sender must be the authenticated account
3. Add reply-to address: msg.setReplyTo(...)
4. Check SMTP host config matches email provider
```

### Kafka Consumer Issues

**Problem**: Messages not being consumed
```
Solution:
1. Verify topic exists: kafka-topics --list
2. Check consumer group: kafka-consumer-groups --describe
3. Verify application is running
4. Check logs for deserialization errors
5. Verify message format matches SendEmailDto
```

**Problem**: Deserialization errors
```json
Error: "Cannot deserialize value of type SendEmailDto"
Solution:
1. Verify JSON format matches DTO structure:
   {"email":"...", "subject":"...", "body":"..."}
2. Check field names are lowercase
3. Enable trusted packages: spring.json.trusted.packages=*
4. Verify message encoding is UTF-8
```

### Application Issues

**Problem**: Port 8181 already in use
```
Solution:
1. Find process using port: netstat -ano | find "8181"
2. Kill process: taskkill /PID <process_id> /F
3. Or change port: server.port=8182
```

**Problem**: Application not starting
```
Solution:
1. Check JDK version: java -version (need 24+)
2. Check Maven installed: mvn -version
3. Clean rebuild: ./mvnw clean compile
4. Check application logs for errors
5. Verify all dependencies downloaded
```

### Email Not Being Sent

**Problem**: No emails received, no errors in logs
```
Solution:
1. Verify SMTP configuration is correct
2. Check recipient email address format
3. Test SMTP connection separately
4. Enable debug logging:
   logging.level.com.sun.mail=DEBUG
5. Verify message body is not empty
6. Check Gmail spam folder
```

---

## Quick Reference Commands

```powershell
# Start services
# Terminal 1:
bin\windows\zookeeper-server-start.bat config\zookeeper.properties

# Terminal 2:
bin\windows\kafka-server-start.bat config\server.properties

# Terminal 3:
cd EmailServiceFeb25
./mvnw spring-boot:run

# Terminal 4 (test):
kafka-console-producer.bat --broker-list localhost:9092 --topic sendEmail

# Application runs on http://localhost:8181
```

---

**Last Updated**: May 16, 2026

*EmailServiceFeb25 - Configuration and Setup Guide*

