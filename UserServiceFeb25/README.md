# UserServiceFeb25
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
cd UserServiceFeb25

# Set environment variables (or edit application.properties)
$env:MYSQL_HOST = "localhost"

# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Access the API
# Base URL: http://localhost:8080
# Signup: POST http://localhost:8080/users/signup
# Login: POST http://localhost:8080/users/login
```

---

## 📖 Project Overview

**UserServiceFeb25** is a comprehensive **microservice** designed for an e-commerce/SaaS platform that manages user authentication, authorization, and account management. It implements **token-based authentication**, **role-based access control (RBAC)**, and integrates with **Spring Security** and **OAuth2 Authorization Server** for enterprise-grade security.

### Core Purpose:
- User registration (Sign Up) with email verification
- User authentication (Login) with token generation
- Session management with secure logout
- Token validation for API access
- Role-based access control
- Event-driven architecture with Kafka integration
- Support for OAuth2 authorization flows

### Key Features:
✅ User signup/login/logout with secure token-based authentication  
✅ BCrypt password encryption for security  
✅ Token expiration and validation (30-day expiry)  
✅ Role-based access control (RBAC) system  
✅ JPA/Hibernate with MySQL database  
✅ OAuth2 Authorization Server integration  
✅ Spring Security integration  
✅ Kafka event publishing for email notifications  
✅ JPA Auditing for entity tracking  
✅ Spring Boot 3.5.3 with Java 21

---

## 🏗️ Architecture Highlights

### Authentication & Authorization Flow

```
┌─────────────────────────────────────────────────────────┐
│           HTTP Request (Client / Browser)                │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│        CONTROLLER LAYER (@RestController)                │
│              UserController                             │
│  (Handle HTTP Requests: Login, Signup, Logout, Validate)│
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
        ┌─────────────────────────────────────┐
        │  UserService (Strategy Interface)   │
        │  + login(email, password)           │
        │  + signUp(name, email, password)    │
        │  + validateToken(tokenValue)        │
        │  + logout(tokenValue)               │
        └─────────────────────────────────────┘
                          ▲
                          │
                          ▼
        ┌─────────────────────────────────────┐
        │  UserServiceImpl (Implementation)    │
        │  - Password encryption (BCrypt)     │
        │  - Token generation & validation    │
        │  - User persistence                 │
        └─────────────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        ▼                 ▼                 ▼
┌──────────────────┐  ┌──────────────────┐  ┌────────────────┐
│ UserRepository   │  │TokenRepository   │  │ KafkaTemplate  │
│ (DB Access)      │  │ (Token Mgmt)     │  │ (Event Bus)    │
└──────────────────┘  └──────────────────┘  └────────────────┘
        │                 │                  │
        └─────────────────┼──────────────────┘
                          ▼
        ┌──────────────────────────────────┐
        │  MySQL Database                  │
        │  - users table                   │
        │  - tokens table                  │
        │  - roles table                   │
        └──────────────────────────────────┘
```

### Design Patterns Used
- **Service Pattern**: Separation of business logic in UserServiceImpl
- **Dependency Injection**: Spring IoC container manages service instances
- **Token Pattern**: JWT-like token-based authentication
- **Event-Driven Pattern**: Kafka integration for async email notifications
- **Repository Pattern**: Data access abstraction with JPA

---

## 🛠️ Technologies & Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 21 |
| **Framework** | Spring Boot | 3.5.3 |
| **Security** | Spring Security | 3.5.3 |
| **OAuth2** | Spring Authorization Server | 1.2.x |
| **Database** | MySQL | 8.0+ |
| **ORM** | Spring Data JPA, Hibernate | 6.x+ |
| **Messaging** | Spring Kafka | 3.x+ |
| **Password Encryption** | BCrypt | spring-security-crypto |
| **Build Tool** | Maven | 3.6+ |
| **Utilities** | Lombok, Commons Lang3 | latest |
| **Testing** | JUnit 5, Mockito | 3.5.3 |

---

## 📁 Project Structure

```
UserServiceFeb25/
├── src/
│   ├── main/
│   │   ├── java/com/example/userservicefeb25/
│   │   │   ├── UserServiceFeb25Application.java        (Main entry point)
│   │   │   ├── controllers/
│   │   │   │   └── UserController.java                (HTTP endpoints)
│   │   │   ├── services/
│   │   │   │   ├── UserService.java                  (Service interface)
│   │   │   │   └── UserServiceImpl.java               (Implementation)
│   │   │   ├── models/
│   │   │   │   ├── User.java                         (User entity)
│   │   │   │   ├── Role.java                         (Role entity)
│   │   │   │   ├── Token.java                        (Token entity)
│   │   │   │   └── BaseModel.java                    (Base entity)
│   │   │   ├── dtos/
│   │   │   │   ├── LoginRequestDto.java              (Login request)
│   │   │   │   ├── LoginResponseDto.java             (Login response)
│   │   │   │   ├── SignUpRequestDto.java             (Signup request)
│   │   │   │   ├── LogOutRequestDto.java             (Logout request)
│   │   │   │   ├── UserDto.java                      (User data transfer)
│   │   │   │   └── SendEmailDto.java                 (Email event)
│   │   │   ├── repositories/
│   │   │   │   ├── UserRepository.java               (User data access)
│   │   │   │   └── TokenRepository.java              (Token data access)
│   │   │   └── configs/
│   │   │       ├── ApplicationConfiguration.java     (App config)
│   │   │       └── SecurityConfiguration.java        (Security config)
│   │   └── resources/
│   │       ├── application.properties                 (Configuration file)
│   │       ├── static/                                (Static resources)
│   │       └── templates/                             (Template files)
│   └── test/
│       └── java/com/example/userservicefeb25/
│           └── (Unit and integration tests)
├── pom.xml                                            (Maven configuration)
├── mvnw & mvnw.cmd                                   (Maven wrapper)
├── README.md                                          (This file)
├── docs/                                              (Detailed documentation)
│   ├── ARCHITECTURE.md
│   ├── DIAGRAMS.md
│   ├── DATABASE_SCHEMA.md
│   ├── API_DOCUMENTATION.md
│   ├── WORKING_FLOW.md
│   └── INDEX.md
└── target/                                            (Build output)
```

---

## 🗄️ Database Design

### Current Database Architecture

**UserServiceFeb25** uses MySQL for persistent storage with three main entities:

**users table:**
```sql
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted BOOLEAN DEFAULT FALSE
);
```

**roles table:**
```sql
CREATE TABLE roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_name VARCHAR(100) UNIQUE NOT NULL,
  description VARCHAR(255),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

**tokens table:**
```sql
CREATE TABLE tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  value VARCHAR(255) UNIQUE NOT NULL,
  user_id BIGINT NOT NULL,
  expiry_at DATETIME NOT NULL,
  deleted BOOLEAN DEFAULT FALSE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

**users_roles table (M:M relationship):**
```sql
CREATE TABLE users_roles (
  user_id BIGINT NOT NULL,
  roles_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, roles_id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (roles_id) REFERENCES roles(id)
);
```

### Entity Relationship Diagram

```
┌──────────────┐         ┌──────────────────┐       ┌──────────────┐
│    users     │         │  users_roles     │       │    roles     │
├──────────────┤         ├──────────────────┤       ├──────────────┤
│ id (PK)      │◄────────│ user_id (FK)     │       │ id (PK)      │
│ name         │         │ roles_id (FK)├──────────►│ role_name    │
│ email        │         └──────────────────┘       │ description  │
│ password     │         M                   N      └──────────────┘
│ created_at   │
│ updated_at   │
│ deleted      │
└──────────────┘

┌──────────────┐
│    tokens    │
├──────────────┤
│ id (PK)      │
│ value        │
│ user_id (FK)─┼────────────────► users
│ expiry_at    │
│ deleted      │
│ created_at   │
│ updated_at   │
└──────────────┘

Relationships:
- User 1:N Token (One user can have multiple tokens)
- User M:M Role (Users can have multiple roles, Roles can have multiple users)
```

---

## 🔌 API Endpoints

### User Authentication Endpoints

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| POST | `/users/signup` | Register a new user | 200 OK |
| POST | `/users/login` | Authenticate user and get token | 200 OK |
| GET | `/users/logout` | Invalidate user token | 200 OK |
| GET | `/users/validate/{token}` | Validate token and get user info | 200 OK |

### Example Requests/Responses

**User Signup:**
```
POST /users/signup
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**User Login:**
```
POST /users/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

**Response (200 OK):**
```json
{
  "tokenValue": "abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567..."
}
```

**Validate Token:**
```
GET /users/validate/abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567...
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**Response (401 Unauthorized) - Invalid/Expired Token:**
```json
null
```

**User Logout:**
```
GET /users/logout
Content-Type: application/json

{
  "tokenValue": "abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567..."
}
```

**Response (200 OK):**
```json
true
```

**Response (401 Unauthorized) - Invalid Token:**
```json
false
```

---

## 🔄 Working Flow - Step by Step

### Complete Signup Flow Diagram

```
┌──────────────────────────────────┐
│ Client Request (POST /users/signup) │ {name, email, password}
└────────┬─────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ DispatcherServlet (Spring)             │
│ URL Mapped to UserController           │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ UserController.signUp()                │
│ Extract JSON body: name, email, pwd    │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ UserServiceImpl.signUp()                │
│ - Create new User object               │
│ - Encrypt password with BCrypt         │
│ - Save user to database                │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Create Email Event                     │
│ SendEmailDto with welcome message      │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Publish to Kafka Topic "sendEmail"     │
│ (EmailService listens and sends email) │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Return UserDto Response                │
│ Status: HttpStatus.OK (200)            │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Client Receives User Info              │
└────────────────────────────────────────┘
```

### Complete Login Flow Diagram

```
┌──────────────────────────────────┐
│ Client Request (POST /users/login)  │ {email, password}
└────────┬────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ UserController.login()                 │
│ Extract email and password             │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ UserServiceImpl.login()                 │
│ - Find user by email in DB             │
│ - Check if user exists                 │
└────────┬─────────────────────────────┘
         │
         ├─ User NOT found ──► Return null ──► HTTP 200 OK (null)
         │
         │ User found
         ▼
┌────────────────────────────────────────┐
│ Validate Password                      │
│ - Use BCrypt.matches()                 │
│ - Compare encrypted vs input password  │
└────────┬─────────────────────────────┘
         │
         ├─ Password invalid ──► Return null ──► HTTP 200 OK (null)
         │
         │ Password valid
         ▼
┌────────────────────────────────────────┐
│ Generate Token                         │
│ - Random 128-char alphanumeric string  │
│ - Set expiry: 30 days from now         │
│ - Associate with user                  │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Save Token to Database                 │
│ Using TokenRepository                  │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Return LoginResponseDto                │
│ { tokenValue: "..." }                  │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Client Receives Token                  │
│ Stores token for future API calls      │
└────────────────────────────────────────┘
```

### Complete Token Validation Flow

```
┌──────────────────────────────────┐
│ Client Request (GET /users/validate/{token}) │
└────────┬─────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ UserController.validateToken()         │
│ Extract token from path parameter      │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ UserServiceImpl.validateToken()         │
│ Query: findByValueAndDeletedAndExpiryAtGreaterThan │
└────────┬─────────────────────────────┘
         │
         ├─ Token NOT found/invalid ──► Return null ──► HTTP 401 Unauthorized
         │
         ├─ Token marked as deleted ──► Return null ──► HTTP 401 Unauthorized
         │
         ├─ Token expired ──► Return null ──► HTTP 401 Unauthorized
         │
         │ Token valid
         ▼
┌────────────────────────────────────────┐
│ Return Associated User                 │
│ token.getUser()                        │
└────────┬─────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────┐
│ Return UserDto with HTTP 200 OK        │
│ Client knows user is authenticated     │
└────────────────────────────────────────┘
```

---

## 🏗️ Build, Run & Test

### Prerequisites
- JDK 21+ installed
- Maven 3.6+ (or use embedded `mvnw`)
- MySQL 8.0+ running locally or accessible
- Kafka instance (optional, for email notifications)

### Build Steps

```powershell
# 1. Navigate to project directory
cd UserServiceFeb25

# 2. Configure MySQL (edit application.properties)
# spring.datasource.url=jdbc:mysql://localhost:3306/userservicefeb25
# spring.datasource.username=root
# spring.datasource.password=<your_password>

# 3. Create MySQL database (if not exists)
# MySQL CLI:
# CREATE DATABASE userservicefeb25;
# CREATE USER 'userservicefeb25user'@'localhost' IDENTIFIED BY 'password';
# GRANT ALL PRIVILEGES ON userservicefeb25.* TO 'userservicefeb25user'@'localhost';
# FLUSH PRIVILEGES;

# 4. Clean and build (skip tests)
./mvnw clean package -DskipTests

# 5. Build with tests
./mvnw clean package

# View build output
# Build artifacts: target/UserServiceFeb25-0.0.1-SNAPSHOT.jar
```

### Run Application

```powershell
# Option 1: Maven plugin
./mvnw spring-boot:run

# Option 2: JAR execution
java -jar target/UserServiceFeb25-0.0.1-SNAPSHOT.jar

# Option 3: IDE (IntelliJ/Eclipse)
# Right-click UserServiceFeb25Application.java → Run
```

### Run Tests

```powershell
# All tests
./mvnw test

# Single test class
./mvnw test -Dtest=UserServiceFeb25ApplicationTests

# With coverage report
./mvnw clean test jacoco:report
```

### Access Application

- **Base URL**: http://localhost:8080
- **Signup Endpoint**: POST http://localhost:8080/users/signup
- **Login Endpoint**: POST http://localhost:8080/users/login
- **Validate Endpoint**: GET http://localhost:8080/users/validate/{token}
- **Logout Endpoint**: GET http://localhost:8080/users/logout

---

## 📚 Documentation Links

Detailed documentation is available in the `docs/` folder:

- **[ARCHITECTURE.md](docs/ARCHITECTURE.md)** - Detailed architecture, design patterns, and component interactions
- **[DIAGRAMS.md](docs/DIAGRAMS.md)** - Comprehensive ASCII and PlantUML diagrams (sequence, class, component)
- **[DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md)** - Complete database schema with ERD
- **[API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md)** - Complete API reference with curl examples
- **[WORKING_FLOW.md](docs/WORKING_FLOW.md)** - Detailed working flow with sequence diagrams
- **[INDEX.md](docs/INDEX.md)** - Documentation index and navigation guide

---

## ✅ Verification Checklist (for Semester Submission)

Before submitting your project report, verify:

- [ ] Project builds successfully → `./mvnw clean package`
- [ ] MySQL database is created and accessible
- [ ] Application starts without errors → `./mvnw spring-boot:run`
- [ ] All unit and integration tests PASS → `./mvnw test`
- [ ] CRUD endpoints working
  - [ ] POST /users/signup (Create user)
  - [ ] POST /users/login (Authenticate user)
  - [ ] GET /users/validate/{token} (Validate token)
  - [ ] GET /users/logout (Logout user)
- [ ] Authentication working correctly
  - [ ] BCrypt password encryption verified
  - [ ] Token generation working (128-char random)
  - [ ] Token expiration validated (30 days)
- [ ] Database operations working
  - [ ] Users saved to database
  - [ ] Tokens saved and retrieved correctly
  - [ ] Role associations working
- [ ] Kafka integration working (email events sent)
- [ ] Spring Security configured properly
- [ ] OAuth2 Authorization Server ready for integration
- [ ] Source code is clean, well-commented, follows naming conventions
- [ ] README.md updated with working flow (✓ Done)
- [ ] Documentation folder with diagrams created (✓ Done)
- [ ] Application accessible at http://localhost:8080

---

## 📞 Notes & References

### Database Configuration
Edit `application.properties` to configure MySQL connection:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/userservicefeb25
spring.datasource.username=userservicefeb25user
spring.datasource.password=<your_password>
spring.jpa.hibernate.ddl-auto=update
```

### Kafka Configuration (for email notifications)
Ensure Kafka broker is running on default port (9092)
Topic: `sendEmail` - for email notification events

### Key Features Implementation

| Feature | Files |
|---------|-------|
| User signup | `UserController.signUp()`, `UserServiceImpl.signUp()` |
| User login | `UserController.login()`, `UserServiceImpl.login()` |
| Token validation | `UserController.validateToken()`, `UserServiceImpl.validateToken()` |
| User logout | `UserController.logOut()`, `UserServiceImpl.logout()` |
| Password encryption | `UserServiceImpl` (BCryptPasswordEncoder) |
| Database persistence | `UserRepository`, `TokenRepository`, `User`, `Token` models |
| Event publishing | `UserServiceImpl.signUp()` (Kafka) |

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
./mvnw test -Dtest=UserServiceFeb25ApplicationTests  # Run specific test

# API Calls (cURL examples)

# Signup
curl -X POST http://localhost:8080/users/signup ^
  -H "Content-Type: application/json" ^
  -d "{\"name\": \"John Doe\", \"email\": \"john@example.com\", \"password\": \"Test123!\"}"

# Login
curl -X POST http://localhost:8080/users/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\": \"john@example.com\", \"password\": \"Test123!\"}"

# Validate Token
curl -X GET http://localhost:8080/users/validate/YOUR_TOKEN_HERE

# Logout
curl -X GET http://localhost:8080/users/logout ^
  -H "Content-Type: application/json" ^
  -d "{\"tokenValue\": \"YOUR_TOKEN_HERE\"}"
```

---

**Good luck with your semester submission! 🎓**

*Last Updated: May 16, 2026*


