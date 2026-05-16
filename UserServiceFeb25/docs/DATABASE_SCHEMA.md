# UserServiceFeb25 — Database Schema

> 🗄️ Complete database schema documentation for UserServiceFeb25.

---

## Table of Contents
1. [Database Overview](#database-overview)
2. [Table Definitions](#table-definitions)
3. [Entity Relationships & ERD](#entity-relationships--erd)
4. [Indexing Strategy](#indexing-strategy)
5. [Data Types & Constraints](#data-types--constraints)
6. [Database Setup Instructions](#database-setup-instructions)
7. [Query Patterns](#query-patterns)
8. [Performance Optimization](#performance-optimization)

---

## Database Overview

### Database Name
```
userservicefeb25
```

### RDBMS
```
MySQL 8.0+
```

### Connection String
```
jdbc:mysql://localhost:3306/userservicefeb25
```

### Tables
- `users` - User account information
- `tokens` - Authentication tokens
- `roles` - Role definitions
- `users_roles` - M:M mapping between users and roles

---

## Table Definitions

### 1. users Table

```sql
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique user identifier',
  name VARCHAR(255) NOT NULL COMMENT 'User full name',
  email VARCHAR(255) UNIQUE NOT NULL COMMENT 'User email (unique)',
  password VARCHAR(255) NOT NULL COMMENT 'Encrypted password (BCrypt)',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Account creation time',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update time',
  deleted BOOLEAN DEFAULT FALSE COMMENT 'Soft delete flag',
  INDEX idx_email (email),
  INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Stores user account information';
```

**Sample Data**:
```sql
INSERT INTO users (name, email, password) VALUES
('John Doe', 'john@example.com', '$2a$10$encrypted_password_here'),
('Jane Smith', 'jane@example.com', '$2a$10$another_encrypted_password');
```

**Columns**:
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | AUTO_INCREMENT, PRIMARY KEY | Unique identifier |
| name | VARCHAR(255) | NOT NULL | User's full name |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Email address (unique) |
| password | VARCHAR(255) | NOT NULL | BCrypt encrypted password |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | Account creation timestamp |
| updated_at | DATETIME | DEFAULT on UPDATE | Last modification timestamp |
| deleted | BOOLEAN | DEFAULT FALSE | Soft delete flag |

---

### 2. tokens Table

```sql
CREATE TABLE tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Token identifier',
  value VARCHAR(255) UNIQUE NOT NULL COMMENT 'Token value (128-char random)',
  user_id BIGINT NOT NULL COMMENT 'Reference to users table',
  expiry_at DATETIME NOT NULL COMMENT 'Token expiration date/time',
  deleted BOOLEAN DEFAULT FALSE COMMENT 'Soft delete / logout flag',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Token creation time',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update time',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_value (value),
  INDEX idx_user_id (user_id),
  INDEX idx_deleted_expiry (deleted, expiry_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Stores authentication tokens with expiration';
```

**Sample Data**:
```sql
INSERT INTO tokens (value, user_id, expiry_at) VALUES
('abc123def456ghi789jkl012mno345pqr678stu901vwx234yz567890abcdef', 1, '2026-06-15 10:30:00'),
('xyz987utsr654qpo321nml098kji765hgf432edcba109zyxwvutsrqponmlkji', 2, '2026-06-20 14:45:00');
```

**Columns**:
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | AUTO_INCREMENT, PRIMARY KEY | Unique identifier |
| value | VARCHAR(255) | UNIQUE, NOT NULL | 128-char alphanumeric token |
| user_id | BIGINT | NOT NULL, FK | Reference to users table |
| expiry_at | DATETIME | NOT NULL | Token expiration time |
| deleted | BOOLEAN | DEFAULT FALSE | Soft delete (logout) flag |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | Token creation timestamp |
| updated_at | DATETIME | DEFAULT on UPDATE | Last modification timestamp |

---

### 3. roles Table

```sql
CREATE TABLE roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Role identifier',
  role_name VARCHAR(100) UNIQUE NOT NULL COMMENT 'Role name (e.g., ADMIN, USER)',
  description VARCHAR(255) COMMENT 'Role description',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Role creation time',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update time',
  INDEX idx_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Stores role definitions for RBAC';
```

**Sample Data**:
```sql
INSERT INTO roles (role_name, description) VALUES
('ADMIN', 'Administrator with full access'),
('USER', 'Regular user with standard access'),
('MODERATOR', 'Moderator with content management access');
```

**Columns**:
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | AUTO_INCREMENT, PRIMARY KEY | Unique identifier |
| role_name | VARCHAR(100) | UNIQUE, NOT NULL | Role name (e.g., ADMIN) |
| description | VARCHAR(255) | | Role description |
| created_at | DATETIME | DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | DATETIME | DEFAULT on UPDATE | Last modification timestamp |

---

### 4. users_roles Table (Junction Table)

```sql
CREATE TABLE users_roles (
  user_id BIGINT NOT NULL COMMENT 'Reference to users',
  roles_id BIGINT NOT NULL COMMENT 'Reference to roles',
  PRIMARY KEY (user_id, roles_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (roles_id) REFERENCES roles(id) ON DELETE CASCADE,
  INDEX idx_roles_id (roles_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Many-to-Many relationship between users and roles';
```

**Sample Data**:
```sql
INSERT INTO users_roles (user_id, roles_id) VALUES
(1, 1),  -- John Doe is ADMIN
(2, 2),  -- Jane Smith is USER
(1, 2);  -- John Doe is also USER
```

**Columns**:
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| user_id | BIGINT | NOT NULL, FK, PK | Reference to users.id |
| roles_id | BIGINT | NOT NULL, FK, PK | Reference to roles.id |

---

## Entity Relationships & ERD

### Relationship Overview

```
┌────────────────────────┐
│   users (1)            │
│  Self-contained        │
│  Table storing user    │
│  account data          │
└──────────┬─────────────┘
           │ 1:N
           │ (One user can have
           │  multiple tokens)
           ▼
┌────────────────────────┐
│  tokens (N)            │
│  Token records for     │
│  user authentication   │
└────────────────────────┘

┌────────────────────────┐
│   users (M)            │
│                        │
└──────────┬─────────────┘
           │ M:M
           │ (Many users can
           │  have many roles)
           │
   ┌───────▼────────────┐
   │ users_roles        │
   │ (Join Table)       │
   └───────┬────────────┘
           │ M:N
           │
┌──────────▼─────────────┐
│   roles (N)            │
│  Role definitions      │
│  (ADMIN, USER, etc)    │
└────────────────────────┘
```

### Relationship Cardinality

**1. User to Token (1:N)**
- One user can have **multiple** tokens (multiple login sessions)
- Each token belongs to **one** user
- When user is deleted: tokens cascade deleted

```sql
-- Find all tokens for a user
SELECT * FROM tokens WHERE user_id = 1 AND deleted = FALSE;
```

**2. User to Role (M:M)**
- One user can have **multiple** roles
- One role can be assigned to **multiple** users
- Join table `users_roles` maintains the relationship

```sql
-- Find all roles for a user
SELECT r.* FROM roles r
JOIN users_roles ur ON r.id = ur.roles_id
WHERE ur.user_id = 1;
```

---

## Indexing Strategy

### Indexes created for Performance

**1. Primary Indexes (Auto-created)**
```sql
-- users table
CREATE UNIQUE INDEX PRIMARY ON users(id);

-- tokens table
CREATE UNIQUE INDEX PRIMARY ON tokens(id);

-- roles table
CREATE UNIQUE INDEX PRIMARY ON roles(id);

-- users_roles table
CREATE UNIQUE INDEX PRIMARY ON users_roles(user_id, roles_id);
```

**2. Foreign Key Indexes**
```sql
-- tokens table FK
CREATE INDEX idx_user_id ON tokens(user_id);

-- users_roles table FK
CREATE INDEX idx_roles_id ON users_roles(roles_id);
```

**3. Business Query Indexes**
```sql
-- Login query optimization
CREATE UNIQUE INDEX idx_email ON users(email);

-- Token validation optimization
CREATE UNIQUE INDEX idx_value ON tokens(value);

-- Logout & expiry check optimization
CREATE INDEX idx_deleted_expiry ON tokens(deleted, expiry_at);

-- Soft delete optimization
CREATE INDEX idx_deleted ON users(deleted);
```

### Index Usage Queries

**Query 1: Find user by email (Login)**
```sql
-- Query: findByEmail(String email)
SELECT * FROM users WHERE email = 'john@example.com';
-- Uses: idx_email (UNIQUE INDEX)
-- Performance: O(log n)
```

**Query 2: Find valid token (Token Validation)**
```sql
-- Query: findByValueAndDeletedAndExpiryAtGreaterThan()
SELECT * FROM tokens 
WHERE value = 'abc123...' 
  AND deleted = FALSE 
  AND expiry_at > NOW();
-- Uses: idx_value + idx_deleted_expiry (COMPOSITE INDEX)
-- Performance: O(log n)
```

**Query 3: Logout (Mark token deleted)**
```sql
-- Query: logout(String tokenValue)
UPDATE tokens SET deleted = TRUE 
WHERE value = 'abc123...' AND deleted = FALSE;
-- Uses: idx_value + idx_deleted
-- Performance: O(log n)
```

---

## Data Types & Constraints

### Data Type Choices

**VARCHAR vs TEXT**
- `email`: VARCHAR(255) - Fixed length, indexed, faster
- `password`: VARCHAR(255) - BCrypt output is max ~60 chars, using 255 for safety
- `token value`: VARCHAR(255) - 128-char unique token, indexed

**BIGINT for IDs**
- Supports up to 2^63-1 = 9.2 quintillion records
- Sufficient for any production system

**DATETIME for Timestamps**
- `created_at` - Set at insertion (DEFAULT CURRENT_TIMESTAMP)
- `updated_at` - Set at insertion and on every update
- `expiry_at` - Set programmatically

**BOOLEAN for Flags**
- `deleted` - Soft delete flag (0 = active, 1 = deleted)
- MySQL stores as TINYINT(1)

### Constraints

**Primary Keys**
- Every table has a unique identifier (id)
- Ensures each record is uniquely identifiable

**Foreign Keys**
- `tokens.user_id` → `users.id`
- `users_roles.user_id` → `users.id`
- `users_roles.roles_id` → `roles.id`
- CASCADE DELETE ensures referential integrity

**Unique Constraints**
- `users.email` - Can't have duplicate emails
- `tokens.value` - Each token is unique
- `roles.role_name` - Unique role names

**NOT NULL Constraints**
- `users.name`, `users.email`, `users.password` - Required
- `tokens.value`, `tokens.user_id`, `tokens.expiry_at` - Required
- `roles.role_name` - Required

---

## Database Setup Instructions

### Step 1: Create Database

```sql
CREATE DATABASE userservicefeb25
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Step 2: Create User Account

```sql
CREATE USER 'userservicefeb25user'@'localhost' IDENTIFIED BY 'secure_password_here';
GRANT ALL PRIVILEGES ON userservicefeb25.* TO 'userservicefeb25user'@'localhost';
FLUSH PRIVILEGES;
```

### Step 3: Create Tables

Use the SQL syntax provided in [Table Definitions](#table-definitions) above, or let Hibernate auto-create with:

```properties
spring.jpa.hibernate.ddl-auto=update
```

### Step 4: Insert Initial Data (Optional)

```sql
USE userservicefeb25;

-- Insert roles
INSERT INTO roles (role_name, description) VALUES
('ADMIN', 'Administrator with full access'),
('USER', 'Regular user with standard access');

-- Insert sample user (if needed for testing)
INSERT INTO users (name, email, password) VALUES
('Test User', 'test@example.com', '$2a$10$encrypted_password_hash');
```

### Step 5: Configure application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/userservicefeb25
spring.datasource.username=userservicefeb25user
spring.datasource.password=secure_password_here
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

---

## Query Patterns

### Common Query Patterns

**1. User Authentication**
```sql
-- Find user by email (for login)
SELECT id, name, email, password FROM users 
WHERE email = ? AND deleted = FALSE;
```

**2. Token Management**
```sql
-- Find valid token (for validation)
SELECT * FROM tokens 
WHERE value = ? 
  AND deleted = FALSE 
  AND expiry_at > NOW();

-- Mark token as deleted (for logout)
UPDATE tokens SET deleted = TRUE 
WHERE value = ? AND deleted = FALSE;

-- Get all active tokens for a user
SELECT * FROM tokens 
WHERE user_id = ? 
  AND deleted = FALSE 
  AND expiry_at > NOW()
ORDER BY created_at DESC;
```

**3. Role Management**
```sql
-- Get all roles for a user
SELECT r.* FROM roles r
JOIN users_roles ur ON r.id = ur.roles_id
WHERE ur.user_id = ?;

-- Assign role to user
INSERT INTO users_roles (user_id, roles_id) 
VALUES (?, ?);

-- Remove role from user
DELETE FROM users_roles 
WHERE user_id = ? AND roles_id = ?;
```

**4. Maintenance Queries**
```sql
-- Find expired tokens (for cleanup)
SELECT * FROM tokens 
WHERE expiry_at < NOW() AND deleted = FALSE;

-- Find inactive users (no login)
SELECT * FROM users 
WHERE created_at < DATE_SUB(NOW(), INTERVAL 90 DAY)
AND id NOT IN (SELECT DISTINCT user_id FROM tokens WHERE deleted = FALSE);

-- Count active sessions
SELECT COUNT(*) FROM tokens 
WHERE deleted = FALSE AND expiry_at > NOW();
```

---

## Performance Optimization

### Query Optimization

**Index Coverage**
- `findByEmail` uses `idx_email` (1 index page access)
- `findByValueAndDeletedAndExpiryAt` uses `idx_value` + composite (2-3 index accesses)

**Column Selection**
- Avoid SELECT * - specify needed columns
- Reduces network transfer

**Pagination**
- Use LIMIT for large result sets
- Reduces memory usage

### Caching Strategy (Future)

**L1 Cache (Hibernate)**
- Default: Session-level cache
- Automatically available

**L2 Cache (Redis - Optional)**
```
- Cache: User objects by email
- TTL: 1 hour
- Invalidate: On user update
```

**Query Result Cache (Optional)**
```
- Cache: Token validation results
- TTL: 5 minutes
- Invalidate: On logout
```

### Connection Pooling

**HikariCP Configuration** (Default in Spring Boot)
```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.connection-timeout=20000
```

### Batch Operations

**Batch Insert (for bulk user import)**
```sql
INSERT INTO users (name, email, password) VALUES
(?, ?, ?),
(?, ?, ?),
(?, ?, ?);
```

**Batch Update (mark multiple tokens as deleted)**
```sql
UPDATE tokens SET deleted = TRUE 
WHERE user_id IN (?, ?, ?)
AND deleted = FALSE;
```

---

*Last Updated: May 16, 2026*


