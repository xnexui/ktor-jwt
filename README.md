# Ktor JWT Task Manager API

Backend на `Ktor` с:

- `JWT` аутентификацией
- `BCrypt` хешированием паролей
- `Exposed ORM`
- `HikariCP`
- реальной базой данных `H2` или `PostgreSQL`
- сервисным слоем поверх репозиториев
- `CORS`, `CallLogging`, `StatusPages`
- unit и integration тестами
- coverage через `Kover`

## Stack

- Kotlin 1.9.24
- Ktor 2.3.12
- Exposed 0.53.0
- HikariCP 5.1.0
- H2 / PostgreSQL
- BCrypt
- JUnit 5
- Kover

## Main Features

- `POST /api/auth/register` для регистрации пользователя
- `POST /api/auth/login` для логина и выдачи JWT
- `GET /api/auth/me` как защищённый endpoint для получения текущего пользователя
- CRUD для `categories`
- CRUD для `tasks`
- связанные endpoints:
  - `GET /api/categories/{id}/tasks`
  - `GET /api/tasks?categoryId=1`
- минимум 3 защищённых endpoint через `authenticate`

## Project Structure

```text
src/
├── main/
│   ├── kotlin/com/example/
│   │   ├── database/
│   │   ├── models/
│   │   ├── plugins/
│   │   ├── repository/
│   │   ├── routes/
│   │   ├── security/
│   │   ├── service/
│   │   └── validation/
│   └── resources/
└── test/
    └── kotlin/com/example/
        └── support/
```

## Environment Variables

Пример находится в [.env.example](./.env.example).

Основные переменные:

- `DB_DRIVER`
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `DB_POOL_SIZE`
- `JWT_SECRET`
- `JWT_ISSUER`
- `JWT_AUDIENCE`
- `JWT_REALM`
- `JWT_EXPIRES_IN_SECONDS`

## Run

```powershell
.\gradlew.bat run
```

По умолчанию сервер стартует на:

- `http://localhost:8080`

## Tests

Запуск тестов:

```powershell
.\gradlew.bat test
```

Проверка coverage threshold:

```powershell
.\gradlew.bat koverVerify
```

HTML coverage report:

- `build/reports/kover/html/index.html`

## Auth Flow

1. Зарегистрировать пользователя через `POST /api/auth/register`
2. Взять `token` из ответа
3. Передавать заголовок:

```text
Authorization: Bearer <token>
```

4. Использовать защищённые endpoints

## Notes

- для локальной persistent базы по умолчанию используется file-based `H2`
- для тестов используется `H2 in-memory`
- схема создаётся автоматически через `SchemaUtils.create(...)`
- стартовые категории и задачи seed’ятся при первом запуске
