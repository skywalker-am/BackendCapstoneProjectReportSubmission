# Database Schema & Relationships

## Complete Database Schema

### Category Table
```sql
CREATE TABLE category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_name (name)
);
```

### Product Table
```sql
CREATE TABLE product (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  price DOUBLE NOT NULL,
  category_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES category(id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  INDEX idx_category (category_id),
  INDEX idx_title (title),
  INDEX idx_price (price)
);
```

## Entity-Relationship Diagram

```
┌─────────────────────────────┐
│       CATEGORY              │
├─────────────────────────────┤
│ PK  id: BIGINT              │
│ --- name: VARCHAR(255)      │
│ --- description: VARCHAR    │
│ --- created_at: DATETIME    │
│ --- updated_at: DATETIME    │
└──────────────┬──────────────┘
               │ 1
               │
               │ (One category has many products)
               │
               │ M
┌──────────────┴───────────────┐
│        PRODUCT               │
├──────────────────────────────┤
│ PK  id: BIGINT               │
│ --- title: VARCHAR(255)      │
│ --- price: DOUBLE            │
│ FK  category_id: BIGINT      │
│ --- created_at: DATETIME     │
│ --- updated_at: DATETIME     │
└──────────────────────────────┘
```

## Cascade Behavior

**INSERT Cascade**: When a product references a category that doesn't exist with `CascadeType.PERSIST`, the category is also inserted.

**DELETE Cascade**: When a category is deleted with `CascadeType.REMOVE`, all products in that category are also deleted.

```java
@ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
private Category category;
```

## Data Access Patterns

### Pattern 1: Find by ID
```
SELECT * FROM product WHERE id = 1

Result: Single product or empty
```

### Pattern 2: Find with Pagination
```
SELECT * FROM product 
LIMIT 10 OFFSET 0 
ORDER BY title ASC, price DESC

Result: Page with 10 products, sorted
```

### Pattern 3: Find by Category ID
```
SELECT * FROM product 
WHERE category_id = 5

Result: List of all products in that category
```

### Pattern 4: Delete by ID
```
DELETE FROM product WHERE id = 10

Result: Product and related records removed
```

## Indexes for Performance

| Table | Index Name | Column(s) | Purpose |
|-------|-----------|-----------|---------|
| category | idx_name | name | Fast name lookups |
| product | idx_category | category_id | Fast filtering by category |
| product | idx_title | title | Fast title searches |
| product | idx_price | price | Fast price range queries |

## Migration Strategy with Flyway

Migrations are located in: `src/main/resources/db/migration/`

Version format: `V{N}__{Description}.sql`

### Example: Initial Schema
```
File: V1__Initial_Schema.sql

Content:
CREATE TABLE category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE product (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  price DOUBLE,
  category_id BIGINT,
  created_at DATETIME,
  updated_at DATETIME,
  FOREIGN KEY (category_id) REFERENCES category(id)
);
```

### Flyway Execution Flow
```
Application starts
    │
    ▼
Flyway checks: migrations applied?
    │
    ├─ First run: NO
    │   ├─ Run V1__Initial_Schema.sql
    │   ├─ Create tables
    │   └─ Mark as completed
    │
    └─ Subsequent runs: YES
        └─ Skip (already applied)
```

## Domain Model Relationships

### BaseModel (Parent)
- All entities inherit from this abstract class
- Provides: id, createdAt, updatedAt fields
- Mapped with `@MappedSuperclass`

### Product Entity
- Extends: BaseModel
- ManyToOne: Category
- Database table: product
- Cascade: PERSIST, REMOVE

### Category Entity
- Extends: BaseModel
- OneToMany: Products (optional, commented out in current code)
- Database table: category

## Query Examples

### 1. Get Single Product
```sql
SELECT p FROM Product p WHERE p.id = :id

Returns: Optional<Product>
```

### 2. Get All Products with Pagination
```sql
SELECT p FROM Product p 
ORDER BY p.title ASC, p.price DESC
LIMIT :pageSize OFFSET :pageNumber

Returns: Page<Product>
```

### 3. Get Products by Category
```sql
SELECT p FROM Product p 
WHERE p.category.id = :categoryId

Returns: List<Product>
```

### 4. Delete Product
```sql
DELETE FROM product WHERE id = :id

Cascade: Related category data handled by FK
```

## Lazy vs Eager Loading

### Current Configuration
```java
@ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
// Default FetchType.EAGER for @ManyToOne
private Category category;
```

### Implications
- When loading a Product, its Category is eagerly loaded
- Prevents lazy loading exceptions
- May cause performance issues with large datasets

### Alternative (Not Used)
```java
@ManyToOne(fetch = FetchType.LAZY)
// Category loaded only when accessed
```

## Database Connection Pool

Default configuration from Spring Boot:

| Setting | Value |
|---------|-------|
| Max Pool Size | 10 |
| Min Idle | 5 |
| Connection Timeout | 30 seconds |
| Idle Timeout | 10 minutes |
| Max Lifetime | 30 minutes |

Configuration file: `application.properties`

## Index Strategy

The schema uses indexes on:
- Primary keys (automatic)
- Foreign keys (category_id) - for JOINs
- Frequently searched columns (title, price)

This improves:
- JOIN performance between product and category
- Search operations
- Filter operations
- Sort operations

## Constraints & Validation

| Field | Constraint | JPA Annotation |
|-------|-----------|-----------------|
| category.name | NOT NULL | @NotNull |
| product.price | (enforced in code) | @NotNull |
| product.title | Nullable | (optional) |
| product.category_id | Foreign Key | @ManyToOne |

## Data Consistency

Transaction management ensures:
1. **ACID Properties**: All transactions follow ACID
2. **Referential Integrity**: FK constraints prevent orphaned records
3. **Cascade Operations**: Related records updated/deleted together

