# UserServiceFeb25 Architecture

> 📑 Complete architecture documentation for UserServiceFeb25 authentication microservice.

---

## Table of Contents
1. [System Architecture](#system-architecture)
2. [Design Patterns](#design-patterns)
3. [Component Architecture](#component-architecture)
4. [Layer Breakdown](#layer-breakdown)
5. [Authentication Flow](#authentication-flow)
6. [Database Architecture](#database-architecture)
7. [Configuration Management](#configuration-management)
8. [Scalability Considerations](#scalability-considerations)

---

## System Architecture

### High-Level System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Client Applications                         │
│          (Web Browser, Mobile App, Third-party Services)            │
└──────────────────────────┬──────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────────────┐
│              REST API Layer (HTTP/HTTPS)                             │
│         Spring Boot 3.5.3 with Spring Security                      │
└──────────────────────────┬───────────────────────────────────────────┘
                           │
             ┌─────────────┼─────────────┐
             ▼             ▼             ▼
    ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
    │  Signup     │ │   Login     │ │   Validate  │
    │  Endpoint   │ │  Endpoint   │ │  Endpoint   │
    └─────────────┘ └─────────────┘ └─────────────┘
             │             │             │
             └─────────────┼─────────────┘
                           ▼
        ┌──────────────────────────────────┐
        │    UserService Interface         │
        │    - login()                     │
        │    - signUp()                    │
        │    - validateToken()             │
        │    - logout()                    │
        └──────────────────────────────────┘
                           ▲
                           │
        ┌──────────────────────────────────┐
        │   UserServiceImpl (Implementation)│
        │   - Business Logic Layer         │
        │   - Password Encryption          │
        │   - Token Management             │
        └──────────────────────────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
    ┌─────────────┐ ┌────────────────┐ ┌──────────────┐
    │   MySQL     │ │   Kafka        │ │  Repositories│
    │  Database   │ │  Message Broker│ │ (Data Access)│
    └─────────────┘ └────────────────┘ └──────────────┘
        │
        └─────────┬──────────┬──────────┐
                  ▼          ▼          ▼
            ┌────────┐ ┌────────┐ ┌────────┐
            │ users  │ │ tokens │ │ roles  │
            └────────┘ └────────┘ └────────┘
```

---

## Design Patterns

### 1. Service Pattern (Primary)

**Pattern**: Separation of business logic from controllers

**Implementation**:
```
UserController → UserService (Interface) → UserServiceImpl (Implementation)
```

**Benefits**:
- Clear separation of concerns
- Easy to test (mock UserService)
- Business logic centralized
- Reusable across controllers

**Example**:
```java
@RestController
@RequestMapping("/users")
public class UserController {
    private UserService userService;  // Interface, not implementation
    
    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody LoginRequestDto dto) {
        Token token = userService.login(dto.getEmail(), dto.getPassword());
        // ...
    }
}
```

### 2. Dependency Injection Pattern

**Pattern**: Spring IoC container manages bean lifecycle

**Implementation**:
- Constructor injection in service classes
- Automatic bean discovery with @Service, @Repository
- Spring manages instantiation and wiring

**Benefits**:
- Loose coupling between components
- Easy to swap implementations
- Testability with mock objects
- Centralized configuration

**Example**:
```java
@Service
public class UserServiceImpl implements UserService {
    private BCryptPasswordEncoder encoder;
    private UserRepository userRepository;
    private TokenRepository tokenRepository;
    private KafkaTemplate<String, String> kafkaTemplate;
    
    // Constructor injection - Spring manages this
    public UserServiceImpl(BCryptPasswordEncoder encoder,
                         UserRepository userRepository,
                         TokenRepository tokenRepository,
                         KafkaTemplate<String, String> kafkaTemplate) {
        this.encoder = encoder;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.kafkaTemplate = kafkaTemplate;
    }
}
```

### 3. Token Pattern

**Pattern**: Token-based authentication without session state

**Implementation**:
- Client receives token after login
- Token sent with subsequent requests in headers
- Server validates token and retrieves user
- Token expires after 30 days

**Benefits**:
- Stateless authentication (scalable)
- Works across different services
- No server-side session storage
- Support for OAuth2, JWT-like flows

**Flow**:
```
Login → Generate Token → Store in DB → Return to Client → 
Client includes in requests → Server validates → Access granted
```

### 4. Event-Driven Pattern

**Pattern**: Asynchronous communication via Kafka

**Implementation**:
- Sign-up publishes SendEmailDto event
- EmailService consumes event
- Email sent asynchronously
- Decoupled service communication

**Benefits**:
- Asynchronous operations
- Service decoupling
- Scalable message processing
- Retry mechanisms available

**Example**:
```java
// In UserServiceImpl.signUp()
SendEmailDto emailDto = new SendEmailDto();
emailDto.setEmail(email);
emailDto.setSubject("Welcome!");
emailDto.setBody("Happy to have you onboard.");

// Publish to Kafka
kafkaTemplate.send("sendEmail", objectMapper.writeValueAsString(emailDto));
```

### 5. Repository Pattern

**Pattern**: Data access abstraction

**Implementation**:
- Spring Data JPA repositories
- Automatic CRUD operations
- Custom query methods
- Entity-object mapping

**Benefits**:
- Database-agnostic code
- Easy to switch DB implementations
- Built-in pagination, sorting
- Type-safe queries

**Example**:
```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);  // Generated by Spring
}
```

---

## Component Architecture

### LayerBreakdown

#### 1. **Controller Layer** (@RestController)
**Responsibility**: HTTP request/response handling

**Components**:
- `UserController.java` - Handles all user-related endpoints

**Responsibilities**:
- Extract request parameters/body
- Call appropriate service methods
- Format responses
- Handle HTTP status codes
- Input validation (optional, can be delegated to service)

**Endpoints**:
```
POST   /users/signup
POST   /users/login
GET    /users/logout
GET    /users/validate/{token}
```

#### 2. **Service Layer** (Business Logic)
**Responsibility**: Core business logic, transaction management

**Components**:
- `UserService.java` - Interface defining service contract
- `UserServiceImpl.java` - Implementation with business logic

**Responsibilities**:
- User authentication (password validation)
- User registration (user creation)
- Token generation and validation
- User logout (token invalidation)
- Password encryption
- Event publishing to Kafka
- Transaction management

**Key Operations**:
```java
// Authentication
Token login(String email, String password)

// Registration
User signUp(String name, String email, String password)

// Token management
User validateToken(String tokenValue)
Boolean logout(String tokenValue)
```

#### 3. **Data Access Layer** (Repository)
**Responsibility**: Database operations abstraction

**Components**:
- `UserRepository` - User entity access
- `TokenRepository` - Token entity access

**Responsibilities**:
- CRUD operations
- Custom query methods
- Entity-to-database mapping

**Key Methods**:
```java
// UserRepository
Optional<User> findByEmail(String email)
User save(User user)

// TokenRepository
Optional<Token> findByValueAndDeletedAndExpiryAtGreaterThan(...)
Token save(Token token)
```

#### 4. **Entity/Model Layer**
**Responsibility**: Data representation

**Components**:
- `BaseModel.java` - Base entity with common fields
- `User.java` - User entity
- `Token.java` - Token entity
- `Role.java` - Role entity

**Relationships**:
```
User 1:N Token  (One user has many tokens)
User M:M Role   (Users can have multiple roles)
```

#### 5. **DTO Layer** (Data Transfer Objects)
**Responsibility**: Data transfer between layers and clients

**Components**:
- `LoginRequestDto` - Login request body
- `LoginResponseDto` - Login response with token
- `SignUpRequestDto` - Signup request
- `UserDto` - User information (no password)
- `LogOutRequestDto` - Logout request
- `SendEmailDto` - Email event data

**Benefits**:
- Separate DTOs from entities
- Hide sensitive fields (password)
- Flexible API contracts
- Version management

#### 6. **Configuration Layer**
**Responsibility**: Application-wide configuration

**Components**:
- `ApplicationConfiguration.java` - Bean definitions
- `SecurityConfiguration.java` - Spring Security setup

**Configurations**:
- BCryptPasswordEncoder bean
- Kafka configuration
- Spring Security filters
- CORS policy (if needed)
- OAuth2 Authorization Server setup

---

## Authentication Flow

### Detailed Authentication Sequence

#### Signup Flow

```
1. Client sends: POST /users/signup
   {
     "name": "John",
     "email": "john@example.com",
     "password": "password123"
   }

2. UserController.signUp() receives request
   - Creates SignUpRequestDto
   - Calls userService.signUp()

3. UserServiceImpl.signUp() processes:
   a. Create new User object
   b. Extract name, email, password
   c. Encrypt password: BCryptPasswordEncoder.encode(password)
   d. Save encrypted user to database
   e. Create SendEmailDto event
   f. Publish to Kafka topic "sendEmail"

4. Response sent to client:
   UserDto {
     "id": 1,
     "name": "John",
     "email": "john@example.com"
   }

5. Email Service (async):
   - Consumes "sendEmail" event from Kafka
   - Sends welcome email to john@example.com
```

#### Login Flow

```
1. Client sends: POST /users/login
   {
     "email": "john@example.com",
     "password": "password123"
   }

2. UserController.login() receives request
   - Creates LoginRequestDto
   - Calls userService.login()

3. UserServiceImpl.login() processes:
   a. Query: findByEmail("john@example.com")
   b. If NOT found: return null (HTTP 200 with null)
   c. If found:
      - Get encrypted password from DB
      - Use BCryptPasswordEncoder.matches(inputPassword, dbPassword)
      - If NO match: return null
      - If match:
        i. Generate random 128-char token
        ii. Set expiry: NOW + 30 days
        iii. Create Token object linked to user
        iv. Save token to database
        v. Return Token object

4. Response sent to client:
   LoginResponseDto {
     "tokenValue": "abc123def456..."
   }

5. Client stores token (localStorage, sessionStorage, cookies)
```

#### Token Validation Flow

```
1. Client sends: GET /users/validate/{tokenValue}

2. UserController.validateToken() receives request
   - Extracts token from path
   - Calls userService.validateToken(tokenValue)

3. UserServiceImpl.validateToken() processes:
   Query: findByValueAndDeletedAndExpiryAtGreaterThan(
     tokenValue: "abc123...",
     deleted: false,
     expiryAt: NOW
   )
   
   Check conditions:
   a. Token value matches in DB
   b. Token NOT deleted (deleted = false)
   c. Token NOT expired (expiryAt > NOW)
   
   If ANY condition fails: return null
   If ALL conditions pass: return token.getUser()

4. Response sent to client:
   - If valid: HTTP 200 OK with UserDto
   - If invalid: HTTP 401 Unauthorized with null
```

#### Logout Flow

```
1. Client sends: GET /users/logout
   {
     "tokenValue": "abc123def456..."
   }

2. UserController.logOut() receives request
   - Creates LogOutRequestDto
   - Calls userService.logout(tokenValue)

3. UserServiceImpl.logout() processes:
   a. Query: findByValueAndDeletedAndExpiryAtGreaterThan(
        tokenValue, deleted=false, expiryAtGreaterThan=NOW
      )
   b. If NOT found: return false
   c. If found:
      - Set token.setDeleted(true)
      - Save updated token
      - return true

4. Response sent to client:
   - If success: HTTP 200 OK with true
   - If fail: HTTP 401 Unauthorized with false

5. Client deletes local token copy
```

---

## Database Architecture

### Schema Design

**Primary Entities**:
1. **users** - User account information
2. **tokens** - Authentication tokens
3. **roles** - Role definitions
4. **users_roles** - M:M mapping between users and roles

### Relationships

```
┌─────────────────────────────────────┐
│ Database: userservicefeb25          │
├─────────────────────────────────────┤
│                                     │
│  ┌──────────────────────────────┐   │
│  │ users (1)                    │   │
│  ├──────────────────────────────┤   │
│  │ id (PK)                      │   │
│  │ name                         │   │
│  │ email (UNIQUE)               │   │
│  │ password (encrypted)         │   │
│  │ created_at                   │   │
│  │ updated_at                   │   │
│  │ deleted                      │   │
│  └──┬───────────────────────────┘   │
│     │ 1:N                           │
│     │                               │
│  ┌──┴───────────────────────────┐   │
│  │ tokens (N)                   │   │
│  ├──────────────────────────────┤   │
│  │ id (PK)                      │   │
│  │ value (UNIQUE, 128-char)     │   │
│  │ user_id (FK) ─────┐          │   │
│  │ expiry_at         │          │   │
│  │ deleted           │          │   │
│  │ created_at        │          │   │
│  │ updated_at        │          │   │
│  └──────────────────────────────┘   │
│     │                               │
│     └────────────────┐              │
│                      │              │
│  ┌──────────────────────────────┐   │
│  │ users_roles (M:M)            │   │
│  ├──────────────────────────────┤   │
│  │ user_id (FK)                 │   │
│  │ roles_id (FK)                │   │
│  │ PRIMARY KEY (user_id, roles) │   │
│  └──────────────────────────────┘   │
│     │                               │
│     │ M:M                           │
│     │                               │
│  ┌──┴───────────────────────────┐   │
│  │ roles                        │   │
│  ├──────────────────────────────┤   │
│  │ id (PK)                      │   │
│  │ role_name (UNIQUE)           │   │
│  │ description                  │   │
│  │ created_at                   │   │
│  │ updated_at                   │   │
│  └──────────────────────────────┘   │
│                                     │
└─────────────────────────────────────┘
```

### Query Performance

**Indexes**:
1. `users(email)` - For findByEmail() queries
2. `tokens(value)` - For validateToken() queries
3. `tokens(user_id, deleted, expiry_at)` - Composite index for validation
4. `users_roles(user_id, roles_id)` - For role lookups

**Query Patterns**:
```java
// Most frequent queries:
findByEmail(String email)  // Index on email
findByValueAndDeletedAndExpiryAtGreaterThan()  // Composite index
```

---

## Configuration Management

### Application Properties

**location**: `src/main/resources/application.properties`

**Key Configurations**:
```properties
# Server
spring.application.name=UserServiceFeb25
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/userservicefeb25
spring.datasource.username=userservicefeb25user
spring.datasource.password=<password>
spring.jpa.hibernate.ddl-auto=update

# Kafka
spring.kafka.bootstrap-servers=localhost:9092

# Logging
logging.level.org.springframework.security.*=trace
logging.level.org.springframework.web.*=trace
```

### Spring Security Configuration

**SecurityConfiguration Bean**:
- Defines security filters
- Configures CORS (if needed)
- Sets up OAuth2 settings
- Configures authentication manager

### Application Configuration

**ApplicationConfiguration Bean**:
- BCryptPasswordEncoder bean (password hashing)
- ObjectMapper bean (JSON serialization)
- KafkaTemplate bean (event publishing)

---

## Scalability Considerations

### Current Scalability

**Stateless Design**:
- No server-side sessions
- Token-based authentication
- Can run multiple instances
- Load balancer friendly

**Benefits**:
- Horizontal scaling
- No sticky sessions needed
- Database handles state
- Easy failover

### Future Enhancements

**1. Caching Layer**:
```
Redis Cache for:
- User lookups (by email)
- Token validation (by value)
- Role information

Performance: Reduce DB queries 10x
```

**2. Database Optimization**:
```
- Read replicas for validation queries
- Write master for user creation/updates
- Connection pooling (HikariCP)
```

**3. Rate Limiting**:
```
- Limit signup/login attempts
- Prevent brute force attacks
- Token-based rate limiting
```

**4. Circuit Breaker**:
```
- Kafka failure handling
- Graceful degradation
- Retry logic
```

**5. Monitoring & Metrics**:
```
- Prometheus metrics
- Application logging
- Performance tracking
- Error rate monitoring
```

---

## Security Considerations

### Authentication Security

**Password Encryption**:
- BCrypt with random salt
- 10 rounds (configurable)
- Cannot reverse-engineer password

**Token Security**:
- Random 128-character alphanumeric
- URL-safe characters
- Expires after 30 days
- Can be revoked (logout)

### Response Security

**No Password in Response**:
```java
public class UserDto {
    private Long id;
    private String name;
    private String email;
    // Password is NEVER serialized
}
```

### Database Security

**Password Storage**:
- Always encrypted with BCrypt
- Random salt per user
- Cannot be recovered
- Can only be reset/changed

---

## Error Handling Strategy

### Common Error Scenarios

```
1. User not found in signup: Return null
2. Invalid password in login: Return null
3. Expired token in validation: Return null
4. Token already deleted: Return null
5. Database error: Throw exception, return 500
```

### HTTP Status Codes

```
200 OK - Operation successful
401 Unauthorized - Invalid credentials or token
400 Bad Request - Invalid input
500 Internal Server Error - Database or system error
```

---

*Last Updated: May 16, 2026*


