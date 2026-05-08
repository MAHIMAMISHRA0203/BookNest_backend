# BookNest Backend

BookNest Backend is a Spring Boot microservices project for an online bookstore.

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Cloud Gateway + Eureka
- MySQL
- RabbitMQ
- Redis
- Docker + Docker Compose

## Services
- `api-gateway` (Port `8080`) - single entry point for frontend
- `eureka-server` (Port `8761`) - service discovery
- `auth-service` (Port `8081`) - auth, profile, GitHub OAuth
- `book-service` (Port `8082`) - catalog, search, genre, stock
- `cart-service` (Port `8083`) - cart operations
- `order-service` (Port `8084`) - place orders, Stripe intent, order state
- `wallet-service` (Port `8085`) - wallet creation, top-up, debit
- `review-service` (Port `8086`) - ratings/reviews
- `notification-service` (Port `8087`) - order notifications via RabbitMQ
- `wishlist-service` (Port `8088`) - wishlist operations

Infra containers:
- `mysql`
- `rabbitmq` (management UI at `15672`)
- `redis`

## Repository Structure
- `BookNestApiGateway/BookNestApiGateway`
- `BookNestAuthService/BookNestAuthService`
- `book-service/book-service`
- `cart/cart`
- `order/order`
- `wallet/wallet`
- `review/review`
- `notificaation/notification`
- `wishlist/wishlist`
- `eurekaserver/eureka-server`

## Prerequisites
- Docker Desktop (running)
- Docker Compose
- Git

## Environment Setup
1. Copy env template:
```powershell
Copy-Item .env.example .env
```
2. Update values in `.env` for:
- DB credentials
- `JWT_SECRET`
- GitHub OAuth keys
- Stripe keys
- Mail credentials

## Run Locally (Recommended)
Start everything:
```powershell
docker compose up -d --build
```

Check status:
```powershell
docker ps
```

Stop:
```powershell
docker compose down
```

Stop + remove volumes:
```powershell
docker compose down -v
```

## Local URLs
- Gateway: `http://localhost:8080`
- Eureka: `http://localhost:8761`
- RabbitMQ UI: `http://localhost:15672`

Example routed APIs through gateway:
- `http://localhost:8080/api/v1/auth/...`
- `http://localhost:8080/api/v1/books/...`
- `http://localhost:8080/api/v1/orders/...`
- `http://localhost:8080/api/v1/wallet/...`

## Troubleshooting
### 1) Docker API errors (`_ping`, `500`, `frontend grpc server closed unexpectedly`)
Try reset:
```powershell
Get-Process -Name "Docker Desktop","com.docker.backend" -ErrorAction SilentlyContinue | Stop-Process -Force
wsl --shutdown
Start-Process "C:\Program Files\Docker\Docker\Docker Desktop.exe"
Start-Sleep -Seconds 20
```
Then rebuild:
```powershell
docker compose up -d --build
```

### 2) Notification service not consuming order events
If you see message conversion/class errors, rebuild both services:
```powershell
docker compose up -d --build order-service notification-service
```

### 3) GitHub OAuth shows `users.noreply.github.com`
This is expected when GitHub email privacy is enabled.

## Deployment (Render + Vercel)
- Deploy each backend service separately on Render (Docker web service per microservice).
- Deploy frontend on Vercel.
- Set `FRONTEND_ORIGIN` in gateway to your Vercel domain.
- Replace local hosts (`mysql`, `rabbitmq`, `redis`, `eureka-server`) with cloud hostnames in env vars.

## Notes
- Keep production secrets only in environment variables.
- Consider restricting or profile-guarding direct wallet top-up flows for production.
