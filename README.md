# Quizzard

Клиент-серверное приложение для создания тестов и прохождения по приглашениям.

## Требования

- JDK 25
- Node.js 20+
- Docker

## Запуск

### 1. База данных

```bash
docker compose up -d
```

PostgreSQL: `localhost:5435`, БД `quizzard`, пользователь/пароль `postgres`/`postgres`.

### 2. Backend

```bash
cd backend/quizzard-backend
./gradlew bootRun
```

API: http://localhost:8080

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

UI: http://localhost:5173

## Тесты backend

```bash
cd backend/quizzard-backend
./gradlew test
```
