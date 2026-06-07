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


### Google OAuth

Create a local `.env` from the example file and paste your Google OAuth client ID:

```bash
cp .env.example .env
```

When running the backend, expose the same client ID as an environment variable before starting Spring Boot.

macOS / Linux:

```bash
export GOOGLE_CLIENT_ID="your-google-client-id.apps.googleusercontent.com"
```

Windows PowerShell:

```powershell
$env:GOOGLE_CLIENT_ID="your-google-client-id.apps.googleusercontent.com"
```

For the frontend, set the same value in `frontend/.env`:

```env
VITE_GOOGLE_CLIENT_ID=your-google-client-id.apps.googleusercontent.com
```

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