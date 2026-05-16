# ProductService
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
# Clone and navigate to the project
cd ProductService

# Set environment variables (or edit application.properties)
$env:PRODUCT_SERVICE_LOCAL_DB_URL = "jdbc:mysql://localhost:3306/productservicejune24"
$env:PRODUCT_SERVICE_LOCAL_DB_USERNAME = "root"
$env:PRODUCT_SERVICE_LOCAL_DB_PASSWORD = "root"

# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Access the API
# Base URL: http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html (if enabled)
```

---

## 📖 Project Overview

**ProductService** is a comprehensive **microservice** designed for an e-commerce platform that manages products and their categories. It follows a **layered architecture** design pattern and implements **RESTful APIs** for complete CRUD operations.

### Core Purpose:
- Manage product catalog data (Create, Read, Update, Delete)
- Organize products by categories
- Support pagination and filtering
- Provide robust error handling and validation
- Demonstrate enterprise-level Spring Boot application design

### Key Features:
✅ RESTful API design  
✅ MySQL database with JPA/Hibernate ORM  
✅ Flyway database migrations  
✅ Pagination with sorting  
✅ Exception handling with custom exceptions  
✅ Spring Data JPA repositories  
✅ OpenAPI/Swagger documentation  
✅ Redis support (infrastructure ready)  

---

## 🏗️ Architecture Highlights

### Layered Architecture Pattern

```
┌─────────────────────────────────────────────────────────┐
│           HTTP Request (REST Clients / Browser)          │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│        CONTROLLER LAYER (@RestController)               │
│  ProductController  │  CategoryController                │
│  (Handle HTTP Requests, Route to Services)             │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│        SERVICE LAYER (@Service)                          │
│  SelfProductService  │  SelfCategoryService             │
│  (Business Logic, Data Transformation, Validation)     │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│    REPOSITORY LAYER (Spring Data JPA)                    │
│  ProductRepository  │  CategoryRepository               │
│  (Database Queries, Entity Persistence)                 │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│           DATABASE (MySQL)                               │
│   Tables: product, category, ...                         │
└─────────────────────────────────────────────────────────┘
```

---

## 🛠️ Technologies & Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Java | 17 |
| **Framework** | Spring Boot | 3.3.5 |
| **Database** | MySQL | 9.1.0 (connector) |
| **ORM** | Hibernate (Spring Data JPA) | 3.3.5 |
| **DB Migration** | Flyway | 11.5.0 |
| **Build Tool** | Maven | 3.0+ |
| **Documentation** | SpringDoc OpenAPI | 2.1.0 |
| **Cache** | Redis | 3.4.3 (optional) |
| **Testing** | JUnit 5, Mockito | 3.3.5 |
| **Lombok** | Code Generation | latest |

---

## 📁 Project Structure

```
ProductService/
├── src/
│   ├── main/
│   │   ├── java/com/backendproject/productservice/
│   │   │   ├── ProductServiceApplication.java       (Main entry point)
│   │   │   ├── controllers/
│   │   │   │   ├── ProductController.java          (Product HTTP endpoints)
│   │   │   │   ├── CategoryController.java         (Category HTTP endpoints)
│   │   │   │   └── SampleController.java
│   │   │   ├── services/
│   │   │   │   ├── ProductService.java             (Interface)
│   │   │   │   ├── SelfProductService.java         (Implementation)
│   │   │   │   ├── CategoryService.java            (Interface)
│   │   │   │   ├── SelfCategoryService.java        (Implementation)
│   │   │   │   └── FakeStoreProductService.java
│   │   │   ├── models/
│   │   │   │   ├── BaseModel.java                  (Abstract base with ID, timestamps)
│   │   │   │   ├── Product.java                    (Product entity)
│   │   │   │   └── Category.java                   (Category entity)
│   │   │   ├── repositories/
│   │   │   │   ├── ProductRepository.java          (Product DB queries)
│   │   │   │   └── CategoryRepository.java         (Category DB queries)
│   │   │   ├── exceptions/
│   │   │   │   ├── ProductNotFoundException.java
│   │   │   │   └── CategoryNotFoundException.java
│   │   │   ├── dtos/
│   │   │   │   ├── ExceptionDto.java
│   │   │   │   └── FakeStoreProductDto.java
│   │   │   ├── controllerAdvice/               (Global exception handling)
│   │   │   ├── configurations/                 (Spring configurations)
│   │   │   ├── inheritanceTypes/               (Inheritance mapping examples)
│   │   │   ├── projections/                    (Query projections)
│   │   │   └── misc/
│   │   └── resources/
│   │       ├── application.properties          (Configuration file)
│   │       ├── db/migration/                   (Flyway SQL scripts)
│   │       ├── static/                         (Static resources)
│   │       └── templates/                      (Template files)
│   └── test/
│       └── java/com/backendproject/productservice/
│           ├── ProductServiceApplicationTests.java
│           ├── controllers/                    (Controller tests)
│           └── services/                       (Service tests)
├── pom.xml                                     (Maven configuration)
├── mvnw & mvnw.cmd                            (Maven wrapper)
├── README.md                                   (This file)
├── docs/                                       (Detailed documentation)
│   ├── ARCHITECTURE.md
│   ├── DIAGRAMS.md
│   ├── DATABASE_SCHEMA.md
│   ├── API_DOCUMENTATION.md
│   └── WORKING_FLOW.md
└── target/                                     (Build output)
```

---

## 🗄️ Database Design

### Entity Relationship Diagram (ERD)

```
┌──────────────────────────┐         ┌──────────────────────────┐
│       CATEGORY           │         │       PRODUCT            │
├──────────────────────────┤         ├──────────────────────────┤
│ id (PK)                  │◄────────│ id (PK)                  │
│ name (NOT NULL)          │    1:M  │ title                    │
│ description              │         │ price                    │
│ createdAt                │         │ category_id (FK)         │
│ updatedAt                │         │ createdAt                │
└──────────────────────────┘         │ updatedAt                │
                                     └──────────────────────────┘

Relationship: One Category has Many Products (1:M)
Cascade: PERSIST & REMOVE enabled
```

### Table Schema

**category table:**
```sql
CREATE TABLE category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  created_at DATETIME,
  updated_at DATETIME
);
```

**product table:**
```sql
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

---

## 🔌 API Endpoints

### Product Endpoints

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| GET | `/products/{id}` | Get product by ID | 200 OK |
| GET | `/products?pageNumber=0&pageSize=10` | List all products (paginated) | 200 OK |
| POST | `/products` | Create new product | 201 Created |
| PATCH | `/products/{id}` | Partial update product | 200 OK |
| PUT | `/products/{id}` | Full replace product | 200 OK |
| DELETE | `/products/{id}` | Delete product | 204 No Content |

### Category Endpoints

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| GET | `/categories/{id}` | Get category by ID | 200 OK |
| GET | `/categories` | List all categories | 200 OK |
| POST | `/categories` | Create new category | 201 Created |
| PATCH | `/categories/{id}` | Partial update category | 200 OK |
| PUT | `/categories/{id}` | Full replace category | 200 OK |
| DELETE | `/categories/{id}` | Delete category | 204 No Content |

### Example Requests/Responses

**Create Product:**
```
POST /products
Content-Type: application/json

{
  "title": "Wireless Mouse",
  "price": 299.99,
  "category": {
    "id": 1
  }
}
```

**Response (201 Created):**
```json
{
  "id": 5,
  "title": "Wireless Mouse",
  "price": 299.99,
  "category": { "id": 1, "name": "Accessories" },
  "createdAt": "2024-05-16T10:30:00",
  "updatedAt": "2024-05-16T10:30:00"
}
```

---

## 🔄 Working Flow - Step by Step

### Complete Request Flow Diagram

```
┌──────────────────┐
│ Client Request   │ (e.g., GET /products/1)
└────────┬─────────┘
         │
         ▼
    ┌─────────────────────────────────────┐
    │ DispatcherServlet (Spring)          │
    │ URL Mapped to ProductController     │
    └────────┬────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ ProductController.getProductById()     │
    │ @GetMapping("/{id}")                   │
    │ Extract path variable: id = 1          │
    └────────┬─────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ SelfProductService.getSingleProduct()  │
    │ - Validate inputs                      │
    │ - Apply business logic                 │
    └────────┬─────────────────────────────┘
             │
             ▼
    ┌─────────────────────────────────────────┐
    │ ProductRepository.findById(1)           │
    │ - Extends JpaRepository<Product, Long>  │
    │ - Generates SQL query                   │
    └────────┬──────────────────────────────┘
             │
             ▼
    ┌──────────────────────────────────────────┐
    │ Hibernate ORM                            │
    │ SELECT product FROM product WHERE id=1   │
    └────────┬───────────────────────────────┘
             │
             ▼
    ┌───────────────────────────────────────┐
    │ MySQL Database                        │
    │ Executes Query, Returns Result        │
    └────────┬──────────────────────────────┘
             │
             ▼
    ┌──────────────────────────────────────┐
    │ Repository Returns Optional<Product> │
    │ Check: if present? → proceed         │
    │ if empty? → throw ProductNotFoundException
    └────────┬───────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ Service Returns Product Entity         │
    └────────┬─────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ Controller Wraps in ResponseEntity     │
    │ Status: HttpStatus.OK (200)            │
    └────────┬─────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ Spring Serializes Entity to JSON       │
    │ (via Jackson ObjectMapper)             │
    └────────┬─────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ HTTP Response                          │
    │ Status: 200 OK                         │
    │ Body: { "id": 1, "title": "...", ... } │
    └────────┬─────────────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ Client Receives Response               │
    └────────────────────────────────────────┘
```

### 6 Core Operations Flow

**1. Create Product (POST)**
```
POST Request with JSON Body
    ↓
Controller validates JSON
    ↓
Service: Transform DTO → Entity, validate business rules
    ↓
Repository: Save entity to DB
    ↓
Database: INSERT into product table
    ↓
Return saved entity with generated ID (201 Created)
```

**2. Read Product (GET)**
```
GET request with id parameter
    ↓
Controller extractsPath variable
    ↓
Service: Query database
    ↓
Repository: findById(id) → Optional<Product>
    ↓
Check if exists: YES → return 200 | NO → throw ProductNotFoundException
    ↓
Response: JSON with product data
```

**3. Update Product (PATCH)**
```
PATCH request with JSON modifications
    ↓
Controller receives update payload
    ↓
Service: Fetch current product, merge new values (partial update)
    ↓
Repository: Save updated entity
    ↓
Database: UPDATE product table
    ↓
Response: Updated product (200 OK)
```

**4. Replace Product (PUT)**
```
PUT request with complete JSON
    ↓
Controller receives full product data
    ↓
Service: Fetch current, replace all fields
    ↓
Repository: Save replaced entity
    ↓
Database: UPDATE product table
    ↓
Response: Replaced product (200 OK)
```

**5. Delete Product (DELETE)**
```
DELETE request with id
    ↓
Controller extracts id
    ↓
Service: Check existence & business constraints
    ↓
Repository: deleteById(id)
    ↓
Database: DELETE from product table
    ↓
Response: 204 No Content
```

**6. List Products (GET with pagination)**
```
GET /products?pageNumber=0&pageSize=10
    ↓
Controller reads pagination params
    ↓
Service: Build PageRequest with sorting
    ↓
Repository: findAll(Pageable)
    ↓
Database: SELECT * FROM product LIMIT 10 (sorted by title ASC, price DESC)
    ↓
Response: Page<Product> with metadata (totalElements, totalPages, etc.)
```

---

## 🏗️ Build, Run & Test

### Prerequisites
- JDK 17+ installed
- MySQL 8.0+ running
- Maven 3.6+ (or use embedded `mvnw`)

### Build Steps

```powershell
# 1. Navigate to project directory
cd ProductService

# 2. Set environment variables
$env:PRODUCT_SERVICE_LOCAL_DB_URL = "jdbc:mysql://localhost:3306/productservicejune24"
$env:PRODUCT_SERVICE_LOCAL_DB_USERNAME = "root"
$env:PRODUCT_SERVICE_LOCAL_DB_PASSWORD = "root"

# 3. Clean and build (skip tests)
./mvnw clean package -DskipTests

# 4. Build with tests
./mvnw clean package

# View test results
# Build output: target/site/surefire-report.html
```

### Run Application

```powershell
# Option 1: Maven plugin
./mvnw spring-boot:run

# Option 2: JAR execution
java -jar target/ProductService-0.0.3-SCALER.jar

# Option 3: IDE (IntelliJ/Eclipse)
# Right-click ProductServiceApplication.java → Run
```

### Run Tests

```powershell
# All tests
./mvnw test

# Single test class
./mvnw test -Dtest=ProductServiceApplicationTests

# With coverage
./mvnw clean test jacoco:report
```

### Access Application

- **Base URL**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

---

## 📚 Documentation Links

Detailed documentation is available in the `docs/` folder:

- **[ARCHITECTURE.md](docs/ARCHITECTURE.md)** - Detailed architecture, design patterns, and component interactions
- **[DIAGRAMS.md](docs/DIAGRAMS.md)** - Comprehensive ASCII and PlantUML diagrams (sequence, class, component)
- **[DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md)** - Full database schema, relationships, and migrations
- **[API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md)** - Complete API reference with curl examples
- **[WORKING_FLOW.md](docs/WORKING_FLOW.md)** - Detailed working flow with sequence diagrams

---

## ✅ Verification Checklist (for Semester Submission)

Before submitting your project report, verify:

- [ ] Project builds successfully → `./mvnw clean package`
- [ ] Application starts without errors → `./mvnw spring-boot:run`
- [ ] All unit and integration tests PASS → `./mvnw test`
- [ ] CRUD endpoints working (both products and categories)
  - [ ] POST /products (create)
  - [ ] GET /products (list with pagination)
  - [ ] GET /products/{id} (read)
  - [ ] PATCH /products/{id} (update)
  - [ ] PUT /products/{id} (replace)
  - [ ] DELETE /products/{id} (delete)
  - [ ] All category endpoints working similarly
- [ ] Database migrations applied correctly
- [ ] Exception handling working (throw ProductNotFoundException, etc.)
- [ ] Pagination and sorting functioning
- [ ] Source code is clean, well-commented, follows naming conventions
- [ ] README.md updated with working flow (✓ Done)
- [ ] Documentation folder with diagrams created (✓ Done)
- [ ] Application accessible at http://localhost:8080

---

## 📞 Notes & References

### Configuration
The project requires environment variables (or can be set in `application.properties`):
- `PRODUCT_SERVICE_LOCAL_DB_URL` - MySQL connection URL
- `PRODUCT_SERVICE_LOCAL_DB_USERNAME` - Database user
- `PRODUCT_SERVICE_LOCAL_DB_PASSWORD` - Database password

### Key Files by Functionality

| Functionality | Files |
|---------------|-------|
| HTTP Endpoints | `ProductController.java`, `CategoryController.java` |
| Business Logic | `SelfProductService.java`, `SelfCategoryService.java` |
| Database Access | `ProductRepository.java`, `CategoryRepository.java` |
| Data Models | `Product.java`, `Category.java`, `BaseModel.java` |
| Error Handling | `ProductNotFoundException.java`, `CategoryNotFoundException.java` |
| Configuration | `application.properties`, `configurations/` |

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
./mvnw test -Dtest=ProductServiceApplicationTests  # Run specific test

# Database
# Migrations auto-run on startup (Flyway)
# Check: src/main/resources/db/migration/

# View Logs
# Logs output to console during mvnw spring-boot:run
# Check application.properties for logging config

# Access the API
# Browser: http://localhost:8080/products?pageNumber=0&pageSize=10
# Postman/cURL: See docs/API_DOCUMENTATION.md for examples
```

---

**Good luck with your semester submission! 🎓**

*Last Updated: May 16, 2026*
