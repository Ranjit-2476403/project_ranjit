# E-Commerce Microservices Platform

A comprehensive microservices-based e-commerce platform built with **Spring Boot 4.0.x**, **Spring Cloud 2025.1.x**, and **Java 22**, following REST API guidelines with MySQL database support.

## 🏗️ Architecture Overview

This project implements a microservices architecture with the following services:

### Core Services

1. **Eureka Server** (Port: 8761)
   - Service discovery and registration
   - Health monitoring of all microservices

2. **API Gateway** (Port: 8080)
   - Single entry point for all client requests
   - Routing and load balancing
   - CORS configuration

3. **Product Catalog Service** (Port: 8081)
   - Product management (CRUD operations)
   - Inventory management
   - Category and stock management
   - MySQL database: `product_catalog_db`

4. **Cart Service** (Port: 8082)
   - Shopping cart management
   - Add/remove items from cart
   - Cart persistence
   - Integrates with Product Catalog Service via Feign Client
   - MySQL database: `cart_db`

5. **Order Service** (Port: 8083)
   - Order creation and fulfillment
   - Order status tracking
   - Payment processing integration
   - Stock reduction and restoration
   - Integrates with Product Catalog Service via Feign Client
   - MySQL database: `order_db`

## 🛠️ Technology Stack

- **Java**: 22
- **Spring Boot**: 4.0.0
- **Spring Cloud**: 2025.1.0
- **Database**: MySQL 8.x
- **ORM**: Spring Data JPA (Hibernate)
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Inter-Service Communication**: OpenFeign
- **API Documentation**: SpringDoc OpenAPI 3 (Swagger)
- **Logging**: SLF4J with Logback
- **Build Tool**: Maven
- **Testing**: JUnit 5

## 📋 Prerequisites

Before running the application, ensure you have:

- **JDK 22** installed
- **Maven 3.8+** installed
- **MySQL 8.x** installed and running
- **Git** for cloning the repository

## 🚀 Getting Started

### 1. Navigate to Project Directory

```bash
cd C:\Ranjit\projects\microservices-ecommerce
```

Or clone from repository if starting fresh:
```bash
git clone <repository-url>
cd microservices-ecommerce
```

### 2. Configure MySQL Database

Update the MySQL credentials in each service's `application.properties` file if needed:

```properties
spring.datasource.username=root
spring.datasource.password=root
```

The databases will be created automatically if they don't exist.

### 3. Build the Project

From the root directory:

```bash
mvn clean install
```

### 4. Start the Services

Start services in the following order:

#### Step 1: Start Eureka Server

```bash
cd eureka-server
mvn spring-boot:run
```

Wait for Eureka to start (check http://localhost:8761)

#### Step 2: Start API Gateway

```bash
cd api-gateway
mvn spring-boot:run
```

#### Step 3: Start Microservices

In separate terminals:

```bash
# Product Catalog Service
cd product-catalog-service
mvn spring-boot:run

# Cart Service
cd cart-service
mvn spring-boot:run

# Order Service
cd order-service
mvn spring-boot:run
```

## 📍 Service Endpoints

### Eureka Dashboard
- **URL**: http://localhost:8761
- **Description**: Service registry dashboard

### API Gateway
- **Base URL**: http://localhost:8080
- **Routes**:
  - `/api/products/**` → Product Catalog Service
  - `/api/cart/**` → Cart Service
  - `/api/orders/**` → Order Service

### Product Catalog Service
- **Direct URL**: http://localhost:8081
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/api-docs

**Endpoints**:
- `POST /api/products` - Create a product
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/sku/{sku}` - Get product by SKU
- `GET /api/products` - Get all products
- `GET /api/products/available` - Get available products
- `GET /api/products/category/{category}` - Get products by category
- `PATCH /api/products/{id}/stock?quantity={qty}` - Update stock
- `DELETE /api/products/{id}` - Delete product

### Cart Service
- **Direct URL**: http://localhost:8082
- **Swagger UI**: http://localhost:8082/swagger-ui.html
- **API Docs**: http://localhost:8082/api-docs

**Endpoints**:
- `GET /api/cart/{userId}` - Get user cart
- `POST /api/cart/{userId}/items` - Add item to cart
- `PATCH /api/cart/{userId}/items/{itemId}?quantity={qty}` - Update item quantity
- `DELETE /api/cart/{userId}/items/{itemId}` - Remove item from cart
- `DELETE /api/cart/{userId}` - Clear cart

### Order Service
- **Direct URL**: http://localhost:8083
- **Swagger UI**: http://localhost:8083/swagger-ui.html
- **API Docs**: http://localhost:8083/api-docs

**Endpoints**:
- `POST /api/orders` - Create an order
- `GET /api/orders/{id}` - Get order by ID
- `GET /api/orders/order-number/{orderNumber}` - Get order by number
- `GET /api/orders/user/{userId}` - Get user orders
- `PATCH /api/orders/{id}/status?status={status}` - Update order status
- `POST /api/orders/{id}/cancel` - Cancel order

## 🧪 Testing the Application

### Create a Product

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

### Add to Cart

```bash
curl -X POST http://localhost:8080/api/cart/user123/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### Create Order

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
    "shippingAddress": "123 Main St, City, State 12345",
    "paymentMethod": "CREDIT_CARD"
  }'
```

## 📁 Project Structure

```
microservices-ecommerce/
├── pom.xml (Parent POM)
├── eureka-server/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ecommerce/eureka/
│       └── resources/application.properties
├── api-gateway/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ecommerce/gateway/
│       └── resources/application.properties
├── product-catalog-service/
│   ├── pom.xml
│   └── src/main/java/com/ecommerce/product/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── model/
│       ├── dto/
│       └── exception/
├── cart-service/
│   ├── pom.xml
│   └── src/main/java/com/ecommerce/cart/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── model/
│       ├── dto/
│       ├── client/
│       └── exception/
└── order-service/
    ├── pom.xml
    └── src/main/java/com/ecommerce/order/
        ├── controller/
        ├── service/
        ├── repository/
        ├── model/
        ├── dto/
        ├── client/
        └── exception/
```

## 🔑 Key Features

### Java 22 Features
- Records for DTOs
- Pattern matching
- Modern language features

### Spring Boot 4.0.x Features
- Virtual threads support
- Enhanced observability
- Improved performance

### REST API Best Practices
- Proper HTTP methods (GET, POST, PATCH, DELETE)
- Meaningful status codes
- Resource-based URLs
- Request/Response DTOs
- Input validation

### Microservices Patterns
- Service Discovery (Eureka)
- API Gateway
- Inter-service communication (Feign)
- Database per service
- Health checks and monitoring

### Exception Handling
- Global exception handlers
- Custom exceptions
- Meaningful error responses
- Proper logging

### Logging
- SLF4J with Logback
- Structured logging
- Separate log files per service
- Error log segregation

## 📊 Database Schema

Each service has its own MySQL database:

### product_catalog_db
- `products` table with product information

### cart_db
- `carts` table with cart information
- `cart_items` table with cart items

### order_db
- `orders` table with order information
- `order_items` table with order items

## 🔐 Configuration

### Application Properties

Each service has customizable properties:
- Server port
- Database connection
- Eureka configuration
- Logging levels
- Actuator endpoints
- Swagger configuration

## 📝 Logging

Logs are stored in the `logs/` directory of each service:
- `{service-name}.log` - All logs
- Separate error logs configured
- Rolling file policy (30 days retention)

## 🏥 Health Checks

All services expose actuator endpoints:
- `/actuator/health` - Health status
- `/actuator/info` - Service information
- `/actuator/metrics` - Service metrics

## 🔄 Service Communication

Services communicate using:
- **Synchronous**: OpenFeign for REST calls
- **Discovery**: Eureka for service location
- **Load Balancing**: Client-side load balancing via Ribbon

## 🎯 Best Practices Implemented

1. **Code Quality**
   - 4-space indentation
   - Proper naming conventions (PascalCase, camelCase, UPPER_SNAKE_CASE)
   - Single Responsibility Principle
   - DRY (Don't Repeat Yourself)

2. **Documentation**
   - JavaDoc for public APIs
   - Swagger/OpenAPI documentation
   - README files

3. **Error Handling**
   - Global exception handlers
   - Specific exception types
   - Meaningful error messages

4. **Validation**
   - Input validation using Jakarta Validation
   - Business rule validation
   - Early parameter validation

5. **Security**
   - Input validation
   - SQL injection prevention (JPA)
   - Prepared statements

## 🐛 Troubleshooting

### Service Not Registering with Eureka
- Check Eureka server is running
- Verify `eureka.client.service-url.defaultZone` configuration
- Check network connectivity

### Database Connection Issues
- Verify MySQL is running
- Check credentials in `application.properties`
- Ensure database user has proper permissions

### Port Already in Use
- Check if another service is using the port
- Kill the process or change the port in `application.properties`

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Java 22 Documentation](https://docs.oracle.com/en/java/javase/22/)

## 👥 Contributing

1. Follow the coding guidelines in `.github/copilot-instructions.md`
2. Write unit tests for new features
3. Update documentation
4. Follow commit message conventions

## 📄 License

[Your License Here]

## 📧 Contact

[Your Contact Information]

---

**Built with ❤️ using Spring Boot, Spring Cloud, and Java 22**
