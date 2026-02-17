# API Testing Guide

Use these curl commands or import into Postman/Insomnia to test the microservices.

## Base URLs
- API Gateway: http://localhost:8080
- Product Service: http://localhost:8081
- Cart Service: http://localhost:8082
- Order Service: http://localhost:8083

---

## Product Catalog Service

### 1. Create a Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "LAPTOP001",
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop with RTX 4080",
    "price": 1299.99,
    "stockQuantity": 50,
    "category": "Electronics",
    "brand": "TechBrand",
    "status": "ACTIVE"
  }'
```

### 2. Get Product by ID
```bash
curl http://localhost:8080/api/products/1
```

### 3. Get Product by SKU
```bash
curl http://localhost:8080/api/products/sku/LAPTOP001
```

### 4. Get All Products
```bash
curl http://localhost:8080/api/products
```

### 5. Get Available Products
```bash
curl http://localhost:8080/api/products/available
```

### 6. Get Products by Category
```bash
curl http://localhost:8080/api/products/category/Electronics
```

### 7. Update Product Stock
```bash
curl -X PATCH "http://localhost:8080/api/products/1/stock?quantity=100"
```

### 8. Delete Product
```bash
curl -X DELETE http://localhost:8080/api/products/1
```

---

## Cart Service

### 1. Get User Cart
```bash
curl http://localhost:8080/api/cart/user123
```

### 2. Add Item to Cart
```bash
curl -X POST http://localhost:8080/api/cart/user123/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 3. Update Cart Item Quantity
```bash
curl -X PATCH "http://localhost:8080/api/cart/user123/items/1?quantity=5"
```

### 4. Remove Item from Cart
```bash
curl -X DELETE http://localhost:8080/api/cart/user123/items/1
```

### 5. Clear Cart
```bash
curl -X DELETE http://localhost:8080/api/cart/user123
```

---

## Order Service

### 1. Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ],
    "shippingAddress": "123 Main Street, City, State 12345",
    "billingAddress": "123 Main Street, City, State 12345",
    "paymentMethod": "CREDIT_CARD"
  }'
```

### 2. Get Order by ID
```bash
curl http://localhost:8080/api/orders/1
```

### 3. Get Order by Order Number
```bash
curl http://localhost:8080/api/orders/order-number/ORD-ABC12345
```

### 4. Get User Orders
```bash
curl http://localhost:8080/api/orders/user/user123
```

### 5. Update Order Status
```bash
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=CONFIRMED"
```

Available statuses: `PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `REFUNDED`

### 6. Cancel Order
```bash
curl -X POST http://localhost:8080/api/orders/1/cancel
```

---

## Complete E-Commerce Flow Test

### Step 1: Create Products
```bash
# Create Product 1
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "LAPTOP001",
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop",
    "price": 1299.99,
    "stockQuantity": 50,
    "category": "Electronics",
    "brand": "TechBrand",
    "status": "ACTIVE"
  }'

# Create Product 2
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "MOUSE001",
    "name": "Gaming Mouse",
    "description": "RGB gaming mouse",
    "price": 59.99,
    "stockQuantity": 100,
    "category": "Electronics",
    "brand": "TechBrand",
    "status": "ACTIVE"
  }'
```

### Step 2: Add Items to Cart
```bash
# Add Laptop to Cart
curl -X POST http://localhost:8080/api/cart/user123/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 1
  }'

# Add Mouse to Cart
curl -X POST http://localhost:8080/api/cart/user123/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 2,
    "quantity": 2
  }'
```

### Step 3: View Cart
```bash
curl http://localhost:8080/api/cart/user123
```

### Step 4: Create Order from Cart
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "items": [
      {
        "productId": 1,
        "quantity": 1
      },
      {
        "productId": 2,
        "quantity": 2
      }
    ],
    "shippingAddress": "123 Main Street, Apt 4B, New York, NY 10001",
    "billingAddress": "123 Main Street, Apt 4B, New York, NY 10001",
    "paymentMethod": "CREDIT_CARD"
  }'
```

### Step 5: Check Order Status
```bash
curl http://localhost:8080/api/orders/user/user123
```

### Step 6: Update Order Status (Fulfillment)
```bash
# Confirm Order
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=CONFIRMED"

# Mark as Processing
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=PROCESSING"

# Mark as Shipped
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=SHIPPED"

# Mark as Delivered
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=DELIVERED"
```

### Step 7: Verify Stock Reduction
```bash
# Check product stock after order
curl http://localhost:8080/api/products/1
curl http://localhost:8080/api/products/2
```

---

## Testing Error Scenarios

### 1. Insufficient Stock
```bash
curl -X POST http://localhost:8080/api/cart/user123/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 1000
  }'
```

### 2. Product Not Found
```bash
curl http://localhost:8080/api/products/9999
```

### 3. Invalid Order Creation (Empty Items)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "items": [],
    "shippingAddress": "123 Main St",
    "paymentMethod": "CREDIT_CARD"
  }'
```

### 4. Cancel Delivered Order (Should Fail)
```bash
# First deliver an order
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=DELIVERED"

# Then try to cancel it
curl -X POST http://localhost:8080/api/orders/1/cancel
```

---

## Health Checks

### Check Service Health
```bash
# Eureka Server
curl http://localhost:8761/actuator/health

# API Gateway
curl http://localhost:8080/actuator/health

# Product Service
curl http://localhost:8081/actuator/health

# Cart Service
curl http://localhost:8082/actuator/health

# Order Service
curl http://localhost:8083/actuator/health
```

---

## Swagger UI Access

Open these URLs in your browser for interactive API documentation:

- Product Catalog: http://localhost:8081/swagger-ui.html
- Cart Service: http://localhost:8082/swagger-ui.html
- Order Service: http://localhost:8083/swagger-ui.html

---

## Notes

1. Replace `user123` with actual user IDs in your system
2. Replace product IDs with actual IDs returned from creation
3. Replace order numbers with actual order numbers from responses
4. All timestamps are in ISO 8601 format
5. All prices are in BigDecimal format
6. Stock quantities are automatically updated on order creation/cancellation
