# PaymentService — Database Schema Documentation

> 📊 Database design, schema, and optional enhancement guidance.

---

## Table of Contents

1. [Current Architecture](#current-architecture)
2. [Optional Database Schema](#optional-database-schema)
3. [Table Definitions](#table-definitions)
4. [Relationships](#relationships)
5. [Migration Strategy](#migration-strategy)
6. [Indexing Strategy](#indexing-strategy)
7. [Query Optimization](#query-optimization)

---

## Current Architecture

### Stateless Design

PaymentService is **currently stateless** and does not require a persistent database:

```
PaymentService (Stateless)
    │
    ├─ Receives request with orderId
    ├─ Calls external payment gateway API
    ├─ Returns payment link URL
    └─ No local data storage
```

### Why Stateless?

1. ✅ **Simplicity** - No database management required
2. ✅ **Scalability** - Horizontal scaling without shared state
3. ✅ **Performance** - No database I/O latency
4. ✅ **Maintainability** - Fewer dependencies
5. ✅ **Cost Efficiency** - No database infrastructure needed

### Current Data Flow

```
Request → Controller → Service → External API → Response
                                     ↓
                              (No storage)
```

---

## Optional Database Schema

For future enhancements to track payment histories locally, consider implementing the following schema:

### Use Cases for Database Addition

1. **Payment History** - Audit trail of all payment attempts
2. **Analytics** - Payment metrics and trends
3. **Troubleshooting** - Debug failed transactions
4. **Reporting** - Generate payment reports
5. **Multi-tenant** - If supporting multiple merchants

---

## Table Definitions

### Table 1: payment_transaction

**Purpose:** Store all payment transaction records

```sql
CREATE TABLE payment_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique transaction ID',
    
    -- Order Information
    order_id BIGINT NOT NULL COMMENT 'Order from OrderService',
    
    -- Project/Tenant (for multi-tenant support)
    merchant_id BIGINT COMMENT 'Merchant/Project ID',
    
    -- Payment Gateway Information
    payment_gateway VARCHAR(50) NOT NULL COMMENT 'razorpay or stripe',
    payment_gateway_transaction_id VARCHAR(255) UNIQUE COMMENT 'Transaction ID from gateway',
    payment_link_id VARCHAR(255) COMMENT 'Payment link ID from gateway',
    payment_link_url TEXT COMMENT 'Payment link URL',
    
    -- Amount Information
    amount DECIMAL(12, 2) NOT NULL COMMENT 'Amount in gateway currency',
    currency VARCHAR(10) DEFAULT 'INR' COMMENT 'ISO 4217 currency code',
    amount_paid DECIMAL(12, 2) COMMENT 'Amount actually paid',
    
    -- Status Information
    status VARCHAR(50) NOT NULL COMMENT 'created, pending, authorized, captured, failed, refunded',
    failure_reason VARCHAR(255) COMMENT 'Reason if payment failed',
    error_code VARCHAR(100) COMMENT 'Gateway error code',
    
    -- User Information
    user_id BIGINT COMMENT 'User who initiated payment',
    user_email VARCHAR(255) COMMENT 'User email at time of payment',
    user_phone VARCHAR(20) COMMENT 'User phone at time of payment',
    
    -- Payment Method Information
    payment_method VARCHAR(50) COMMENT 'card, wallet, upi, netbanking, etc.',
    card_last4 VARCHAR(4) COMMENT 'Last 4 digits of card',
    card_brand VARCHAR(50) COMMENT 'Visa, Mastercard, etc.',
    
    -- Timestamps
    link_created_at DATETIME COMMENT 'When payment link was created',
    payment_attempted_at DATETIME COMMENT 'When user attempted payment',
    payment_completed_at DATETIME COMMENT 'When payment succeeded/failed',
    
    -- Metadata
    metadata JSON COMMENT 'Additional gateway-specific data',
    notes TEXT COMMENT 'Internal notes',
    
    -- Audit Fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes
    KEY idx_order_id (order_id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_payment_gateway (payment_gateway),
    KEY idx_created_at (created_at),
    UNIQUE KEY uk_gateway_transaction (payment_gateway, payment_gateway_transaction_id)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci
COMMENT='Stores all payment transactions';
```

### Table 2: payment_webhook_log

**Purpose:** Audit log of webhook events received

```sql
CREATE TABLE payment_webhook_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Webhook Information
    payment_gateway VARCHAR(50) NOT NULL,
    webhook_event VARCHAR(100) COMMENT 'payment.authorized, payment.captured, etc.',
    webhook_id VARCHAR(255) UNIQUE COMMENT 'Webhook ID from gateway',
    
    -- Transaction Reference
    transaction_id BIGINT COMMENT 'FK to payment_transaction',
    payment_gateway_transaction_id VARCHAR(255),
    
    -- Webhook Payload
    raw_payload LONGTEXT COMMENT 'Raw webhook payload JSON',
    payload_hash VARCHAR(64) COMMENT 'SHA256 hash of payload for deduplication',
    
    -- Verification
    signature_received VARCHAR(255) COMMENT 'X-Razorpay-Signature header value',
    signature_verified BOOLEAN DEFAULT FALSE,
    signature_error VARCHAR(255),
    
    -- Processing
    processing_status VARCHAR(50) COMMENT 'received, processing, processed, failed',
    processing_result TEXT,
    processing_error TEXT,
    attempts INT DEFAULT 1 COMMENT 'Number of processing attempts',
    
    -- Timestamps
    received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at DATETIME,
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes
    KEY idx_payment_gateway (payment_gateway),
    KEY idx_webhook_event (webhook_event),
    KEY idx_transaction_id (transaction_id),
    KEY idx_received_at (received_at),
    KEY idx_processing_status (processing_status)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4;
```

### Table 3: payment_refund

**Purpose:** Track refund transactions

```sql
CREATE TABLE payment_refund (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Original Payment Reference
    payment_transaction_id BIGINT NOT NULL,
    original_transaction_id VARCHAR(255),
    
    -- Refund Information
    refund_gateway_id VARCHAR(255) UNIQUE,
    refund_amount DECIMAL(12, 2) NOT NULL,
    refund_currency VARCHAR(10),
    refund_status VARCHAR(50) COMMENT 'initiated, processed, failed',
    
    -- Refund Reason
    refund_reason VARCHAR(255),
    refund_initiated_by VARCHAR(255) COMMENT 'admin, system, customer',
    
    -- Timestamps
    refund_initiated_at DATETIME,
    refund_processed_at DATETIME,
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes
    KEY idx_payment_transaction_id (payment_transaction_id),
    KEY idx_refund_status (refund_status)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4;
```

---

## Relationships

### Entity Relationship Diagram (ERD)

```
┌──────────────────────────┐
│    order_service.order   │
│     (External Service)   │
├──────────────────────────┤
│ id (PK)                  │
│ user_id (FK)             │
│ total_amount             │
└────────┬─────────────────┘
         │1
         │
         │* (1:M)
         │
         ▼
┌──────────────────────────────────┐
│   payment_transaction            │
├──────────────────────────────────┤
│ id (PK)                          │
│ order_id (FK) ◄─────────────────┐│
│ payment_gateway                  ││
│ payment_gateway_transaction_id   ││
│ status                           ││
│ amount                           ││
│ created_at                       ││
└──────┬───────────────────────────┘│
       │1                           │
       │                            │
       │* (1:M)                     │
       │                            └─ References order_id
       │
       ▼
┌──────────────────────────┐
│   payment_refund         │
├──────────────────────────┤
│ id (PK)                  │
│ payment_transaction_id (FK)
│ refund_amount            │
│ refund_status            │
└──────────────────────────┘

┌──────────────────────────┐
│   payment_webhook_log    │
├──────────────────────────┤
│ id (PK)                  │
│ transaction_id (FK)      │
│ webhook_event            │
│ payload_hash             │
└──────────────────────────┘
```

### Relationships Summary

| From | To | Type | Cardinality |
|------|-----|------|-------------|
| order (external) | payment_transaction | Foreign Key | 1:M |
| payment_transaction | payment_refund | Foreign Key | 1:M |
| payment_transaction | payment_webhook_log | Foreign Key | 1:M |

---

## Migration Strategy

### Using Flyway for Database Migrations

**Create file:** `src/main/resources/db/migration/V1__create_payment_tables.sql`

```sql
-- Create payment_transaction table
CREATE TABLE IF NOT EXISTS payment_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    merchant_id BIGINT,
    payment_gateway VARCHAR(50) NOT NULL,
    payment_gateway_transaction_id VARCHAR(255) UNIQUE,
    ...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create payment_webhook_log table
CREATE TABLE IF NOT EXISTS payment_webhook_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create payment_refund table
CREATE TABLE IF NOT EXISTS payment_refund (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### Enable Flyway in pom.xml

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

### Application Properties

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/paymentservice}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

---

## Indexing Strategy

### Index Recommendations

#### Performance Critical Queries

1. **Find transaction by order_id**
```sql
CREATE INDEX idx_order_id ON payment_transaction(order_id);
```

2. **Find transactions by status**
```sql
CREATE INDEX idx_status ON payment_transaction(status);
```

3. **Find transactions by created_at (for reports)**
```sql
CREATE INDEX idx_created_at ON payment_transaction(created_at);
```

4. **Find transactions by user_id**
```sql
CREATE INDEX idx_user_id ON payment_transaction(user_id);
```

5. **Composite index for date range + status**
```sql
CREATE INDEX idx_created_status ON payment_transaction(created_at, status);
```

### Full-Text Indexes (Optional)

```sql
-- For searching by email or notes
CREATE FULLTEXT INDEX ft_user_email ON payment_transaction(user_email);
CREATE FULLTEXT INDEX ft_notes ON payment_transaction(notes);
```

---

## Query Optimization

### Common Query Patterns

#### Query 1: Get transaction by order_id
```sql
SELECT * FROM payment_transaction 
WHERE order_id = 12345
LIMIT 1;
```
**Performance:** ✅ Fast (indexed by order_id)

#### Query 2: Get completed transactions for a day
```sql
SELECT * FROM payment_transaction 
WHERE status = 'captured' 
AND created_at >= DATE_SUB(NOW(), INTERVAL 1 DAY)
ORDER BY created_at DESC;
```
**Performance:** ✅ Fast (composite index: created_at, status)

#### Query 3: Get webhook logs for a transaction
```sql
SELECT * FROM payment_webhook_log 
WHERE transaction_id = 123
ORDER BY received_at DESC;
```
**Performance:** ✅ Fast (indexed by transaction_id)

#### Query 4: Find failed transactions with 0 retry count
```sql
SELECT pt.*, pwl.raw_payload 
FROM payment_transaction pt
LEFT JOIN payment_webhook_log pwl ON pwl.transaction_id = pt.id
WHERE pt.status = 'failed'
AND pwl.attempts = 0
AND pt.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY);
```
**Performance:** ✅ Optimize with (status, created_at) index

### Batch Processing

```sql
-- Archive old completed transactions (older than 1 year)
DELETE FROM payment_transaction 
WHERE status = 'captured' 
AND created_at < DATE_SUB(NOW(), INTERVAL 1 YEAR)
LIMIT 10000;
```

---

## Summary

| Aspect | Recommendation |
|--------|-----------------|
| **Current Stage** | Stateless (No DB required) |
| **Future Enhancement** | Add payment_transaction table |
| **Migration Tool** | Use Flyway |
| **Primary Key** | BIGINT AUTO_INCREMENT |
| **Character Set** | utf8mb4 (supports emoji) |
| **Engine** | InnoDB (transactions, foreign keys) |
| **Indexing** | Index on order_id, status, created_at |
| **Archival** | Move old data to archive table after 1-2 years |

---

*Last Updated: May 16, 2026*

