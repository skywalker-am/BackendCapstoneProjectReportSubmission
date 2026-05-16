# Working Flow - Detailed Step-by-Step

## 1. Application Startup Flow

### Step 1: JVM Launches
```
Java Virtual Machine starts
    │
    └─ Loads ProductServiceApplication.class
```

### Step 2: Spring Boot Initialization
```
SpringApplication.run(ProductServiceApplication.class, args)
    │
    ├─ Spring Context loads
    ├─ Scan @SpringBootApplication annotation
    ├─ Auto-scan packages: com.backendproject.productservice
    │
    └─ Discover annotated classes:
       ├─ @RestController classes (ProductController, CategoryController)
       ├─ @Service classes (SelfProductService, SelfCategoryService)
       ├─ @Repository classes (ProductRepository, CategoryRepository)
       └─ @Configuration classes
```

### Step 3: Dependency Injection
```
Spring Container creates bean instances:
    │
    ├─ ProductController bean
    │  └─ Inject: ProductService
    │
    ├─ SelfProductService bean
    │  ├─ Inject: ProductRepository
    │  └─ Inject: CategoryRepository
    │
    ├─ CategoryController bean
    │  └─ Inject: CategoryService (@Qualifier("selfCategoryService"))
    │
    ├─ SelfCategoryService bean
    │  ├─ Inject: ProductRepository
    │  └─ Inject: CategoryRepository
    │
    └─ ProductRepository, CategoryRepository
       └─ Spring Data JPA generates implementations
```

### Step 4: Database Connection
```
DataSource initialization:
    │
    ├─ Read application.properties
    ├─ Get database credentials from environment variables
    ├─ Create connection pool
    │  ├─ Min Idle: 5 connections
    │  ├─ Max Pool Size: 10 connections
    │  └─ Connection timeout: 30 seconds
    │
    └─ Test connection: Ping MySQL database
```

### Step 5: Flyway Migrations
```
Database migration check:
    │
    ├─ Query: SELECT * FROM flyway_schema_history
    │
    ├─ First Run?
    │  ├─ NO migrations found
    │  ├─ Execute: V1__Initial_Schema.sql (if present)
    │  ├─ Create tables: category, product
    │  └─ Record: Flyway history
    │
    └─ Subsequent Runs?
       ├─ Migrations already applied
       └─ Skip (versioning prevents re-execution)
```

### Step 6: Hibernateinitialization
```
Hibernate SessionFactory creation:
    │
    ├─ Scan JPA entity classes:
    │  ├─ @Entity Product
    │  ├─ @Entity Category
    │  └─ @MappedSuperclass BaseModel
    │
    ├─ Build dialect mapping (MySQL)
    │
    ├─ Configure:
    │  ├─ show-sql: true (log SQL statements)
    │  ├─ format_sql: true (pretty-print SQL)
    │  ├─ hibernate.ddl-auto: update (optional schema sync)
    │  └─ Cascade behavior
    │
    └─ SessionFactory ready
```

### Step 7: Application Ready
```
Application successfully started
    │
    ├─ Server port: listening on 8080
    ├─ DispatcherServlet ready
    ├─ All endpoints registered
    │
    └─ Ready to accept requests
       Output: "Started ProductServiceApplication in X.XXX seconds"
```

---

## 2. Request-Response Lifecycle

### Complete Flow: GET /products/1

```
┌─────────────────────────────────────────────────────────────┐
│ CLIENT SIDE                                                  │
├─────────────────────────────────────────────────────────────┤
│ 1. Client sends HTTP request                               │
│    GET /products/1 HTTP/1.1                                 │
│    Host: localhost:8080                                     │
│    User-Agent: curl / Postman                               │
│    Accept: application/json                                 │
│                                                              │
└───────────────────────┬──────────────────────────────────────┘
                        │ (Network)
                        ▼
┌─────────────────────────────────────────────────────────────┐
│ SERVER SIDE - SPRING REQUEST PROCESSING                      │
├─────────────────────────────────────────────────────────────┤
│ 2. DispatcherServlet receives request                       │
│    ├─ Parse HTTP headers                                    │
│    ├─ Parse HTTP body (if present)                          │
│    └─ Create HttpServletRequest object                      │
│                                                              │
│ 3. Handler Mapping (find controller method)                 │
│    ├─ Match URL: /products/1                                │
│    ├─ Match HTTP method: GET                                │
│    ├─ Search: RequestMappingHandlerMapping                  │
│    │                                                         │
│    │ Result: ProductController.getProductById(@PathVariable │
│    │         ("id") Long id)                                │
│    │                                                         │
│    └─ Extract path variable: id = 1L                        │
│                                                              │
│ 4. Invoke Controller Method                                 │
│    ProductController.getProductById(1L)                     │
│    {                                                         │
│      // Create ResponseEntity wrapper                       │
│      ResponseEntity<Product> responseEntity = new          │
│        ResponseEntity<>(                                    │
│          productService.getSingleProduct(1L),             │
│          HttpStatus.OK                                      │
│        );                                                    │
│      return responseEntity;                                 │
│    }                                                         │
│                                                              │
│ 5. Service Method Invocation                                │
│    SelfProductService.getSingleProduct(1L)                  │
│    {                                                         │
│      Optional<Product> productOptional =                    │
│        productRepository.findById(1L);                      │
│                                                              │
│      if(productOptional.isEmpty()) {                        │
│        throw new ProductNotFoundException(                  │
│          "Product with id 1 not found in DB", 1L           │
│        );                                                    │
│      }                                                       │
│      return productOptional.get();                          │
│    }                                                         │
│                                                              │
│ 6. Repository Method (Spring Data JPA)                      │
│    ProductRepository.findById(1L)                           │
│    ├─ Proxy intercepts call                                 │
│    ├─ Generate HQL: SELECT p FROM Product p WHERE          │
│    │               p.id = :id                              │
│    ├─ Create Query object                                   │
│    └─ Proceed to Hibernate layer                            │
│                                                              │
│ 7. Hibernate ORM Layer                                       │
│    ├─ Check 1st level cache (Session)                      │
│    │  └─ Product with id=1 in cache? NO                   │
│    │                                                         │
│    ├─ Convert HQL to SQL (Dialect: MySQL)                  │
│    │  SQL: SELECT product0_.id, product0_.title,           │
│    │       product0_.price, product0_.category_id,         │
│    │       product0_.created_at, product0_.updated_at      │
│    │       FROM product product0_                           │
│    │       WHERE product0_.id = ?                          │
│    │                                                         │
│    ├─ Prepare Statement (precompiled SQL)                  │
│    ├─ Bind parameters: PS.setLong(1, 1L)                   │
│    │                                                         │
│    └─ Get JDBC Connection                                   │
│       ├─ Request from connection pool                       │
│       ├─ Wait if no available connection (timeout 30s)     │
│       └─ Execute: connection.createStatement()             │
│                                                              │
│ 8. Database Layer                                            │
│    MySQL Server receives SQL:                               │
│    ├─ Parse SQL                                             │
│    ├─ Create query execution plan                           │
│    ├─ Optimize using INDEX idx_id                           │
│    ├─ Access B-tree to find row with id=1                  │
│    ├─ Read row data from disk                               │
│    └─ Return ResultSet to driver                            │
│                                                              │
│ 9. Process Results                                           │
│    Hibernate reads ResultSet:                               │
│    ├─ Row found? YES                                        │
│    ├─ Hydrate object:                                       │
│    │  Product product = new Product()                       │
│    │  product.setId(1L)                                     │
│    │  product.setTitle("Wireless Mouse")                    │
│    │  product.setPrice(299.99)                              │
│    │  product.setCategory(...) // Fetch category (eager)   │
│    │  product.setCreatedAt(...)                             │
│    │  product.setUpdatedAt(...)                             │
│    │                                                         │
│    ├─ Store in 1st level cache                              │
│    └─ Wrap in Optional<Product>                             │
│                                                              │
│ 10. Return through layers                                    │
│    Repository returns Optional<Product>                    │
│    ├─ Service checks: isEmpty()? NO                         │
│    ├─ Service returns: product.get()                        │
│    └─ Controller receives Product entity                    │
│                                                              │
│ 11. Response Preparation                                     │
│    ├─ ResponseEntity wrapping complete                      │
│    ├─ Body: Product entity                                  │
│    ├─ Status: 200 OK                                        │
│    └─ Headers: Content-Type: application/json              │
│                                                              │
│ 12. Serialization (Jackson ObjectMapper)                    │
│    Product entity → JSON:                                   │
│    {                                                         │
│      "id": 1,                                               │
│      "title": "Wireless Mouse",                             │
│      "price": 299.99,                                       │
│      "category": {                                          │
│        "id": 1,                                             │
│        "name": "Accessories",                               │
│        "description": "...",                                │
│        "createdAt": "2024-05-16T10:00:00",                 │
│        "updatedAt": "2024-05-16T10:00:00"                  │
│      },                                                      │
│      "createdAt": "2024-05-16T10:30:00",                   │
│      "updatedAt": "2024-05-16T10:30:00"                    │
│    }                                                         │
│                                                              │
│ 13. HTTP Response Construction                              │
│    Status Line: HTTP/1.1 200 OK                             │
│    Headers:                                                  │
│      Content-Type: application/json                         │
│      Content-Length: 347                                    │
│      Date: Wed, 16 May 2024 10:30:00 GMT                   │
│      Server: Apache Tomcat/10.0.0                           │
│    Body: [JSON string from step 12]                         │
│                                                              │
│ 14. Return to DispatcherServlet                             │
│    ├─ HttpServletResponse populated                         │
│    ├─ Response committed                                    │
│    └─ Headers flushed to client                             │
│                                                              │
└───────────────────────┬──────────────────────────────────────┘
                        │ (Network)
                        ▼
┌─────────────────────────────────────────────────────────────┐
│ CLIENT RECEIVES RESPONSE                                     │
├─────────────────────────────────────────────────────────────┤
│ 15. Parse HTTP Response                                    │
│    ├─ Read status: 200 OK                                   │
│    ├─ Read headers                                          │
│    ├─ Read body (JSON)                                      │
│    │                                                         │
│    └─ Client deserializes JSON                              │
│       ├─ JavaScript: JSON.parse()                           │
│       ├─ Java: ObjectMapper.readValue()                     │
│       ├─ Python: json.loads()                               │
│       └─ Creates object representation                      │
│                                                              │
│ 16. Display to User                                          │
│    ├─ Web browser renders data                              │
│    ├─ Mobile app displays information                       │
│    ├─ Terminal shows formatted output                       │
│    └─ User sees product details                             │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

---

## 3. Transaction Lifecycle: UPDATE Operation

### Detailed Steps

```
PATCH /products/1 withbody: { "price": 249.99 }

┌──────────────────────────────────────────────────────┐
│ BEGIN TRANSACTION (@Transactional)                  │
├──────────────────────────────────────────────────────┤
│                                                      │
│ 1. Transaction starts                               │
│    ├─ Spring wraps service method                    │
│    ├─ Hibernate Session created                      │
│    ┦─ 1st level cache activated                      │
│    └─ Dirty checking enabled                         │
│                                                      │
│ 2. Load current product                             │
│    ProductRepository.findById(1L)                    │
│    ├─ SELECT * FROM product WHERE id = 1           │
│    ├─ Create Product object                         │
│    ├─ Store in Session cache (1st level)            │
│    └─ Entity state = MANAGED                        │
│                                                      │
│   Current state (in memory):                         │
│   Product[                                           │
│     id=1,                                            │
│     title="Wireless Mouse",                          │
│     price=299.99,  ← Current value                  │
│     category=...                                     │
│   ]                                                  │
│                                                      │
│ 3. Modify entity                                     │
│    productInDb.setPrice(249.99)                      │
│    ├─ Change detected by Hibernate                   │
│    ├─ Set dirty flag = true                          │
│    │                                                  │
│    │ Current state:                                   │
│    │ Product[                                        │
│    │   id=1,                                         │
│    │   title="Wireless Mouse",                       │
│    │   price=249.99,  ← Modified!!                  │
│    │   category=...                                  │
│    │ ]                                               │
│    │                                                  │
│    └─ Entity state = DIRTY (MANAGED but changed)    │
│                                                      │
│ 4. Explicit save (or auto-flush)                     │
│    ProductRepository.save(productInDb)               │
│    ├─ Hibernate detects: entity already in cache    │
│    ├─ Recognizes modification (dirty flag)           │
│    ├─ Generate UPDATE SQL:                           │
│    │  UPDATE product SET price = 249.99, ...        │
│    │  WHERE id = 1                                   │
│    │                                                  │
│    └─ SQL queued for flush (not executed yet)        │
│                                                      │
│ 5. Continue transaction...                           │
│    (other operations could happen here)              │
│                                                      │
│ 6. Flush pending changes                             │
│    (Happens before COMMIT)                           │
│    ├─ Iterate queued SQL statements                  │
│    ├─ Execute: UPDATE product SET price = 249.99    │
│    │          WHERE id = 1                           │
│    ├─ Database confirms changes                      │
│    └─ Update timestamp: updated_at = NOW()           │
│                                                      │
│ 7. COMMIT TRANSACTION                                │
│    ├─ All SQL executed successfully                  │
│    ├─ Database commits transaction                   │
│    ├─ Changes persistent                             │
│    ├─ Session closed                                 │
│    ├─ 1st level cache cleared                        │
│    ├─ Dirty flag reset                               │
│    └─ Entity state = DETACHED                        │
│                                                      │
└──────────────────────────────────────────────────────┘

SUCCESS: Response 200 OK
Product entity with updated price returned to client
```

---

## 4. Exception Handling Flow

```
Service method: getSingleProduct(999L)
    │
    ▼
Repository: findById(999L)
    │
    ▼
Database query executes
    │
    ├─ No result found
    └─ ResultSet empty
      
    ▼
Optional.empty() returned
    │
    ▼
Service checks: if (isEmpty())
    │
    ├─ TRUE
    │
    ▼
    throw new ProductNotFoundException(
      "Product with id 999 not found in DB",
      999L
    )
    │
    ▼ (Exception bubbles up stack)
    │
    ├─ SelfProductService (origin)
    ├─ ProductController (called from here)
    ├─ DispatcherServlet (catches)
    │
    ▼
Hibernate SessionFactory

DispatcherServlet processes exception:
    │
    ├─ Searches for exception handlers
    ├─ Calls: HandlerExceptionResolver chain
    │
    ├─ Found: @ControllerAdvice handler
    │         @ExceptionHandler
    │         (ProductNotFoundException.class)
    │
    ▼
GlobalExceptionHandler.handle
    (ProductNotFoundException ex)
    {
      // Log the exception
      logger.error("Product not found", ex);
      
      // Create response DTO
      ExceptionDto exDto = new ExceptionDto();
      exDto.setError(ex.getMessage());
      exDto.setId(ex.getId());
      exDto.setTimestamp(LocalDateTime.now());
      
      //Return ResponseEntity
      return new ResponseEntity<>(
        exDto,
        HttpStatus.NOT_FOUND  // 404
      );
    }
    │
    ▼
Response built:
    Status: 404 Not Found
    Body: {
      "error": "Product with id 999 not found in DB",
      "id": 999,
      "timestamp": "2024-05-16T10:35:00"
    }
    │
    ▼
Returned to client
```

This comprehensive documentation covers the complete lifecycle from startup through request handling and error management!

