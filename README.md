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
BarHop/
├── backend/                    # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/barhop/
│   │   │   │   ├── backend/
│   │   │   │   │   ├── auth/           # authentication, JWT, login/register
│   │   │   │   │   ├── bar/            # bar domain, API, DTOs
│   │   │   │   │   ├── event/          # event domain, API, DTOs
│   │   │   │   │   ├── participation/  # event participation logic
│   │   │   │   │   └── user/           # users, profiles, roles
│   │   │   │   ├── common/             # shared controllers/utilities
│   │   │   │   └── config/             # security and OpenAPI config
│   │   │   └── resources/              # application config and migrations
│   │   └── test/                       # backend tests
│   ├── Dockerfile
│   ├── mvnw
│   └── pom.xml
├── frontend/                   # React + TypeScript frontend
│   ├── src/
│   │   ├── api/                # API client configuration
│   │   ├── auth/               # frontend auth context
│   │   ├── components/         # reusable UI components
│   │   ├── pages/              # application pages/routes
│   │   ├── types/              # shared TypeScript types
│   │   ├── utils/              # frontend utility functions
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── Dockerfile
│   ├── package.json
│   └── vite.config.ts
├── docs/
│   └── git-workflow.md
├── docker-compose.yml          # local full-stack runtime
├── README.md
└── .env.example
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