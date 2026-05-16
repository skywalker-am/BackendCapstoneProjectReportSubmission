# UserServiceFeb25 — API Documentation

> 🔌 Complete API reference with endpoints, request/response formats, and examples.

---

## Table of Contents
1. [API Overview](#api-overview)
2. [Base Information](#base-information)
3. [Endpoints](#endpoints)
   - [1. Signup Endpoint](#1-signup-endpoint)
   - [2. Login Endpoint](#2-login-endpoint)
   - [3. Token Validation Endpoint](#3-token-validation-endpoint)
   - [4. Logout Endpoint](#4-logout-endpoint)
4. [Error Responses](#error-responses)
5. [cURL Command Examples](#curl-command-examples)
6. [Testing with Postman](#testing-with-postman)

---

## API Overview

### Service Description
UserServiceFeb25 provides REST API endpoints for user authentication, authorization, and session management.

### Key Features
- User signup with email
- User login with email and password
- Token-based authentication
- Token validation
- User logout with token invalidation
- Role-based user management

---

## Base Information

### Base URL
```
http://localhost:8080
```

### API Prefix
```
/users
```

### Port
```
8080 (default Spring Boot port)
```

### Supported Methods
- POST - Create/Update resources
- GET - Retrieve resources

### Content-Type
```
application/json
```

### Response Codes
- `200 OK` - Request successful
- `401 Unauthorized` - Invalid credentials or token
- `400 Bad Request` - Invalid input
- `500 Internal Server Error` - Server-side error

---

## Endpoints

### 1. Signup Endpoint

#### Create a New User Account

**Endpoint**: `POST /users/signup`

**Description**: Register a new user account with name, email, and password

**Request Headers**:
```
Content-Type: application/json
```

**Request Body**:
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

**Request Body Schema**:
```
{
  "name": {
    "type": "string",
    "required": true,
    "description": "User's full name",
    "minLength": 1,
    "maxLength": 255,
    "example": "John Doe"
  },
  "email": {
    "type": "string",
    "required": true,
    "format": "email",
    "description": "User's email address (must be unique)",
    "maxLength": 255,
    "example": "john@example.com"
  },
  "password": {
    "type": "string",
    "required": true,
    "description": "User's password (will be encrypted with BCrypt)",
    "minLength": 6,
    "maxLength": 255,
    "example": "SecurePassword123!"
  }
}
```

**Response (200 OK)**:
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**Response Schema**:
```
{
  "id": {
    "type": "long",
    "description": "Unique user identifier",
    "example": 1
  },
  "name": {
    "type": "string",
    "description": "User's full name",
    "example": "John Doe"
  },
  "email": {
    "type": "string",
    "description": "User's email address",
    "example": "john@example.com"
  }
}
```

**Note**: Password is **NOT** included in response for security

**Side Effects**:
- User record created in database
- BCrypt password encryption applied
- Welcome email event published to Kafka

**Example cURL**:
```bash
curl -X POST http://localhost:8080/users/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "SecurePassword123!"
  }'
```

---

### 2. Login Endpoint

#### Authenticate User and Get Token

**Endpoint**: `POST /users/login`

**Description**: Authenticate user with email and password, return authentication token

**Request Headers**:
```
Content-Type: application/json
```

**Request Body**:
```json
{
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

**Request Body Schema**:
```
{
  "email": {
    "type": "string",
    "required": true,
    "format": "email",
    "description": "User's registered email",
    "example": "john@example.com"
  },
  "password": {
    "type": "string",
    "required": true,
    "description": "User's password",
    "example": "SecurePassword123!"
  }
}
```

**Response (200 OK - Success)**:
```json
{
  "tokenValue": "abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567890abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMN"
}
```

**Response (200 OK - Failure - User not found or invalid password)**:
```json
null
```

**Response Schema**:
```
{
  "tokenValue": {
    "type": "string",
    "description": "128-character authentication token",
    "length": 128,
    "format": "alphanumeric",
    "example": "abc123def456..."
  }
}
```

**Token Details**:
- **Length**: 128 characters
- **Format**: Alphanumeric (a-z, A-Z, 0-9)
- **Expiry**: 30 days from generation
- **Usage**: Include in subsequent API calls for authentication

**Example cURL**:
```bash
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "SecurePassword123!"
  }'
```

**Response** (if successful):
```bash
# Token returned
{
  "tokenValue": "abc123def456..."
}

# Store token for future requests
TOKEN="abc123def456..."
```

---

### 3. Token Validation Endpoint

#### Validate Authentication Token

**Endpoint**: `GET /users/validate/{token}`

**Description**: Validate token and return associated user information

**Path Parameters**:
```
{
  "token": {
    "type": "string",
    "required": true,
    "description": "Authentication token to validate",
    "length": 128,
    "example": "abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567890abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMN"
  }
}
```

**Request Headers**:
```
(No special headers required)
```

**No Request Body**

**Response (200 OK - Token Valid)**:
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**Response (401 Unauthorized - Token Invalid)**:
```json
null
```

**Response Schema**:
```
{
  "id": {
    "type": "long",
    "description": "User ID",
    "example": 1
  },
  "name": {
    "type": "string",
    "description": "User's full name",
    "example": "John Doe"
  },
  "email": {
    "type": "string",
    "description": "User's email",
    "example": "john@example.com"
  }
}
```

**Validation Criteria**:
1. Token exists in database
2. Token is NOT marked as deleted
3. Token has NOT expired (expiry_at > current_time)

**Example cURL**:
```bash
# Store token from login
TOKEN="abc123def456..."

# Validate token
curl -X GET "http://localhost:8080/users/validate/$TOKEN"

# Response: User info if valid, null if invalid
```

---

### 4. Logout Endpoint

#### Invalidate Authentication Token

**Endpoint**: `GET /users/logout`

**Description**: Mark user token as deleted (logout/invalidate)

**Request Headers**:
```
Content-Type: application/json
```

**Request Body**:
```json
{
  "tokenValue": "abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567890abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMN"
}
```

**Request Body Schema**:
```
{
  "tokenValue": {
    "type": "string",
    "required": true,
    "description": "Token to invalidate",
    "length": 128,
    "example": "abc123def456..."
  }
}
```

**Response (200 OK - Success)**:
```json
true
```

**Response (401 Unauthorized - Token Invalid)**:
```json
false
```

**Response Schema**:
```
{
  "type": "boolean",
  "description": "true if token was successfully invalidated, false if token not found or invalid",
  "example": true
}
```

**Side Effects**:
- Token marked as deleted in database
- Token can no longer be used for authentication
- Future validation attempts will fail

**Example cURL**:
```bash
# Store token from login
TOKEN="abc123def456..."

# Logout - invalidate token
curl -X GET "http://localhost:8080/users/logout" \
  -H "Content-Type: application/json" \
  -d "{\"tokenValue\": \"$TOKEN\"}"

# Response: true (success) or false (failure)
```

---

## Error Responses

### Error Response Format

```json
{
  "error": "Error message describing what went wrong",
  "status": 400,
  "timestamp": "2026-05-16T10:30:00Z"
}
```

### Common Error Scenarios

**1. Email Already Registered**
- **Status**: 400 Bad Request
- **Message**: "Email already registered"
- **Cause**: Duplicate email in signup

**2. Invalid Email Format**
- **Status**: 400 Bad Request
- **Message**: "Invalid email format"
- **Cause**: Email doesn't match email regex

**3. Password Too Short**
- **Status**: 400 Bad Request
- **Message**: "Password must be at least 6 characters"
- **Cause**: Password length < 6

**4. User Not Found**
- **Status**: 200 OK (with null response)
- **Message**: (No error message, returns null)
- **Cause**: Email doesn't exist in login

**5. Invalid Password**
- **Status**: 200 OK (with null response)
- **Message**: (No error message, returns null)
- **Cause**: Password doesn't match

**6. Invalid Token**
- **Status**: 401 Unauthorized
- **Message**: (Returns null)
- **Cause**: Token not found, deleted, or expired

**7. Database Error**
- **Status**: 500 Internal Server Error
- **Message**: "Database connection failed"
- **Cause**: MySQL connection issue

**8. Kafka Error**
- **Status**: 500 Internal Server Error (on signup)
- **Message**: "Failed to publish email event"
- **Cause**: Kafka broker not available

---

## cURL Command Examples

### Complete Workflow Example

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

# Step 1: Signup
echo "1. Signing up new user..."
SIGNUP_RESPONSE=$(curl -s -X POST "$BASE_URL/users/signup" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "email": "jane@example.com",
    "password": "MySecurePassword123!"
  }')

echo "Signup Response: $SIGNUP_RESPONSE"

# Step 2: Login
echo -e "\n2. Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/users/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jane@example.com",
    "password": "MySecurePassword123!"
  }')

echo "Login Response: $LOGIN_RESPONSE"

# Extract token (using jq for JSON parsing)
TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.tokenValue')
echo "Token obtained: $TOKEN"

# Step 3: Validate token
echo -e "\n3. Validating token..."
VALIDATE_RESPONSE=$(curl -s -X GET "$BASE_URL/users/validate/$TOKEN")

echo "Validate Response: $VALIDATE_RESPONSE"

# Step 4: Logout
echo -e "\n4. Logging out..."
LOGOUT_RESPONSE=$(curl -s -X GET "$BASE_URL/users/logout" \
  -H "Content-Type: application/json" \
  -d "{\"tokenValue\": \"$TOKEN\"}")

echo "Logout Response: $LOGOUT_RESPONSE"

# Step 5: Try to validate after logout (should fail)
echo -e "\n5. Validating token after logout (should fail)..."
VALIDATE_AFTER_LOGOUT=$(curl -s -X GET "$BASE_URL/users/validate/$TOKEN")

echo "Validate After Logout Response: $VALIDATE_AFTER_LOGOUT"
```

### Individual Endpoint Tests

**Test Signup**:
```bash
curl -X POST http://localhost:8080/users/signup \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@example.com","password":"Test123!"}'
```

**Test Login**:
```bash
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Test123!"}'
```

**Test Token Validation**:
```bash
TOKEN="abc123..."
curl -X GET "http://localhost:8080/users/validate/$TOKEN"
```

**Test Logout**:
```bash
TOKEN="abc123..."
curl -X GET http://localhost:8080/users/logout \
  -H "Content-Type: application/json" \
  -d "{\"tokenValue\":\"$TOKEN\"}"
```

---

## Testing with Postman

### Setup Postman

1. **Create New Collection**: "UserService"
2. **Create Request**: POST /users/signup
3. **Set URL**: `http://localhost:8080/users/signup`
4. **Set Headers**: `Content-Type: application/json`
5. **Set Body**:
   ```json
   {
     "name": "Postman Test",
     "email": "postman@example.com",
     "password": "PostmanTest123!"
   }
   ```
6. **Send Request**

### Postman Environment Variables

Create environment in Postman:

```json
{
  "base_url": "http://localhost:8080",
  "token": "",
  "email": "postman@example.com",
  "password": "PostmanTest123!"
}
```

### Postman Collection

**Request 1: Signup**
```
POST {{base_url}}/users/signup
Body: {
  "name": "Postman User",
  "email": "{{email}}",
  "password": "{{password}}"
}
```

**Request 2: Login**
```
POST {{base_url}}/users/login
Body: {
  "email": "{{email}}",
  "password": "{{password}}"
}
Tests tab:
var jsonData = pm.response.json();
pm.environment.set("token", jsonData.tokenValue);
```

**Request 3: Validate Token**
```
GET {{base_url}}/users/validate/{{token}}
(No body)
```

**Request 4: Logout**
```
GET {{base_url}}/users/logout
Body: {
  "tokenValue": "{{token}}"
}
```

---

*Last Updated: May 16, 2026*


