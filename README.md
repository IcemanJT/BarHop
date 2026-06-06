# BarHop

BarHop is a web application for discovering bars and events.

Users can:
- view bars on a map,
- browse events in bars,
- join selected events,
- view their joined events.

## Tech stack

- Backend: Java Spring Boot
- Frontend: React + TypeScript
- Database: PostgreSQL
- Map: Leaflet + OpenStreetMap
- Auth: JWT
- Migrations: Flyway
- API docs: Swagger / OpenAPI
- Runtime: Docker Compose

## Project structure

```text
barhop/
  backend/
  frontend/
  docs/
  docker-compose.yml
```

## Running locally

With docker desktop running: 

```bash
docker compose up --build -d 
```
Swagger: http://localhost:8080/swagger-ui/index.html

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```