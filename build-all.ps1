# Build All Microservices
# This script builds all Maven modules

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Building E-Commerce Microservices" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Navigate to project root
$projectRoot = $PSScriptRoot

Write-Host "Building all services..." -ForegroundColor Yellow
Write-Host ""

try {
    # Build all modules
    Set-Location $projectRoot
    mvn clean install -DskipTests

    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Green
        Write-Host "Build completed successfully!" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Green
        Write-Host ""
        Write-Host "Next steps:" -ForegroundColor Cyan
        Write-Host "1. Ensure MySQL is running on port 3306" -ForegroundColor White
        Write-Host "2. Run .\start-services.ps1 to start all services" -ForegroundColor White
        Write-Host ""
    } else {
        Write-Host ""
        Write-Host "Build failed! Please check the error messages above." -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "Error during build: $_" -ForegroundColor Red
    exit 1
}
