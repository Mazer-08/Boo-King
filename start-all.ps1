# BookMyShow - Start All Services
# Run this script from the bookmyshow directory

$JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot"
$MAVEN_HOME = "$env:USERPROFILE\tools\apache-maven-3.9.13"
$env:PATH = "$JAVA_HOME\bin;$MAVEN_HOME\bin;$env:PATH"
$env:JAVA_HOME = $JAVA_HOME
$env:PGPASSWORD = "root"

$BASE = "C:\Users\sabhy\.gemini\antigravity\scratch\Project\bookmyshow"

Write-Host "===========================" -ForegroundColor Cyan
Write-Host " BookMyShow - Starting All Services" -ForegroundColor Cyan
Write-Host "===========================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Make sure PostgreSQL is running with userdb, moviedb, bookingdb created."
Write-Host ""

function Start-Svc($name) {
    Write-Host "[START] $name ..." -ForegroundColor Green
    Start-Process powershell -ArgumentList "-NoExit", "-Command", `
        "cd '$BASE\$name'; `$env:JAVA_HOME='$JAVA_HOME'; `$env:PATH='$JAVA_HOME\bin;$MAVEN_HOME\bin;'+`$env:PATH; mvn spring-boot:run" `
        -WindowStyle Normal
    Start-Sleep -Seconds 2
}

# Start services in order
Start-Svc "user-service"
Start-Svc "movie-service"
Start-Svc "booking-service"
Start-Svc "notification-service"
Start-Svc "api-gateway"

Write-Host ""
Write-Host "All services starting! Wait ~30 seconds for them to be ready." -ForegroundColor Yellow
Write-Host ""
Write-Host "Service URLs:" -ForegroundColor Cyan
Write-Host "  API Gateway:          http://localhost:8080"
Write-Host "  User Service:         http://localhost:8081"
Write-Host "  Movie Service:        http://localhost:8082"
Write-Host "  Booking Service:      http://localhost:8083"
Write-Host "  Notification Service: http://localhost:8084"
Write-Host ""
Write-Host "Then start the frontend in a new terminal:" -ForegroundColor Cyan
Write-Host "  cd frontend"
Write-Host "  npm run dev"
Write-Host "  Open: http://localhost:5173"
