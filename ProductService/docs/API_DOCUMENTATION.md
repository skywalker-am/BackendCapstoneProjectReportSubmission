# API Complete Reference

## Base Information

- **Base URL**: `http://localhost:8080`
- **Content-Type**: `application/json`
- **Response Format**: JSON

---

## Product Endpoints

### 1. Create Product
**Endpoint**: `POST /products`

**Request**:
```json
{
  "title": "Wireless Mouse",
  "price": 299.99,
  "category": {
    "id": 1
  }
}
```

**Response** (201 Created):
```json
{
  "id": 5,
  "title": "Wireless Mouse",
  "price": 299.99,
  "category": {
    "id": 1,
    "name": "Accessories",
    "description": "Computer accessories",
    "createdAt": "2024-05-10T12:00:00",
    "updatedAt": "2024-05-10T12:00:00"
  },
  "createdAt": "2024-05-16T10:30:00",
  "updatedAt": "2024-05-16T10:30:00"
}
```

**cURL Example**:
```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Wireless Mouse",
    "price": 299.99,
    "category": {"id": 1}
  }'
```

---

### 2. Get Product by ID
**Endpoint**: `GET /products/{id}`

**Path Parameters**:
- `id` (Long) - Product ID

**Response** (200 OK):
```json
{
  "id": 5,
  "title": "Wireless Mouse",
  "price": 299.99,
  "category": {...},
  "createdAt": "2024-05-16T10:30:00",
  "updatedAt": "2024-05-16T10:30:00"
}
```

**Error** (404 Not Found):
```json
{
  "error": "Product with id 5 not found in DB",
  "id": 5
}
```

**cURL Example**:
```bash
curl -X GET http://localhost:8080/products/5
```

---

### 3. Get All Products (Paginated)
**Endpoint**: `GET /products`

**Query Parameters**:
- `pageNumber` (int) - Zero-based page number (required)
- `pageSize` (int) - Number of items per page (required)

**Response** (200 OK):
```json
{
  "content": [
    {
      "id": 1,
      "title": "Product 1",
      "price": 100.0,
      "category": {...},
      "createdAt": "2024-05-01T00:00:00",
      "updatedAt": "2024-05-01T00:00:00"
    },
    {
      "id": 2,
      "title": "Product 2",
      "price": 200.0,
      "category": {...},
      "createdAt": "2024-05-02T00:00:00",
      "updatedAt": "2024-05-02T00:00:00"
    }
  ],
  "pageable": {...},
  "totalElements": 50,
  "totalPages": 5,
  "last": false,
  "first": true,
  "size": 10,
  "number": 0,
  "numberOfElements": 10
}
```

**cURL Example**:
```bash
# First page with 10 items
curl -X GET "http://localhost:8080/products?pageNumber=0&pageSize=10"

# Second page
curl -X GET "http://localhost:8080/products?pageNumber=1&pageSize=10"
```

---

### 4. Update Product (Partial)
**Endpoint**: `PATCH /products/{id}`

**Request** (send only fields to update):
```json
{
  "title": "Updated Mouse",
  "price": 349.99
}
```

**Response** (200 OK):
```json
{
  "id": 5,
  "title": "Updated Mouse",
  "price": 349.99,
  "category": {...},
  "createdAt": "2024-05-16T10:30:00",
  "updatedAt": "2024-05-16T11:00:00"
}
```

**cURL Example**:
```bash
curl -X PATCH http://localhost:8080/products/5 \
  -H "Content-Type: application/json" \
  -d '{
    "price": 349.99
  }'
```

---

### 5. Replace Product (Full)
**Endpoint**: `PUT /products/{id}`

**Request** (send all required fields):
```json
{
  "id": 5,
  "title": "New Mouse",
  "price": 199.99,
  "category": {
    "id": 2
  }
}
```

**Response** (200 OK):
```json
{
  "id": 5,
  "title": "New Mouse",
  "price": 199.99,
  "category": {
    "id": 2,
    "name": "Electronics",
    "description": "Electronic products",
    "createdAt": "2024-05-10T00:00:00",
    "updatedAt": "2024-05-10T00:00:00"
  },
  "createdAt": "2024-05-16T10:30:00",
  "updatedAt": "2024-05-16T11:00:00"
}
```

**cURL Example**:
```bash
curl -X PUT http://localhost:8080/products/5 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "New Mouse",
    "price": 199.99,
    "category": {"id": 2}
  }'
```

---

### 6. Delete Product
**Endpoint**: `DELETE /products/{id}`

**Response** (204 No Content):
```
(empty body)
```

**cURL Example**:
```bash
curl -X DELETE http://localhost:8080/products/5
```

---

## Category Endpoints

### 1. Create Category
**Endpoint**: `POST /categories`

**Request**:
```json
{
  "name": "Accessories",
  "description": "Computer and electronics accessories"
}
```

**Response** (201 Created):
```json
{
  "id": 1,
  "name": "Accessories",
  "description": "Computer and electronics accessories",
  "createdAt": "2024-05-16T10:00:00",
  "updatedAt": "2024-05-16T10:00:00"
}
```

---

### 2. Get Category by ID
**Endpoint**: `GET /categories/{id}`

**Response** (200 OK):
```json
{
  "id": 1,
  "name": "Accessories",
  "description": "Computer and electronics accessories",
  "createdAt": "2024-05-16T10:00:00",
  "updatedAt": "2024-05-16T10:00:00"
}
```

---

### 3. Get All Categories
**Endpoint**: `GET /categories`

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "name": "Accessories",
    "description": "Computer and electronics accessories",
    "createdAt": "2024-05-16T10:00:00",
    "updatedAt": "2024-05-16T10:00:00"
  },
  {
    "id": 2,
    "name": "Electronics",
    "description": "Electronic devices",
    "createdAt": "2024-05-16T10:05:00",
    "updatedAt": "2024-05-16T10:05:00"
  }
]
```

---

### 4. Update Category (Partial)
**Endpoint**: `PATCH /categories/{id}`

**Request**:
```json
{
  "description": "Updated description"
}
```

**Response** (200 OK): Updated category object

---

### 5. Replace Category (Full)
**Endpoint**: `PUT /categories/{id}`

**Request**:
```json
{
  "name": "New Category Name",
  "description": "New description"
}
```

**Response** (200 OK): Updated category object

---

### 6. Delete Category
**Endpoint**: `DELETE /categories/{id}`

**Response** (204 No Content): Empty body

---

## HTTP Status Codes

| Code | Meaning | Usage |
|------|---------|-------|
| 200 | OK | GET, PUT, PATCH successful |
| 201 | Created | POST successful, resource created |
| 204 | No Content | DELETE successful |
| 400 | Bad Request | Invalid JSON, validation error |
| 404 | Not Found | Resource doesn't exist |
| 500 | Server Error | Unexpected error |

---

## Error Response Format

**BadRequest (400)**:
```json
{
  "error": "Validation failed",
  "details": "Price must be greater than 0"
}
```

**NotFound (404)**:
```json
{
  "error": "Product with id 999 not found in DB",
  "id": 999
}
```

**ServerError (500)**:
```json
{
  "error": "Internal server error",
  "timestamp": "2024-05-16T10:30:00",
  "path": "/products"
}
```

---

## Testing Examples

### PowerShell with Invoke-WebRequest

```powershell
# Create Category
$category = @{
    name = "Accessories"
    description = "Computer accessories"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/categories" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $category

# Create Product
$product = @{
    title = "Wireless Mouse"
    price = 299.99
    category = @{ id = 1 }
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/products" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $product

# Get Product
Invoke-WebRequest -Uri "http://localhost:8080/products/1" -Method GET

# Update Product
$update = @{ price = 249.99 } | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/products/1" `
  -Method PATCH `
  -Headers @{"Content-Type"="application/json"} `
  -Body $update

# Delete Product
Invoke-WebRequest -Uri "http://localhost:8080/products/1" -Method DELETE
```

---

## API Capabilities

✅ RESTful CRUD Operations  
✅ Pagination with sorting  
✅ Error handling with meaningful messages  
✅ Transaction support  
✅ Category-Product relationships  
✅ Cascade operations (delete category → delete products)  
✅ Timestamp tracking (createdAt, updatedAt)  

