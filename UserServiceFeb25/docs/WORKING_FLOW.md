# UserServiceFeb25 — Working Flow & Sequence Diagrams

> 🔄 Detailed working flow documentation with comprehensive sequence diagrams.

---

## Table of Contents
1. [High-Level Request/Response Flow](#high-level-requestresponse-flow)
2. [Detailed Signup Flow](#detailed-signup-flow)
3. [Detailed Login Flow](#detailed-login-flow)
4. [Detailed Token Validation Flow](#detailed-token-validation-flow)
5. [Detailed Logout Flow](#detailed-logout-flow)
6. [Error Handling Flow](#error-handling-flow)
7. [Data Transformation Details](#data-transformation-details)

---

## High-Level Request/Response Flow

### Universal Request/Response Pattern

```
┌─────────────────────────────────┐
│    HTTP Request Arrives         │
│  (POST/GET with JSON body)      │
└────────┬────────────────────────┘
         │
         ▼
┌─────────────────────────────────┐
│  Spring DispatcherServlet       │
│  - Parse HTTP request           │
│  - Route to controller          │
└────────┬────────────────────────┘
         │
         ▼
┌─────────────────────────────────┐
│  UserController                 │
│  - Extract request body         │
│  - Validate format              │
│  - Call service layer           │
└────────┬────────────────────────┘
         │
         ▼
┌─────────────────────────────────┐
│  UserServiceImpl                 │
│  - Execute business logic       │
│  - Database operations          │
│  - Event publishing             │
└────────┬────────────────────────┘
         │
         ├─ Success ──────┐
         │                │
         ├─ Failure ──────┤
         │                │
         ▼                ▼
┌────────────────┐ ┌──────────────┐
│ Success Response   │ Error Response  │
│ HTTP 200 OK    │ │ HTTP 401/500    │
│ (JSON or null) │ │ (error message) │
└────────┬───────┘ └────────┬─────┘
         │                 │
         └────────┬────────┘
                  ▼
        ┌─────────────────────┐
        │ HTTP Response       │
        │ Sent to Client      │
        └─────────────────────┘
```

---

## Detailed Signup Flow

### Step-by-Step Signup Process

**Step 1: Client Initiates Signup**
```
POST /users/signup
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

**Step 2: DispatcherServlet Routes Request**
```
- Receives HTTP POST request
- Matches to POST /users/signup
- Extracts JSON body
- Creates SignUpRequestDto object
- Calls UserController.signUp()
```

**Step 3: UserController.signUp() Handles**
```java
@PostMapping("/signup")
public UserDto signUp(@RequestBody SignUpRequestDto signUpRequestDto) {
    User user = userService.signUp(
        signUpRequestDto.getName(),        // "John Doe"
        signUpRequestDto.getEmail(),       // "john@example.com"
        signUpRequestDto.getPassword()     // "SecurePassword123!"
    );
    
    return UserDto.fromModel(user);
}
```

**Step 4: UserServiceImpl.signUp() Processes**
```
A. Create new User object
   - user.setName("John Doe")
   - user.setEmail("john@example.com")

B. Encrypt password with BCrypt
   - Input: "SecurePassword123!"
   - Process: BCryptPasswordEncoder.encode(password)
   - Output: "$2a$10$KIXx...encrypted_hash...xyz" (60 chars)
   - Result: user.setPassword(encrypted)

C. Save user to database
   - UserRepository.save(user)
   - MySQL INSERT into users table
   - Returns: User object with generated ID (e.g., id = 1)

D. Create email event
   - SendEmailDto emailDto = new SendEmailDto()
   - emailDto.setEmail("john@example.com")
   - emailDto.setSubject("Welcome to Scaler!!")
   - emailDto.setBody("Happy to have you onboard.")

E. Publish to Kafka
   - ObjectMapper.writeValueAsString(emailDto)
   - KafkaTemplate.send("sendEmail", jsonString)
   - Event queued for EmailService to process

F. Return user
   - return user (with id, name, email)
```

**Step 5: UserDto Conversion**
```java
public class UserDto {
    private Long id;       // 1
    private String name;   // "John Doe"
    private String email;  // "john@example.com"
    
    // Password is NEVER included in DTO
    // Note: password field is not serialized
}
```

**Step 6: HTTP Response**
```
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**Step 7: Async Email Processing**
```
(Happens independently, after response sent)
- EmailService consumes "sendEmail" event from Kafka
- Extracts email, subject, body
- Sends SMTP email to john@example.com
- Email received: "Welcome to Scaler!!"
```

### Signup Flow Diagram

```
Timeline
═════════════════════════════════════════════════════════════

T0: Client sends signup request
T1: Request routed to UserController
T2: Controller calls UserService
T3: Service creates user object
T4: Service encrypts password
T5: Service saves user to MySQL
T6: Service publishes Kafka event
T7: Service returns user object
T8: Controller converts to UserDto
T9: HTTP 200 OK response sent to client

═ RESPONSE SENT TO CLIENT ═

T10: EmailService consumes Kafka event
T11: Email is sent asynchronously
T12: (Client doesn't wait for email)
```

---

## Detailed Login Flow

### Step-by-Step Login Process

**Step 1: Client Initiates Login**
```
POST /users/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

**Step 2: UserController.login() Handles**
```java
@PostMapping("/login")
public LoginResponseDto login(@RequestBody LoginRequestDto loginRequestDto) {
    Token token = userService.login(
        loginRequestDto.getEmail(),     // "john@example.com"
        loginRequestDto.getPassword()   // "SecurePassword123!"
    );

    LoginResponseDto loginResponseDto = new LoginResponseDto();
    loginResponseDto.setTokenValue(token.getValue());
    
    return loginResponseDto;
}
```

**Step 3: UserServiceImpl.login() - Phase 1: User Lookup**
```
A. Query database by email
   SELECT * FROM users WHERE email = 'john@example.com'

B. Check if user exists
   ├─ NOT found:
   │   └─ return null
   │
   └─ Found:
       └─ User user = optionalUser.get()
```

**Step 4: UserServiceImpl.login() - Phase 2: Password Validation**
```
A. Extract encrypted password from database
   - user.getPassword() = "$2a$10$KIXx...encrypted_hash...xyz"

B. Validate password using BCrypt
   - Input: password = "SecurePassword123!" (plain text)
   - Input: user.getPassword() = encrypted hash
   - Process: BCryptPasswordEncoder.matches(plain, encrypted)
   - Result: boolean (true or false)

C. Check result
   ├─ NO match (password incorrect):
   │   └─ return null
   │
   └─ MATCH (password correct):
       └─ Continue to token generation
```

**Step 5: UserServiceImpl.login() - Phase 3: Token Generation**
```
A. Create Token object
   - Token token = new Token()

B. Generate random token value
   - RandomStringUtils.randomAlphanumeric(128)
   - Example: "aBc123DeF456GhI789JkL012MnO345PqR678StU901VwX234YzA567BcD890EfG123HiJ456KlM789NoP012QrS345TuV678WxY901ZaB234"
   - Length: Exactly 128 characters
   - Format: Alphanumeric (a-z, A-Z, 0-9)

C. Set token properties
   - token.setValue(generated128CharString)
   - token.setUser(user)
   
D. Calculate and set expiry
   - LocalDate expiry = LocalDate.now().plusDays(30)
   - Example: If today is 2026-05-16
   - Then expiry = 2026-06-15 (30 days later)
   - token.setExpiryAt(expiryDate)

E. Save token to database
   - TokenRepository.save(token)
   - MySQL INSERT into tokens table
   - Returns: Token object with generated ID

F. Return token object
   - return token
```

**Step 6: LoginResponseDto Creation**
```java
public class LoginResponseDto {
    private String tokenValue;  // "aBc123...234"
}
```

**Step 7: HTTP Response**
```
HTTP/1.1 200 OK
Content-Type: application/json

{
  "tokenValue": "aBc123DeF456GhI789JkL012MnO345PqR678StU901VwX234YzA567BcD890EfG123HiJ456KlM789NoP012QrS345TuV678WxY901ZaB234"
}
```

**Step 8: Client Processing**
```
- Client receives token
- Stores token:
  ├─ Browser: localStorage, sessionStorage, or cookies
  ├─ Mobile: Secure keychain/keystore
  └─ API Client: In memory or config
- Uses token for future authenticated requests
```

### Database State After Login
```
Before:
users:
  id=1, name="John Doe", email="john@example.com", password="$2a$10$..."

tokens: (empty or other users' tokens)

After:
users:
  (unchanged)

tokens table:
  id=101,
  value="aBc123DeF456GhI789...",
  user_id=1,
  expiry_at=2026-06-15 00:00:00,
  deleted=false,
  created_at=2026-05-16 10:30:00,
  updated_at=2026-05-16 10:30:00
```

---

## Detailed Token Validation Flow

### Step-by-Step Token Validation Process

**Step 1: Client Sends Authenticated Request**
```
GET /users/validate/aBc123DeF456GhI789JkL012MnO345PqR678StU901VwX234YzA567BcD890EfG123HiJ456KlM789NoP012QrS345TuV678WxY901ZaB234
```

**Step 2: UserController.validateToken() Handles**
```java
@GetMapping("/validate/{token}")
public ResponseEntity<UserDto> validateToken(
    @PathVariable("token") String tokenValue) {
    
    User user = userService.validateToken(tokenValue);
    
    if(user == null) {
        return new ResponseEntity<>(null, HttpStatus.UNAUTHORIZED);
    } else {
        return new ResponseEntity<>(
            UserDto.fromModel(user),
            HttpStatus.OK
        );
    }
}
```

**Step 3: UserServiceImpl.validateToken() - Database Query**
```
A. Build query with 3 conditions
   SELECT * FROM tokens WHERE
   - value = 'aBc123...ZaB234'        (token value match)
   - AND deleted = false              (not deleted/logout)
   - AND expiry_at > NOW()            (not expired)

B. Execute query
   - Uses composite index (deleted, expiry_at)
   - Fast O(log n) lookup

C. Check results
   ├─ NOT found:
   │   └─ return null
   │
   └─ Found:
       ├─ Get Token object
       ├─ Get associated User
       └─ return user
```

**Step 4: Validation Scenarios**

**Scenario 1: Token NOT found**
```
SELECT * FROM tokens WHERE ...
Result: Empty (no record found)

Reason: Token doesn't exist in DB
Action: return null
Response: HTTP 401 Unauthorized
```

**Scenario 2: Token marked as deleted**
```
SELECT * FROM tokens WHERE
  value = '...'
  AND deleted = false
  AND expiry_at > NOW()
Result: Empty (deleted=true, so filtered out)

Reason: User logged out (deleted=true)
Action: return null
Response: HTTP 401 Unauthorized
```

**Scenario 3: Token EXPIRED**
```
SELECT * FROM tokens WHERE
  value = '...'
  AND deleted = false
  AND expiry_at > NOW()
Result: Empty (expiry_at < NOW, so filtered out)

Reason: Token expired (e.g., 30 days old)
Action: return null
Response: HTTP 401 Unauthorized
```

**Scenario 4: Token VALID**
```
SELECT * FROM tokens WHERE
  value = '...'
  AND deleted = false
  AND expiry_at > NOW()
Result: Token record found
  {
    id: 101,
    value: 'aBc123...',
    user_id: 1,
    expiry_at: '2026-06-15 00:00:00',
    deleted: false
  }

Action:
  - Get token.getUser()
  - Fetch user with id=1
  - return user

Response: HTTP 200 OK with UserDto
```

**Step 5: User Retrieval (if token valid)**
```
A. From Token object, get user_id (e.g., 1)

B. Load User object
   - From Hibernate cache (if available)
   - Or fetch from database
   
C. Build UserDto
   {
     "id": 1,
     "name": "John Doe",
     "email": "john@example.com"
   }

D. Return in ResponseEntity with HTTP 200 OK
```

**Step 6: HTTP Response**

**If Valid**:
```
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**If Invalid**:
```
HTTP/1.1 401 Unauthorized
Content-Type: application/json

null
```

---

## Detailed Logout Flow

### Step-by-Step Logout Process

**Step 1: Client Initiates Logout**
```
GET /users/logout
Content-Type: application/json

{
  "tokenValue": "aBc123DeF456..."
}
```

**Step 2: UserController.logOut() Handles**
```java
@GetMapping("/logout")
public ResponseEntity<Boolean> logOut(
    @RequestBody LogOutRequestDto logOutRequestDto) {
    
    Boolean result = userService.logout(
        logOutRequestDto.getTokenValue()
    );
    
    if(!result) {
        return new ResponseEntity<>(false, HttpStatus.UNAUTHORIZED);
    } else {
        return new ResponseEntity<>(true, HttpStatus.OK);
    }
}
```

**Step 3: UserServiceImpl.logout() Phase 1: Find Token**
```
A. Query database for token
   SELECT * FROM tokens WHERE
   - value = 'aBc123...'
   - AND deleted = false
   - AND expiry_at > NOW()

B. Check if found
   ├─ NOT found:
   │   └─ return false
   │
   └─ Found:
       └─ Token token = optionalToken.get()
```

**Step 4: UserServiceImpl.logout() Phase 2: Mark Deleted**
```
A. Set deleted flag
   - token.setDeleted(true)

B. Save to database
   - UPDATE tokens SET
       deleted = true
     WHERE id = 101

C. Confirm update
   - TokenRepository.save(token)
   - Returns updated Token object

D. Return success
   - return true
```

**Step 5: HTTP Response**

**If Success**:
```
HTTP/1.1 200 OK
Content-Type: application/json

true
```

**If Failure (token not found/already deleted)**:
```
HTTP/1.1 401 Unauthorized
Content-Type: application/json

false
```

**Step 6: Database State After Logout**
```
Before:
tokens:
  id=101,
  value="aBc123DeF456...",
  user_id=1,
  deleted=false,
  expiry_at=2026-06-15 00:00:00

After:
tokens:
  id=101,
  value="aBc123DeF456...",
  user_id=1,
  deleted=true,           ← Changed
  expiry_at=2026-06-15 00:00:00
```

**Step 7: Effect of Logout**
```
- Token is marked as deleted
- Token can NO LONGER be used for validation
- Next validation attempt: returns null (HTTP 401)
- User must login again to get new token
- Old token remains in database (for audit trail)
```

---

## Error Handling Flow

### Error Scenarios and Handling

**1. User Not Found (Signup - Duplicate Email)**
```
Request: Signup with email already exists

Processing:
├─ UserServiceImpl.signUp()
├─ Check: Does email already exist?
├─ YES - Email exists
├─ Throw: Exception or return error

Response:
└─ HTTP 400 Bad Request
   "Email already registered"
```

**2. Invalid Credentials (Login)**
```
Request: Login with wrong email or password

Processing:
├─ UserServiceImpl.login()
├─ Query: SELECT by email
├─ NO match or password wrong
├─ Return: null

Response:
└─ HTTP 200 OK
   null
   (Frontend handles as login failure)
```

**3. Invalid Token (Validation)**
```
Request: Validate with non-existent/expired token

Processing:
├─ UserServiceImpl.validateToken()
├─ Query: SELECT with all conditions
├─ NO match
├─ Return: null

Response:
└─ HTTP 401 Unauthorized
   null
```

**4. Database Error**
```
Request: Any request while DB is down

Processing:
├─ Spring catches SQLException
├─ Convert to DataAccessException
├─ Log error
└─ Return error response

Response:
└─ HTTP 500 Internal Server Error
   "Database connection failed"
```

**5. Kafka Error (on Signup)**
```
Request: Signup while Kafka is down

Processing:
├─ UserServiceImpl.signUp()
├─ User created and saved ✓
├─ Try to publish to Kafka ✗
├─ Catch: RuntimeException
└─ Throw exception or handle gracefully

Response:
└─ HTTP 500 Internal Server Error
   "Failed to publish email event"
   (User created, but email not sent)
```

---

## Data Transformation Details

### SignUpRequestDto → User Entity

```
SignUpRequestDto (from HTTP body)
│
├─ name: "John Doe"
├─ email: "john@example.com"
└─ password: "SecurePassword123!"
│
                ▼
        Transformation:
        1. Create User object
        2. Set name, email
        3. Encrypt password with BCrypt
│
                ▼
User Entity (JPA Entity)
│
├─ id: (auto-generated) 1
├─ name: "John Doe"
├─ email: "john@example.com"
├─ password: "$2a$10$KIXx...60_char_hash...xyz"
├─ roles: [] (M:M relationship)
├─ created_at: 2026-05-16 10:30:00
├─ updated_at: 2026-05-16 10:30:00
└─ deleted: false
│
                ▼
        Further transformation:
        1. Remove password
        2. Convert to DTO
│
                ▼
UserDto (HTTP response)
│
├─ id: 1
├─ name: "John Doe"
├─ email: "john@example.com"
└─ (password NOT included)
```

### LoginRequestDto → Token Entity

```
LoginRequestDto (from HTTP body)
│
├─ email: "john@example.com"
└─ password: "SecurePassword123!"
│
                ▼
        Processing:
        1. Find User by email
        2. Validate password (BCrypt.matches)
        3. Generate 128-char token
        4. Calculate expiry (NOW + 30 days)
│
                ▼
Token Entity (JPA Entity)
│
├─ id: (auto-generated) 101
├─ value: "aBc123DeF456GhI789JkL012Mn..."
├─ user: User(id=1, name="John Doe", ...)
├─ expiryAt: 2026-06-15 00:00:00
├─ created_at: 2026-05-16 10:30:00
├─ updated_at: 2026-05-16 10:30:00
└─ deleted: false
│
                ▼
        Conversion:
        Extract only tokenValue
│
                ▼
LoginResponseDto (HTTP response)
│
└─ tokenValue: "aBc123DeF456GhI789JkL012Mn..."
```

---

*Last Updated: May 16, 2026*


