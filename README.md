# Quizzard

Клиент-серверное приложение для создания тестов и прохождения по приглашениям.

## Требования

- JDK 25
- Node.js 20+
- Docker

## Запуск

### Инфраструктура

```bash
docker compose up -d postgres mailhog
```

| Сервис     | Адрес                      | Учётные данные      |
|------------|----------------------------|---------------------|
| PostgreSQL | `localhost:5435`           | `postgres` / `postgres` |
| MailHog UI | http://localhost:8025    | —                   |

### Backend

```bash
cd backend/quizzard-backend
./gradlew bootRun
```

API: http://localhost:8080

### Frontend

```bash
cd frontend
npm install
npm run dev
```

UI: http://localhost:5173

## Docker (backend)

```bash
docker compose up -d --build
```

Запускаются: PostgreSQL, MailHog, backend (`:8080`).  
Frontend — отдельно (`npm run dev`).

## Тесты

```bash
cd backend/quizzard-backend
./gradlew test
```

## Email

SMTP: MailHog (`localhost:1025`).

- Приглашение — при указании `recipientEmail` в `POST /api/quizzes/{id}/invitations`
- Результат — при указании `participantEmail` в `POST /api/public/invitations/{token}/submit`
