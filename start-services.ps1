# Start All Microservices
# This script starts all services in separate windows

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting E-Commerce Microservices" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$projectRoot = $PSScriptRoot

# Check if Maven is available
try {
    $mvnVersion = mvn -version
    Write-Host "Maven detected" -ForegroundColor Green
} catch {
    Write-Host "Maven not found! Please install Maven and add it to PATH." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Starting services in order..." -ForegroundColor Yellow
Write-Host ""

# Start Eureka Server
Write-Host "1. Starting Eureka Server (Port 8761)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$projectRoot\eureka-server'; Write-Host 'Starting Eureka Server...' -ForegroundColor Green; mvn spring-boot:run"
Start-Sleep -Seconds 5

# Start API Gateway
Write-Host "2. Starting API Gateway (Port 8080)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$projectRoot\api-gateway'; Write-Host 'Starting API Gateway...' -ForegroundColor Green; mvn spring-boot:run"
Start-Sleep -Seconds 3

# Start Product Catalog Service
Write-Host "3. Starting Product Catalog Service (Port 8081)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$projectRoot\product-catalog-service'; Write-Host 'Starting Product Catalog Service...' -ForegroundColor Green; mvn spring-boot:run"
Start-Sleep -Seconds 2

# Start Cart Service
Write-Host "4. Starting Cart Service (Port 8082)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$projectRoot\cart-service'; Write-Host 'Starting Cart Service...' -ForegroundColor Green; mvn spring-boot:run"
Start-Sleep -Seconds 2

# Start Order Service
Write-Host "5. Starting Order Service (Port 8083)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$projectRoot\order-service'; Write-Host 'Starting Order Service...' -ForegroundColor Green; mvn spring-boot:run"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "All services are starting..." -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Service URLs:" -ForegroundColor Cyan
Write-Host "  - Eureka Dashboard: http://localhost:8761" -ForegroundColor White
Write-Host "  - API Gateway: http://localhost:8080" -ForegroundColor White
Write-Host "  - Product Catalog: http://localhost:8081/swagger-ui.html" -ForegroundColor White
Write-Host "  - Cart Service: http://localhost:8082/swagger-ui.html" -ForegroundColor White
Write-Host "  - Order Service: http://localhost:8083/swagger-ui.html" -ForegroundColor White
Write-Host ""
Write-Host "Note: Please wait 30-60 seconds for all services to start completely." -ForegroundColor Yellow
Write-Host "Check each window for startup progress." -ForegroundColor Yellow
Write-Host ""
Write-Host "To stop services: Close each PowerShell window or press Ctrl+C in each." -ForegroundColor Yellow
Write-Host ""
