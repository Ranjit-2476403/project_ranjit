# Quick Start Guide

## Prerequisites
- JDK 22
- Maven 3.8+
- MySQL 8.x

## Setup Steps

### 1. Start MySQL
Ensure MySQL is running on port 3306 with credentials:
- Username: `root`
- Password: `root`

### 2. Navigate to Project
```bash
cd C:\Ranjit\projects\microservices-ecommerce
```

### 3. Build All Services
```bash
cd C:\Ranjit\projects\microservices-ecommerce
mvn clean install
```

### 4. Start Services (in order)

#### Terminal 1 - Eureka Server
```bash
cd eureka-server
mvn spring-boot:run
```
Wait until http://localhost:8761 is accessible.

#### Terminal 2 - API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```

#### Terminal 3 - Product Catalog Service
```bash
cd product-catalog-service
mvn spring-boot:run
```

#### Terminal 4 - Cart Service
```bash
cd cart-service
mvn spring-boot:run
```

#### Terminal 5 - Order Service
```bash
cd order-service
mvn spring-boot:run
```

### 4. Verify Setup

Check Eureka Dashboard: http://localhost:8761

All services should be registered.

### 5. Access Swagger UI

- Product Catalog: http://localhost:8081/swagger-ui.html
- Cart Service: http://localhost:8082/swagger-ui.html
- Order Service: http://localhost:8083/swagger-ui.html

## Test the Flow

### 1. Create a Product
```bash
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
```

### 2. Add to Cart
```bash
curl -X POST http://localhost:8080/api/cart/user123/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 3. View Cart
```bash
curl http://localhost:8080/api/cart/user123
```

### 4. Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "items": [{"productId": 1, "quantity": 2}],
    "shippingAddress": "123 Main St, City, State 12345",
    "paymentMethod": "CREDIT_CARD"
  }'
```

### 5. View Order
```bash
curl http://localhost:8080/api/orders/user/user123
```

## Stopping Services

Press `Ctrl+C` in each terminal to stop the services.

Stop in reverse order:
1. Order Service
2. Cart Service
3. Product Catalog Service
4. API Gateway
5. Eureka Server
