# Architecture Diagram

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Layer                             │
│                  (Web Browser / Mobile App)                      │
└──────────────────────────────┬──────────────────────────────────┘
                               │ HTTP Requests
                               ↓
┌─────────────────────────────────────────────────────────────────┐
│                      API Gateway (Port 8080)                     │
│  - Request Routing                                               │
│  - Load Balancing                                                │
│  - CORS Configuration                                            │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                               ↓
┌─────────────────────────────────────────────────────────────────┐
│                   Service Discovery (Port 8761)                  │
│                        Eureka Server                             │
│  - Service Registration                                          │
│  - Service Discovery                                             │
│  - Health Monitoring                                             │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                               ↓
        ┌──────────────────────┼──────────────────────┐
        │                      │                      │
        ↓                      ↓                      ↓
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│   Product     │    │     Cart      │    │     Order     │
│   Catalog     │    │    Service    │    │    Service    │
│   Service     │    │  (Port 8082)  │    │  (Port 8083)  │
│ (Port 8081)   │    │               │    │               │
│               │    │               │    │               │
│ - Products    │◄───┤ - Carts       │    │ - Orders      │
│ - Inventory   │    │ - Cart Items  │    │ - Order Items │
│ - Categories  │    │               │◄───┤ - Fulfillment │
│               │    │   Feign       │    │   Feign       │
└───────┬───────┘    └───────┬───────┘    └───────┬───────┘
        │                    │                    │
        ↓                    ↓                    ↓
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│ MySQL DB      │    │ MySQL DB      │    │ MySQL DB      │
│ product_      │    │ cart_db       │    │ order_db      │
│ catalog_db    │    │               │    │               │
└───────────────┘    └───────────────┘    └───────────────┘
```

## Service Communication Flow

### 1. Product Browsing Flow
```
Client → API Gateway → Product Catalog Service → MySQL
         (8080)        (8081)                     (product_catalog_db)
```

### 2. Add to Cart Flow
```
Client → API Gateway → Cart Service → Feign Client → Product Catalog Service
         (8080)        (8082)                        (8081)
                         ↓
                      MySQL (cart_db)
```

### 3. Order Creation Flow
```
Client → API Gateway → Order Service → Feign Client → Product Catalog Service
         (8080)        (8083)                          (8081)
                         ↓                              ↓
                    MySQL (order_db)              (Update Stock)
```

## Inter-Service Communication

```
┌─────────────────────┐
│  Cart Service       │
│                     │
│  Needs Product      │──────Feign Client─────►┌─────────────────────┐
│  Information        │                         │ Product Catalog     │
│                     │◄───────Response─────────│ Service             │
└─────────────────────┘                         └─────────────────────┘


┌─────────────────────┐
│  Order Service      │
│                     │
│  1. Get Product     │──────Feign Client─────►┌─────────────────────┐
│  2. Update Stock    │                         │ Product Catalog     │
│                     │◄───────Response─────────│ Service             │
└─────────────────────┘                         └─────────────────────┘
```

## Database Schema Overview

### product_catalog_db
```
┌─────────────────────────────┐
│         products            │
├─────────────────────────────┤
│ id (PK)                     │
│ sku (UNIQUE)                │
│ name                        │
│ description                 │
│ price                       │
│ stock_quantity              │
│ category                    │
│ brand                       │
│ image_url                   │
│ status (ENUM)               │
│ created_at                  │
│ updated_at                  │
└─────────────────────────────┘
```

### cart_db
```
┌─────────────────────────────┐       ┌─────────────────────────────┐
│          carts              │       │       cart_items            │
├─────────────────────────────┤       ├─────────────────────────────┤
│ id (PK)                     │       │ id (PK)                     │
│ user_id (UNIQUE)            │◄──────│ cart_id (FK)                │
│ total_amount                │       │ product_id                  │
│ status (ENUM)               │       │ product_name                │
│ created_at                  │       │ product_sku                 │
│ updated_at                  │       │ price                       │
└─────────────────────────────┘       │ quantity                    │
                                      │ subtotal                    │
                                      └─────────────────────────────┘
```

### order_db
```
┌─────────────────────────────┐       ┌─────────────────────────────┐
│         orders              │       │      order_items            │
├─────────────────────────────┤       ├─────────────────────────────┤
│ id (PK)                     │       │ id (PK)                     │
│ order_number (UNIQUE)       │◄──────│ order_id (FK)               │
│ user_id                     │       │ product_id                  │
│ subtotal                    │       │ product_name                │
│ tax                         │       │ product_sku                 │
│ shipping_cost               │       │ price                       │
│ total_amount                │       │ quantity                    │
│ status (ENUM)               │       │ subtotal                    │
│ shipping_address            │       └─────────────────────────────┘
│ billing_address             │
│ payment_method              │
│ payment_transaction_id      │
│ created_at                  │
│ updated_at                  │
│ shipped_at                  │
│ delivered_at                │
└─────────────────────────────┘
```

## Package Structure

### Each Microservice Follows:
```
src/main/java/com/ecommerce/{service}/
├── controller/          # REST Controllers
│   └── *Controller.java
├── service/             # Business Logic
│   └── *Service.java
├── repository/          # JPA Repositories
│   └── *Repository.java
├── model/               # Entity Classes
│   └── *.java
├── dto/                 # Data Transfer Objects
│   └── *.java
├── client/              # Feign Clients (if needed)
│   └── *Client.java
├── exception/           # Custom Exceptions
│   ├── *Exception.java
│   └── GlobalExceptionHandler.java
└── Application.java     # Main Application Class
```

## Technology Stack Layers

```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                       │
│  - REST Controllers (@RestController)                        │
│  - Swagger/OpenAPI Documentation                             │
│  - Request/Response DTOs                                     │
│  - Input Validation (@Valid)                                 │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                      Business Layer                          │
│  - Service Classes (@Service)                                │
│  - Business Logic                                            │
│  - Transaction Management (@Transactional)                   │
│  - Exception Handling                                        │
│  - SLF4J Logging                                             │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   Data Access Layer                          │
│  - JPA Repositories (@Repository)                            │
│  - Entity Classes (@Entity)                                  │
│  - Spring Data JPA                                           │
│  - Database Operations                                       │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                     Database Layer                           │
│  - MySQL 8.x                                                 │
│  - Separate Database per Service                             │
│  - Auto DDL (hibernate.ddl-auto=update)                      │
└─────────────────────────────────────────────────────────────┘
```

## Request Flow Example: Create Order

```
1. Client sends POST request to http://localhost:8080/api/orders
                            ↓
2. API Gateway receives request and routes to Order Service
                            ↓
3. Order Service Controller validates request
                            ↓
4. Order Service calls Product Service via Feign Client
   - Validates product availability
   - Checks stock quantities
                            ↓
5. Order Service creates order in order_db
                            ↓
6. Order Service calls Product Service to reduce stock
                            ↓
7. Order Service returns order response
                            ↓
8. API Gateway forwards response to Client
```

## Deployment Ports Summary

| Service | Port | Database |
|---------|------|----------|
| Eureka Server | 8761 | - |
| API Gateway | 8080 | - |
| Product Catalog Service | 8081 | product_catalog_db |
| Cart Service | 8082 | cart_db |
| Order Service | 8083 | order_db |
| MySQL | 3306 | All databases |

## Key Design Patterns

1. **Microservices Architecture**
   - Independent services
   - Database per service
   - API Gateway pattern

2. **Service Discovery**
   - Eureka server for registration
   - Client-side discovery

3. **Circuit Breaker Pattern** (Ready for)
   - Resilience4j integration point
   - Fallback mechanisms

4. **Repository Pattern**
   - Spring Data JPA repositories
   - Abstraction over data access

5. **DTO Pattern**
   - Separate request/response objects
   - Entity to DTO mapping

6. **Builder Pattern**
   - Lombok @Builder
   - Fluent object creation

7. **Dependency Injection**
   - Constructor injection
   - @RequiredArgsConstructor

8. **Exception Handling**
   - Global exception handlers
   - Custom exceptions
