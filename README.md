# Notification System Challenge

Full-stack notification system built with:

- **Frontend:** React, TypeScript, Vite, Vitest, React Testing Library
- **Backend:** Java 17, Spring Boot, Spring Web, Spring Data JPA, Flyway, H2

The app lets a user send a message by category. The backend finds subscribed users and dispatches notifications through each user's configured channels: SMS, E-Mail, and Push Notification. Sends are mocked through channel strategy classes, and every dispatch attempt is stored in the notification log.

## Project Structure

```text
.
├── backend/    # Spring Boot API
└── frontend/   # React + TypeScript UI
```

## Prerequisites

Install these before running the project:

- Java 17 or newer
- Maven 3.9 or newer
- Node.js 20 or newer
- npm

You do **not** need to install a database server. The backend uses an in-memory H2 database.

## Database

The backend is configured in `backend/src/main/resources/application.yml` to use:

```text
jdbc:h2:mem:notifydb
```

This means:

- The database is created automatically when the backend starts.
- Flyway applies the schema migrations from `backend/src/main/resources/db/migration`.
- Seed data is inserted automatically.
- Data is lost when the backend process stops.

The H2 console is available while the backend is running:

```text
http://localhost:8080/h2-console
```

Use these values:

```text
JDBC URL: jdbc:h2:mem:notifydb
User: sa
Password: empty
```

## Running the Backend

From the repository root:

```bash
cd backend
mvn spring-boot:run
```

The API runs on:

```text
http://localhost:8080
```

Main endpoints:

```text
POST /api/notifications/send
GET  /api/notifications/logs
```

Example request:

```bash
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Content-Type: application/json" \
  -d "{\"category\":\"Sports\",\"message\":\"Match started!\"}"
```

## Running the Frontend

Open a second terminal and run:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs on:

```text
http://localhost:5173
```

The Vite dev server proxies `/api` requests to the backend at `http://localhost:8080`, so keep the backend running while using the UI.

## Running Backend Tests

From the repository root:

```bash
cd backend
mvn test
```

This runs:

- Unit tests for the notification dispatch service.
- Unit tests for the notification channel strategy registry.
- Repository tests for subscriber lookup and channel loading.
- Integration tests for the notification REST API, validation, and log ordering.

## Running Frontend Tests

From the repository root:

```bash
cd frontend
npm install
npm test
```

This runs Vitest in non-watch mode.

To run tests in watch mode:

```bash
npm run test:watch
```

The frontend tests cover:

- Initial notification log loading.
- Empty message validation.
- Successful notification submission.
- API error rendering.
- API helper behavior for send and log requests.

## Building the Frontend

From `frontend/`:

```bash
npm run build
```

This runs TypeScript checks and creates the production build in `frontend/dist`.

## Typical Local Workflow

Use two terminals:

Terminal 1:

```bash
cd backend
mvn spring-boot:run
```

Terminal 2:

```bash
cd frontend
npm install
npm run dev
```

Then open:

```text
http://localhost:5173
```

## Seed Data

The app starts with these catalog values:

- Categories: Sports, Finance, Movies
- Channels: SMS, E-Mail, Push Notification

Mock users are inserted by Flyway and have different category subscriptions and notification channel preferences.

## Notes

- Notification sending is mocked; the channel classes currently log messages instead of calling third-party SMS, email, or push providers.
- Every dispatch attempt is saved in `notification_logs`.
- Log records are returned newest first.
