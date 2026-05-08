# BookNest Backend Docker Setup

This backend is now container-ready for local orchestration and deployment.

## 1. Local run (build from source)

1. Copy `.env.example` to `.env` and set real credentials.
2. Run:

```powershell
docker compose up --build -d
```

3. Check running containers:

```powershell
docker compose ps
```

4. Key URLs:
- Gateway: `http://localhost:8080`
- Eureka: `http://localhost:8761`

## 2. Stop local stack

```powershell
docker compose down
```

To remove database volume too:

```powershell
docker compose down -v
```

## 3. Deploy mode (prebuilt images)

`docker-compose.deploy.yml` is for server deployment using images from a registry.

1. Set these env values on server:
- `DOCKER_REGISTRY`
- `IMAGE_TAG`
- `DB_USERNAME`
- `DB_PASSWORD`
- `MYSQL_ROOT_PASSWORD`
- `JWT_SECRET`
- Optional OAuth/mail settings

2. Pull and run:

```powershell
docker compose -f docker-compose.deploy.yml pull
docker compose -f docker-compose.deploy.yml up -d
```

## Notes
- Service discovery uses Eureka at `eureka-server:8761` in Docker network.
- Each microservice DB URL now uses env variables (`DB_HOST`, `DB_PORT`, `DB_USERNAME`, `DB_PASSWORD`).
- Gateway routes and microservice names are aligned (`cart-service`, `order-service`, `wallet-service`, `review-service`, `notification-service`, `wishlist-service`).
- MySQL is intentionally not exposed to a host port in compose (avoids local port conflicts and is safer for deployment).
- If a host port is already in use, override `*_EXPOSE_PORT` values in `.env` (for example `EUREKA_EXPOSE_PORT=18761`).
