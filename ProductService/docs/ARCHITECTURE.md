# Architecture Documentation

## 1. System Architecture Overview

```
┌────────────────────────────────────────────────────────────────────┐
│                        CLIENT LAYER                                │
│  (Web Browser, Mobile App, REST Client, Postman, cURL)            │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                              │
│                    (Spring Dispatcher Servlet)                      │
│  - HTTP Request/Response Handling                                  │
│  - URL Routing & Mapping                                           │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────────────────┐
│                    CONTROLLER LAYER                                │
│  (@RestController, @RequestMapping)                               │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ ProductController                                            │ │
│  │ - GET    /products/{id}      → getProductById()            │ │
│  │ - GET    /products           → getAllProducts()            │ │
│  │ - POST   /products           → addNewProduct()             │ │
│  │ - PATCH  /products/{id}      → updateProduct()             │ │
│  │ - PUT    /products/{id}      → replaceProduct()            │ │
│  │ - DELETE /products/{id}      → deleteProduct()             │ │
│  └──────────────────────────────────────────────────────────────┘ │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ CategoryController                                           │ │
│  │ - Similar CRUD operations for categories                   │ │
│  └──────────────────────────────────────────────────────────────┘ │
│                                                                    │
│  Responsibilities:                                                 │
│  - Parse HTTP requests & parameters                               │
│  - Delegate to service layer                                      │
│  - Handle response serialization (JSON)                           │
│  - Return appropriate HTTP status codes                           │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────────────────┐
│                    SERVICE LAYER                                   │
│  (@Service, Business Logic Layer)                                 │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ ProductService (Interface)                                   │ │
│  │ - getSingleProduct(Long id)                                │ │
│  │ - getAllProducts(pageNumber, pageSize)                     │ │
│  │ - addNewProduct(Product product)                           │ │
│  │ - updateProduct(Long id, Product product)                  │ │
│  │ - replaceProduct(Long id, Product product)                 │ │
│  │ - deleteProduct(Long productId)                            │ │
│  └──────────────────────────────────────────────────────────────┘ │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ SelfProductService (Implementation)                         │ │
│  │ - Validates business rules                                 │ │
│  │ - Transforms DTOs to Entities                              │ │
│  │ - Handles pagination & sorting                             │ │
│  │ - Exception handling & wrapping                            │ │
│  └──────────────────────────────────────────────────────────────┘ │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ CategoryService & SelfCategoryService                       │ │
│  │ - Similar business logic for categories                    │ │
│  └──────────────────────────────────────────────────────────────┘ │
│                                                                    │
│  Responsibilities:                                                 │
│  - Implement CRUD business logic                                  │
│  - Validate inputs & business constraints                         │
│  - Coordinate between controller & repository                     │
│  - Transaction management                                         │
│  - Exception handling & conversion                                │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────────────────┐
│                    REPOSITORY LAYER                                │
│  (Spring Data JPA, @Repository)                                   │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ ProductRepository extends JpaRepository<Product, Long>      │ │
│  │ - findById(Long id)                                        │ │
│  │ - deleteById(Long id)                                      │ │
│  │ - findAll(Pageable pageable)                               │ │
│  │ - save(Product product)                                    │ │
│  │ - Custom: @Query("...")                                    │ │
│  └──────────────────────────────────────────────────────────────┘ │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ CategoryRepository extends JpaRepository<Category, Long>    │ │
│  │ - Similar CRUD methods                                     │ │
│  └──────────────────────────────────────────────────────────────┘ │
│                                                                    │
│  Responsibilities:                                                 │
│  - Abstract database access logic                                 │
│  - Generate SQL queries automatically                             │
│  - Return Optional/Stream/Page results                            │
│  - Pagination support via Pageable interface                      │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────────────────┐
│                    ORM LAYER (Hibernate)                           │
│                                                                    │
│  - Entity Mapping (Java → SQL)                                    │
│  - Lazy/Eager Loading Strategies                                  │
│  - First-Level Cache (Session)                                    │
│  - Dialect: MySQLDialect                                          │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────────────────┐
│                    DATABASE LAYER                                  │
│  (MySQL Server)                                                    │
│  ┌──────────────────────────────────────────────────────────────┐ │
│  │ productservicejune24 (Database)                              │ │
│  │ ┌────────────────────────────────────────────────────────┐  │ │
│  │ │ category                                               │  │ │
│  │ │ - id (BIGINT, PK)                                     │  │ │
│  │ │ - name (VARCHAR, NOT NULL)                            │  │ │
│  │ │ - description (VARCHAR)                               │  │ │
│  │ │ - created_at, updated_at (DATETIME)                   │  │ │
│  │ └────────────────────────────────────────────────────────┘  │ │
│  │ ┌────────────────────────────────────────────────────────┐  │ │
│  │ │ product                                                │  │ │
│  │ │ - id (BIGINT, PK)                                     │  │ │
│  │ │ - title (VARCHAR)                                     │  │ │
│  │ │ - price (DOUBLE)                                      │  │ │
│  │ │ - category_id (BIGINT, FK → category.id)             │  │ │
│  │ │ - created_at, updated_at (DATETIME)                   │  │ │
│  │ └────────────────────────────────────────────────────────┘  │ │
│  └──────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

---

## 2. Design Patterns Used

### 2.1 Layered Architecture
**Benefit**: Separation of concerns, testability, maintainability

```
Entity Layer (Database Models)
    ↕
Repository Layer (Data Access)
    ↕
Service Layer (Business Logic)
    ↕
Controller Layer (HTTP Interface)
```

### 2.2 Dependency Injection
**Implementation**: Constructor Injection via Spring Container

```java
@Service
public class SelfProductService implements ProductService {
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    
    public SelfProductService(
        ProductRepository productRepository,
        CategoryRepository categoryRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }
}
```

### 2.3 Repository Pattern
**Benefit**: Abstraction of data access logic

```
Service → Repository Interface → Spring Data JPA Implementation → Database
```

### 2.4 Exception Translation
**Benefit**: Domain-specific exceptions instead of generic SQLExceptions

```java
Optional<Product> productOptional = productRepository.findById(id);
if(productOptional.isEmpty()){
    throw new ProductNotFoundException("Product with id "+id+" not found in DB", id);
}
```

### 2.5 Optional Pattern
**Benefit**: Null-safe operations, explicit handling of "no value" cases

```java
Optional<Product> productOptional = productRepository.findById(id);
return productOptional.get();  // or .orElse(null), .orElseThrow(), etc.
```

### 2.6 Pagination Pattern
**Implementation**: PageRequest & Page objects from Spring Data

```java
PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sort);
Page<Product> products = productRepository.findAll(pageRequest);
```

### 2.7 Strategy Pattern
**Usage**: Multiple service implementations (SelfProductService vs FakeStoreProductService)

```
ProductService (Interface)
    ├── SelfProductService (Uses own database)
    └── FakeStoreProductService (Uses external API)
```

---

## 3. Component Interaction Diagram

### Product CRUD Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│                     CREATE (POST /products)                          │
├─────────────────────────────────────────────────────────────────────┤
│ 1. Client sends JSON body                                           │
│    POST /products                                                    │
│    { "title": "Mouse", "price": 299.99, "category": {...} }       │
│                                                                      │
│ 2. ProductController.addNewProduct(@RequestBody Product product)   │
│    - Validates JSON deserialization                                │
│    - Delegates to SelfProductService                               │
│                                                                      │
│ 3. SelfProductService.addNewProduct(Product product)               │
│    - Business logic validation (price > 0, etc.)                   │
│    - Calls productRepository.save(product)                         │
│                                                                      │
│ 4. ProductRepository.save(Product product)                         │
│    - Hibernate persists entity                                      │
│    - Generates INSERT SQL                                          │
│    - Returns saved entity with generated ID                        │
│                                                                      │
│ 5. Service returns saved Product                                    │
│                                                                      │
│ 6. Controller returns 201 Created with Product JSON                │
└─────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                     READ (GET /products/{id})                         │
├──────────────────────────────────────────────────────────────────────┤
│ 1. GET /products/1                                                   │
│                                                                       │
│ 2. ProductController.getProductById(@PathVariable Long id)          │
│    - Extracts ID from path variable                                 │
│    - Delegates to SelfProductService                                │
│                                                                       │
│ 3. SelfProductService.getSingleProduct(Long id)                     │
│    - Calls productRepository.findById(id)                           │
│    - Receives Optional<Product>                                     │
│    - Checks if empty: YES → throw ProductNotFoundException          │
│    - Returns Product entity                                          │
│                                                                       │
│ 4. ProductRepository.findById(Long id)                              │
│    - Hibernate generates: SELECT * FROM product WHERE id = ?        │
│    - Executes query, returns Optional                               │
│                                                                       │
│ 5. Controller wraps Product in ResponseEntity<Product>             │
│    - Sets status: HttpStatus.OK (200)                               │
│                                                                       │
│ 6. Jackson ObjectMapper serializes Product → JSON                   │
│                                                                       │
│ 7. Client receives 200 OK with Product JSON                         │
└──────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                UPDATE (PATCH /products/{id})                          │
├──────────────────────────────────────────────────────────────────────┤
│ 1. PATCH /products/1                                                 │
│    { "title": "Wireless Mouse" }  (partial update)                  │
│                                                                       │
│ 2. ProductController.updateProduct(@PathVariable Long id,           │
│                                    @RequestBody Product product)    │
│    - Extracts ID and request body                                   │
│                                                                       │
│ 3. SelfProductService.updateProduct(Long id, Product product)       │
│    - Finds existing product by ID                                   │
│    - Checks if product exists                                       │
│    - Merges new values (only non-null fields updated)              │
│    - Saves updated entity                                            │
│                                                                       │
│ 4. ProductRepository.save(productInDb)                              │
│    - Hibernaterecognizes existing entity (has ID)                   │
│    - Generates UPDATE SQL                                           │
│    - Returns updated Product                                         │
│                                                                       │
│ 5. Client receives 200 OK with updated Product JSON                 │
└──────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                  DELETE (DELETE /products/{id})                       │
├──────────────────────────────────────────────────────────────────────┤
│ 1. DELETE /products/1                                                │
│                                                                       │
│ 2. ProductController.deleteProduct(@PathVariable Long productId)    │
│    - Delegates to service                                            │
│                                                                       │
│ 3. SelfProductService.deleteProduct(Long productId)                 │
│    - Calls productRepository.deleteById(productId)                  │
│                                                                       │
│ 4. ProductRepository.deleteById(Long id)                            │
│    - Hibernate generates DELETE SQL                                 │
│    - Deletes record from database                                   │
│                                                                       │
│ 5. Controller returns 204 No Content                                │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 4. Error Handling Architecture

```
┌────────────────────────────────────────────────────────┐
│ Exception occurs in Service Layer                      │
│ e.g., productOptional.isEmpty()                       │
└────────────────────────┬───────────────────────────────┘
                         │
                         ▼
┌────────────────────────────────────────────────────────┐
│ Throw Domain-Specific Exception                       │
│ new ProductNotFoundException("...", id)               │
└────────────────────────────┬───────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────┐
│ Bubbles up through Service → Controller               │
│                                                        │
│ @RestController                                        │
│ public class ProductController {                       │
│     @GetMapping("/{id}")                              │
│     throws ProductNotFoundException  ← declaring throw │
│ }                                                      │
└────────────────────────────┬───────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────┐
│ ControllerAdvice / ExceptionHandler catches it        │
│ (Global exception handling)                           │
│                                                        │
│ @ControllerAdvice                                     │
│ @ExceptionHandler(ProductNotFoundException.class)    │
│ → Logs exception                                      │
│ → Formats error response                             │
│ → Returns appropriate HTTP status (404, 400, etc.)   │
└────────────────────────────┬───────────────────────────┘
                             │
                             ▼
┌────────────────────────────────────────────────────────┐
│ HTTP Response sent to Client                          │
│ Status: 404 Not Found                                 │
│ Body: { "error": "Product not found", "id": 1 }     │
└────────────────────────────────────────────────────────┘
```

---

## 5. Data Flow Architecture

### Request to Response Journey

```
HTTP Request
│
├─ URL: /products/1
├─ Method: GET
├─ Headers: { ... }
├─ Body: (empty for GET)
│
▼
DispatcherServlet (Spring's central request handler)
│
▼ (URL → Handler Mapping)
ProductController.getProductById(id)
│
├─ Extract: @PathVariable("id") → 1
├─ Validate: id > 0? (basic validation)
├─ Prepare: Create ResponseEntity object
│
▼
SelfProductService.getSingleProduct(id)
│
├─ Fetch: productRepository.findById(1)
├─ Check: Optional.isEmpty()?
│  ├─ YES: throw ProductNotFoundException
│  └─ NO: return product
│
▼
ProductRepository.findById(id)
│
├─ Query: SELECT * FROM product WHERE id = ?
├─ Execute: @ MySQL
└─ Return: Optional<Product>
    ├─ Empty: Optional.empty()
    └─ Found: Optional.of(productEntity)

▼ (Response Path)
Service returns Product
│
▼
Controller sets:
├─ Body: Product object
├─ Status: 200 OK
└─ Headers: Content-Type: application/json

▼
Jackson Serialization
│
├─ Product object → JSON string
└─ { "id": 1, "title": "...", "price": ..., ... }

▼
HTTP Response
│
├─ Status: 200 OK
├─ Headers: Content-Type: application/json
├─ Body: { "id": 1, "title": "...", ... }
│
▼
Client receives JSON and parses it
```

---

## 6. Transactional Architecture

### Transaction Flow for Update Operation

```
@Transactional (Spring manages this)
SelfProductService.updateProduct(Long id, Product product)
    │
    ├─ BEGIN TRANSACTION
    │
    ├─ Step 1: productRepository.findById(id)
    │  └─ SELECT product FROM product WHERE id = ?
    │
    ├─ Step 2: Validate
    │  └─ if (productOptional.isEmpty()) throw Exception
    │     ※ At this point, transaction can be rolled back
    │
    ├─ Step 3: Update entity in memory
    │  └─ productInDb.setTitle(...) // Dirty check enabled
    │
    ├─ Step 4: productRepository.save(productInDb)
    │  └─ Hibernate detects changes (dirty checking)
    │     → Generates UPDATE SQL
    │     → Executes UPDATE at database
    │
    ├─ Step 5: Return updated entity
    │
    └─ COMMIT TRANSACTION (on successful completion)
       or
       ROLLBACK (if exception occurs)

Exception during transaction:
    ├─ ANY exception
    │  └─ @Transactional catches
    │     └─ Marks transaction for rollback
    │     └─ All changes reverted
    │     └─ Exception propagated upward
    │
    └─ Guaranteed data consistency
```

---

## 7. Dependency Graph

```
ProductController
    │
    ├─ depends on: ProductService (interface)
    │
    └─ resolves to: SelfProductService (via @Qualifier or @Primary)
                        │
                        ├─ depends on: ProductRepository
                        │                   │
                        │                   └─ Spring Data
                        │                       └─ generates implementation
                        │
                        └─ depends on: CategoryRepository
                               │
                               └─ Spring Data
                                   └─ generates implementation


CategoryController
    │
    ├─ depends on: CategoryService (interface) @Qualifier("selfCategoryService")
    │
    └─ resolves to: SelfCategoryService
                        │
                        ├─ depends on: ProductRepository
                        │
                        └─ depends on: CategoryRepository


Spring resolves at runtime:
    └─ Creates singleton instances
       └─ Constructor injects dependencies
       └─ Application ready to serve requests
```

---

## 8. Database Connection Pooling

```
Connection Pool (configured by Spring)
    │
    ├─ Max Pool Size: (default 10 in Spring Boot)
    ├─ Min Idle: 5
    ├─ Connection Timeout: 30 seconds
    │
    └─ Available Connections: [C1, C2, C3, C4, C5]
        │
        ├─ Request 1
        │  └─ Borrows C1
        │     └─ Executes query
        │     └─ Returns C1 to pool
        │
        ├─ Request 2
        │  └─ Borrows C2
        │     └─ Concurrent with Request 1
        │
        └─ Request N (if > 5)
           └─ Waits for available connection
              └─ Timeout after 30 sec
```

---

## 9. Multi-threading Consideration

```
ProductController (Thread-safe)
    │
    └─ Each HTTP request → Separate thread
       │
       ├─ Thread 1: GET /products/1
       │  └─ Accesses separate service instance? NO
       │     └─ Service is @Singleton
       │     └─ But repositories are stateless
       │     └─ Database connections are thread-safe
       │     └─ Each thread gets own DB connection from pool
       │
       ├─ Thread 2: GET /products/2
       │  └─ Simultaneous execution possible
       │     └─ Different connections
       │     └─ Different queries
       │
       └─ Conclusion: Safe for concurrent requests
```

---

## 10. Configuration Architecture

```
application.properties (Source)
    │
    ├─ spring.datasource.url
    ├─ spring.datasource.username
    ├─ spring.datasource.password
    ├─ spring.datasource.driver-class-name
    │
    └─ Loaded by Spring (PropertySourcesPlaceholderConfigurer)
        │
        ├─ Supports ${ENVIRONMENT_VARIABLE} resolution
        ├─ Supports direct property values
        │
        └─ Available throughout           application
            ├─ @Value("${spring.datasource.url}")
            ├─ Environment.getProperty()
            │
            └─ DataSource bean created
                └─ Connection Pool initialized
                └─ Ready for queries
```

This comprehensive architecture documentation covers design patterns, component interactions, error handling, data flows, transactions, and concurrency considerations for the ProductService application.

