# UserServiceFeb25 — Diagrams & Visualizations

> 📊 Visual representations of UserServiceFeb25 system architecture, flows, and relationships.

---

## Table of Contents
1. [System Architecture Diagram](#system-architecture-diagram)
2. [Component Diagram](#component-diagram)
3. [Entity Relationship Diagram](#entity-relationship-diagram)
4. [Signup Sequence Diagram](#signup-sequence-diagram)
5. [Login Sequence Diagram](#login-sequence-diagram)
6. [Token Validation Sequence Diagram](#token-validation-sequence-diagram)
7. [Logout Sequence Diagram](#logout-sequence-diagram)
8. [Class Diagram](#class-diagram)
9. [Deployment Diagram](#deployment-diagram)
10. [Data Flow Diagram](#data-flow-diagram)

---

## System Architecture Diagram

### Complete System Overview

```
┌─────────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                               │
│              (Web Browser, Mobile App, API Client)                 │
└────────────────┬────────────────────────────────────────────────────┘
                 │ HTTP/HTTPS Requests
                 │
┌────────────────▼────────────────────────────────────────────────────┐
│                      API GATEWAY / ROUTER                          │
│                   Spring DispatcherServlet                         │
└────────────────┬────────────────────────────────────────────────────┘
                 │
    ┌────────────┼────────────┐
    │            │            │
    ▼            ▼            ▼
┌─────────┐  ┌─────────┐  ┌─────────┐
│ Signup  │  │  Login  │  │Validate │
│ Handler │  │ Handler │  │ Handler │
└────┬────┘  └────┬────┘  └────┬────┘
     │            │            │
     └────────────┼────────────┘
                  ▼
     ┌────────────────────────┐
     │  UserController        │
     │  (@RestController)     │
     └────────┬───────────────┘
              │
              ▼
     ┌────────────────────────┐
     │  UserService (I/F)     │
     └────────┬───────────────┘
              │
              ▼
     ┌────────────────────────┐
     │ UserServiceImpl         │
     │ - Business Logic       │
     │ - Password Crypto      │
     │ - Token Mgmt           │
     │ - Kafka Publish        │
     └───┬────────┬───────┬───┘
         │        │       │
    ┌────▼─┐ ┌───▼──┐ ┌──▼────┐
    │DAO  │ │DAO  │ │Kafka  │
    │User │ │Token │ │Client │
    └────┬─┘ └───┬──┘ └──┬────┘
         │       │       │
         └───────┼───────┘
                 ▼
    ┌────────────────────────┐
    │   MySQL Database       │
    │  - users table         │
    │  - tokens table        │
    │  - roles table         │
    └────────────────────────┘
```

---

## Component Diagram

### Internal Component Relationships

```
┌──────────────────────────────────────────────────────────┐
│                    UserServiceFeb25                      │
├──────────────────────────────────────────────────────────┤
│                                                          │
│  ┌─────────────────────────────────────────────────┐   │
│  │ Presentation Layer                             │   │
│  ├─────────────────────────────────────────────────┤   │
│  │                                                 │   │
│  │  ┌──────────────┐  ┌──────────────┐           │   │
│  │  │ UserController   │ ControllerAdvice   │  │   │
│  │  │ - signup()   │  │ - Error Handling   │  │   │
│  │  │ - login()    │  │ - Exception Mgmt   │  │   │
│  │  │ - logout()   │  │                    │  │   │
│  │  │ - validate() │  └──────────────┘    │  │   │
│  │  └──────┬───────┘                      │  │   │
│  └─────────┼──────────────────────────────┘  │
│            │                                  │
│  ┌─────────▼──────────────────────────────┐  │
│  │ Business Logic Layer                  │  │
│  ├───────────────────────────────────────┤  │
│  │                                       │  │
│  │  ┌────────────────────────────────┐   │  │
│  │  │ UserService (Interface)        │   │  │
│  │  ├────────────────────────────────┤   │  │
│  │  │ + login()                      │   │  │
│  │  │ + signUp()                     │   │  │
│  │  │ + validateToken()              │   │  │
│  │  │ + logout()                     │   │  │
│  │  └────────┬─────────────────────────  │  │
│  │           │                         │  │
│  │  ┌────────▼─────────────────────┐   │  │
│  │  │ UserServiceImpl (Impl)        │   │  │
│  │  ├──────────────────────────────┤   │  │
│  │  │ - login(email, password)     │   │  │
│  │  │ - signUp(name, email, pwd)   │   │  │
│  │  │ - validateToken(tokenValue)  │   │  │
│  │  │ - logout(tokenValue)         │   │  │
│  │  └────────┬─────────────────────┘   │  │
│  └──────────┼────────────────────────┘  │
│             │                            │
│  ┌──────────▼──────────────────────────┐ │
│  │ Data Access Layer (Repositories)   │ │
│  ├───────────────────────────────────┤ │
│  │                                   │ │
│  │  ┌─────────────────┐              │ │
│  │  │ UserRepository  │              │ │
│  │  │ - save()        │              │ │
│  │  │ - findByEmail() │              │ │
│  │  └────────┬────────┘              │ │
│  │           │                       │ │
│  │  ┌────────▼────────┐              │ │
│  │  │ TokenRepository │              │ │
│  │  │ - save()        │              │ │
│  │  │ - find()        │              │ │
│  │  └─────────────────┘              │ │
│  └───────────────────────────────────┘ │
│             │                           │
│  ┌──────────▼──────────────────────────┐ │
│  │ External Service Integration       │ │
│  ├───────────────────────────────────┤ │
│  │                                   │ │
│  │  ┌─────────────────────────────┐  │ │
│  │  │ MySQL Database Handler      │  │ │
│  │  │ - JPA/Hibernate ORM         │  │ │
│  │  └─────────────────────────────┘  │ │
│  │                                   │ │
│  │  ┌─────────────────────────────┐  │ │
│  │  │ Kafka Client                │  │ │
│  │  │ - Event Publishing          │  │ │
│  │  │ - Message Serialization     │  │ │
│  │  └─────────────────────────────┘  │ │
│  │                                   │ │
│  │  ┌─────────────────────────────┐  │ │
│  │  │ Security Components         │  │ │
│  │  │ - BCryptPasswordEncoder     │  │ │
│  │  │ - Spring Security Filters   │  │ │
│  │  └─────────────────────────────┘  │ │
│  └───────────────────────────────────┘ │
│                                         │
└─────────────────────────────────────────┘
```

---

## Entity Relationship Diagram

### Database Table Relationships

```
┌─────────────────────────────┐
│         users               │
├─────────────────────────────┤
│ id (PK)          BIGINT     │
│ name             VARCHAR    │
│ email (UNIQUE)   VARCHAR    │
│ password         VARCHAR    │
│ created_at       DATETIME   │
│ updated_at       DATETIME   │
│ deleted          BOOLEAN    │
└──────────┬──────────────────┘
           │
           │ 1:N
           │
           ▼
┌─────────────────────────────┐
│       tokens                │
├─────────────────────────────┤
│ id (PK)          BIGINT     │
│ value (UNIQUE)   VARCHAR    │
│ user_id (FK)     BIGINT ────┼─┐
│ expiry_at        DATETIME   │ │ References
│ deleted          BOOLEAN    │ │
│ created_at       DATETIME   │ │
│ updated_at       DATETIME   │ │
└─────────────────────────────┘ │
                                │
┌───────────────────────────────┘
│
│  M:M through join table
│
│ ┌─────────────────────────────┐
│ │   users_roles (join table)  │
│ ├─────────────────────────────┤
│ │ user_id (FK) ────┐          │
│ │ roles_id (FK) ─┐ │          │
│ │ PK (both FKs)  │ │          │
│ └──────┬──────────┼┘          │
├────────┘          │           │
│                   │           │
│                   ▼           │
│        ┌──────────────────────▼──┐
└────────►│       roles            │
         ├───────────────────────┤
         │ id (PK)      BIGINT   │
         │ role_name    VARCHAR  │
         │ description  VARCHAR  │
         │ created_at   DATETIME │
         │ updated_at   DATETIME │
         └───────────────────────┘
```

---

## Signup Sequence Diagram

### Step-by-step Signup Process

```
User                Browser              UserController        UserServiceImpl       MySQL          Kafka
│                     │                      │                    │                  │               │
│ Signup form filled  │                      │                    │                  │               │
├────────────────────►│                      │                    │                  │               │
│                     │ POST /users/signup   │                    │                  │               │
│                     ├─────────────────────►│                    │                  │               │
│                     │                      │ signUp(name, email, password)          │               │
│                     │                      ├───────────────────►│                  │               │
│                     │                      │                    │ Create User      │               │
│                     │                      │                    │ Encode password  │               │
│                     │                      │                    │ (BCrypt)         │               │
│                     │                      │                    │                  │               │
│                     │                      │                    │ INSERT user      │               │
│                     │                      │                    ├─────────────────►│               │
│                     │                      │                    │                  │ INSERT OK    │
│                     │                      │                    │◄─────────────────┤               │
│                     │                      │                    │ (get user id)    │               │
│                     │                      │                    │                  │               │
│                     │                      │                    │ Create SendEmailDto              │
│                     │                      │                    │ {email, subject, body}          │
│                     │                      │                    │                  │               │
│                     │                      │                    │ Publish to Kafka─┼──────────────┤
│                     │                      │                    │ topic: "sendEmail"               │
│                     │                      │                    │                  │  Event added │
│                     │                      │                    │                  │ to queue     │
│                     │                      │                    │                  │◄──────────────┤
│                     │                      │                    │                  │               │
│                     │                      │◄───────────────────┤                  │               │
│                     │                      │ Return UserDto     │                  │               │
│                     │    HTTP 200 + UserDto                    │                  │               │
│                     │◄─────────────────────┤                    │                  │               │
│◄────────────────────┤                      │                    │                  │               │
│ User created!       │                      │                    │                  │               │
│ (no password shown) │                      │                    │                  │               │
        ...                                  ...                  ...                ...             ...
│                     │                      │                    │                  │               │
│                     │                      │                    │                  │        Email Service
│                     │                      │                    │                  │        consumes event
│                     │                      │                    │                  │        Sends welcome
│                     │                      │                    │                  │        email async
│                     │                      │                    │                  │               │
```

---

## Login Sequence Diagram

### Step-by-step Login Process

```
User              Browser             UserController      UserServiceImpl       MySQL           Response
│                   │                      │                   │                 │                │
│ Enter credentials │                      │                   │                 │                │
├──────────────────►│                      │                   │                 │                │
│                   │ POST /users/login    │                   │                 │                │
│                   │ {email, password}    │                   │                 │                │
│                   ├───────────────────────►│                 │                 │                │
│                   │                      │ login(email, pwd)  │                 │                │
│                   │                      ├────────────────────►│                │                │
│                   │                      │                    │ Query: findByEmail()            │
│                   │                      │                    ├────────────────────►           │
│                   │                      │                    │                  SELECT * WHERE│
│                   │                      │                    │                  email = ?      │
│                   │                      │                    │                  │              │
│                   │                      │                    │◄────────────────────           │
│                   │                      │                    │ User record       │              │
│                   │                      │                    │ (id, name, email, encrypted pwd)
│                   │                      │                    │                  │              │
│                   │                      │  Password check:   │                  │              │
│                   │                      │  BCrypt.matches()  │                  │              │
│                   │                      │  (input vs stored) │                  │              │
│                   │                      │                    │                  │              │
│                   │                      │  ✓ Match!          │                  │              │
│                   │                      │                    │ Generate token   │              │
│                   │                      │                    │ - Random 128 char               │
│                   │                      │                    │ - Expiry: NOW + 30d            │
│                   │                      │                    │ - Create Token obj             │
│                   │                      │                    │                                 │
│                   │                      │                    │ INSERT token     │              │
│                   │                      │                    ├────────────────────►          │
│                   │                      │                    │                  INSERT OK    │
│                   │                      │                    │◄────────────────────          │
│                   │                      │                    │ token.id returned │            │
│                   │                      │                    │                  │              │
│                   │                      │◄────────────────────┤                  │              │
│                   │                      │ Return Token       │                  │              │
│                   │    HTTP 200 OK       │                  │                │              │
│                   │    {tokenValue}      │                  │                │              │
│                   │◄───────────────────────│                  │                │              │
│◄──────────────────┤                       │                  │                │              │
│ Login successful! │                       │                  │                │              │
│ Store token!      │                       │                  │                │              │
```

---

## Token Validation Sequence Diagram

### Token Validation Process

```
Client (3rd party)   Browser/App        UserController      UserServiceImpl        MySQL
│                       │                   │                    │                 │
│ API call with token   │                   │                    │                 │
│ GET /users/validate/abc123...│           │                    │                 │
│────────────────────────────────►          │                    │                 │
│                       │                   │                    │                 │
│                       │ Extract from path │                    │                 │
│                       ├────────────────────►                   │                 │
│                       │                   │ validateToken(token)                 │
│                       │                   ├─────────────────────►               │
│                       │                   │                    │                 │
│                       │                   │  Query:            │                 │
│                       │                   │  findByValueAndDeletedAndExpiryAtGreaterThan()
│                       │                   │                    │                 │
│                       │                   │                    ├────────────────────►
│                       │                   │                    │ SELECT * WHERE  │
│                       │                   │                    │ value = ? AND   │
│                       │                   │                    │ deleted = 0 AND │
│                       │                   │                    │ expiry_at > NOW │
│                       │                   │                    │                 │
│                       │                   │                    │◄────────────────────
│                       │                   │                    │ Token record    │
│                       │                   │                    │ (if found)       │
│                       │                   │                    │                 │
│                ┌──────┴─────────┐         │                    │                 │
│                │                │         │                    │                 │
│       Valid    │      Invalid/   │        │                    │                 │
│       Token?   │      Expired?   │        │                    │                 │
│                │                │        │                    │                 │
│                ▼                ▼        │                    │                 │
│       Return   │       Return    │       │                    │                 │
│       User     │       null     │       │                    │                 │
│                │                │       │                    │                 │
│       ┌────────┴────────┐       │       │                    │                 │
│       ▼                 ▼       │       │                    │                 │
│    token.getUser()      │       │       │                    │                 │
│       │                 │       │       │                    │                 │
│       │  ┌──────────────┘       │       │                    │                 │
│       │  │                      │       │                    │                 │
│       ▼  ▼                      │       │                    │                 │
│     Fetch Associated User       │       │                    │                 │
│       │                         │       │                    │                 │
│       ├────────────────────────────────►│                    │                 │
│       │                         │       │◄─────────────────────┤                 │
│       │                         │       │ User record         │
│       │       return UserDto    │       │                    │                 │
│       │◄────────────────────────┤       │                    │                 │
│       │ with HTTP 200           │       │                    │                 │
│       │                         │       │                    │                 │
│       │           return null   │       │                    │                 │
│       │◄───────────────────────────────┤ with HTTP 401      │                 │
│       │                                │                    │                 │
```

---

## Logout Sequence Diagram

### Logout Process

```
Client              Browser/App         UserController      UserServiceImpl         MySQL
│                      │                    │                   │                 │
│ Call logout API      │                    │                   │                 │
│ {tokenValue}         │                    │                   │                 │
├─────────────────────►│                    │                   │                 │
│                      │ GET /users/logout  │                   │                 │
│                      │ {tokenValue}       │                   │                 │
│                      ├──────────────────────►                 │                 │
│                      │                    │ logout(tokenValue)│                 │
│                      │                    ├────────────────────►                │
│                      │                    │                   │ Query: find()   │
│                      │                    │                   │ value && !deleted
│                      │                    │                   │ && expiry > NOW │
│                      │                    │                   ├────────────────────►
│                      │                    │                   │ SELECT * WHERE  │
│                      │                    │                   │ value = ? ...    │
│                      │                    │                   │                 │
│                      │                    │                   │◄────────────────────
│                      │                    │                   │ Token record    │
│                      │                    │                   │                 │
│                      │                    │  IF NOT found:    │                 │
│                      │                    │  ├─► return false │                 │
│                      │                    │  │                │                 │
│                      │                    │  IF found:        │                 │
│                      │                    │  ├─► Mark deleted │                 │
│                      │                    │  │  token.deleted = true            │
│                      │                    │  │                │                 │
│                      │                    │  └─► UPDATE token │                 │
│                      │                    │  token.id SET     │                 │
│                      │                    │  deleted = true   │                 │
│                      │                    │                   ├────────────────────►
│                      │                    │                   │ UPDATE WHERE    │
│                      │                    │                   │ id = ?          │
│                      │                    │                   │                 │
│                      │                    │                   │◄────────────────────
│                      │                    │                   │ UPDATE OK       │
│                      │                    │                   │                 │
│                      │                    │                   │ return true     │
│                      │                    │◄────────────────────┤                 │
│                      │    HTTP 200 OK     │                   │                 │
│                      │    {true}          │                   │                 │
│                      │◄──────────────────────                 │                 │
│                      │                    │                   │                 │
│◄─────────────────────┤                    │                   │                 │
│ Logged out!          │                    │                   │                 │
│ Delete local token   │                    │                   │                 │
```

---

## Class Diagram

### Java Classes and Relationships

```
┌────────────────────────────────────────┐
│         UserController                 │
├────────────────────────────────────────┤
│ - userService: UserService             │
├────────────────────────────────────────┤
│ + signUp(SignUpRequestDto)             │
│ + login(LoginRequestDto)               │
│ + validateToken(token: String)         │
│ + logOut(LogOutRequestDto)             │
└────────────────────────────────────────┘
           │
           │ uses
           ▼
┌────────────────────────────────────────┐
│ <<interface>> UserService              │
├────────────────────────────────────────┤
│ + login(email, password): Token        │
│ + signUp(name, email, password): User  │
│ + validateToken(tokenValue): User      │
│ + logout(tokenValue): Boolean          │
└────────────────────────────────────────┘
           ▲
           │ implements
           │
┌───────────┴──────────────────────────┐
│    UserServiceImpl                    │
├──────────────────────────────────────┤
│ - encoder: BCryptPasswordEncoder     │
│ - userRepository: UserRepository     │
│ - tokenRepository: TokenRepository   │
│ - kafkaTemplate: KafkaTemplate       │
│ - objectMapper: ObjectMapper         │
├──────────────────────────────────────┤
│ + login(email, password): Token      │
│ + signUp(name, email, password): User│
│ + validateToken(tokenValue): User    │
│ + logout(tokenValue): Boolean        │
└──────────────────────────────────────┘
           │          │
           │          │ uses
           │          │
    ┌──────┴──────┐   ▼
    │ User        │ ┌───────────────────┐
    │ Token       │ │ UserRepository    │
    │             │ │ (extends          │
    │             │ │ JpaRepository)    │
    │             │ └───────────────────┘
    └─────────────┘
                     ┌────────────────────┐
                     │ TokenRepository    │
                     │ (extends           │
                     │ JpaRepository)     │
                     └────────────────────┘

┌────────────────────────────────┐
│   User Entity                  │
├────────────────────────────────┤
│ - id: Long (PK)                │
│ - name: String                 │
│ - email: String (UNIQUE)       │
│ - password: String (encrypted) │
│ - roles: List<Role> (M:M)      │
│ - createdAt: DateTime          │
│ - updatedAt: DateTime          │
│ - deleted: Boolean             │
└────────────────────────────────┘
           │ 1:N
           ▼
┌────────────────────────────────┐
│   Token Entity                 │
├────────────────────────────────┤
│ - id: Long (PK)                │
│ - value: String (128-char)     │
│ - user: User (FK)              │
│ - expiryAt: DateTime           │
│ - deleted: Boolean             │
│ - createdAt: DateTime          │
│ - updatedAt: DateTime          │
└────────────────────────────────┘
```

---

## Deployment Diagram

### Production Deployment Architecture

```
┌──────────────────────────────────────────────────────────────────────┐
│                    CLIENT TIER                                       │
│               (Web Browser, Mobile Client)                           │
└───────────────────────────┬──────────────────────────────────────────┘
                            │ HTTPS
                            │
┌───────────────────────────▼──────────────────────────────────────────┐
│                    API GATEWAY / LOAD BALANCER                       │
│                    (Nginx / AWS ALB)                                 │
└───────────────────────────┬──────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
        ▼                   ▼                   ▼
┌────────────────┐ ┌────────────────┐ ┌────────────────┐
│  Instance #1   │ │  Instance #2   │ │  Instance #3   │
│  UserService   │ │  UserService   │ │  UserService   │
│  Port: 8080    │ │  Port: 8080    │ │  Port: 8080    │
│ (Spring Boot)  │ │ (Spring Boot)  │ │ (Spring Boot)  │
└────────┬───────┘ └────────┬───────┘ └────────┬───────┘
         │                  │                  │
         └──────────────────┼──────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────────────┐
│                  PERSISTENCE TIER                                   │
├──────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  ┌────────────────────────┐      ┌───────────────────┐             │
│  │   MySQL Database       │      │  Kafka Broker     │             │
│  │   (Master)             │      │  (Message Bus)    │             │
│  │ - users                │      │  - sendEmail      │             │
│  │ - tokens               │      │  - events         │             │
│  │ - roles                │      │  - partitions     │             │
│  │ - Connection Pool      │      │                   │             │
│  │   (HikariCP)           │      │  ┌─────────────┐  │             │
│  └────────┬───────────────┘      │  │ Partitions: │  │             │
│           │                      │  │ #0, #1, #2  │  │             │
│  ┌────────▼─────────────┐        │  └─────────────┘  │             │
│  │   MySQL Read Replica │        └───────────────────┘             │
│  │    (Optional)        │                                           │
│  └──────────────────────┘        ┌───────────────────┐             │
│                                  │  Email Service   │             │
│                                  │  (Consumer)      │             │
│                                  │ - Kafka Consumer │             │
│                                  │ - Email Sender   │             │
│                                  └───────────────────┘             │
│                                                                    │
└────────────────────────────────────────────────────────────────────┘
```

---

## Data Flow Diagram

### Complete Data Flow (Level 1)

```
┌──────────────────┐
│   User Request   │
│ (Signup/Login)   │
└────────┬─────────┘
         │
         ▼
    [VALIDATE]
    - Validate request
    - Parse JSON
         │
         ▼
    [AUTHENTICATE]
    (for login)
    - Find user by email
    - Check password
         │
         ▼
    [PROCESS]
    - Signup: Create user, encrypt pwd
    - Login: Generate token
    - Validate: Check token validity
    - Logout: Mark token deleted
         │
         ▼
    [PERSIST]
    - Save to database
    - MySQL INSERT/UPDATE
         │
         ▼
    [NOTIFY] (Kafka)
    - Publish email event
    - For signup only
         │
         ▼
┌──────────────────┐
│  API Response    │
│ Success/Error    │
└──────────────────┘
```

---

*Last Updated: May 16, 2026*


