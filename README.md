# Учет автомобилей и штрафов

Учебный клиент-серверный проект для дисциплины Web.

## Тема

Разработка веб-приложения для учета транспортных средств и контроля автомобильных штрафов.

## Стек

Backend:
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- PostgreSQL

Frontend:
- Vue 3
- Vite
- Vue Router
- Composition API
- обычный CSS без иконок и внешних UI-библиотек

## Структура

```text
car-fines-webapp
├─ backend
├─ frontend
└─ docker-compose.yml
```

## Быстрый запуск

### 1. Запустить PostgreSQL

```bash
docker compose up -d
```

База данных:

```text
host: localhost
port: 5432
database: car_fines_db
username: postgres
password: postgres
```

### 2. Запустить backend

```bash
cd backend
mvn spring-boot:run
```

Backend запускается на:

```text
http://localhost:8080
```

При старте приложение создает таблицы и заполняет PostgreSQL начальными данными из `backend/src/main/resources/data.sql`.

### 3. Запустить frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend запускается на:

```text
http://localhost:5173
```

## Тестовые пользователи

Администратор:

```text
login: admin
password: admin123
```

Обычный пользователь:

```text
login: user
password: user123
```

Дополнительный пользователь:

```text
login: marina
password: user123
```

## Основные возможности

Обычный пользователь:
- вход и выход из системы;
- просмотр личного кабинета;
- просмотр своих автомобилей;
- просмотр своих штрафов;
- учебная оплата штрафа.

Администратор:
- просмотр общей статистики;
- управление владельцами;
- управление автомобилями;
- управление штрафами;
- просмотр всех данных системы.

## REST API

Основные endpoints:

```text
POST   /api/auth/login
POST   /api/auth/register
GET    /api/auth/me
POST   /api/auth/logout

GET    /api/stats

GET    /api/vehicles
GET    /api/vehicles/{id}
POST   /api/vehicles
PUT    /api/vehicles/{id}
DELETE /api/vehicles/{id}

GET    /api/owners
POST   /api/owners
PUT    /api/owners/{id}
DELETE /api/owners/{id}

GET    /api/fines
GET    /api/fines/{id}
POST   /api/fines
PUT    /api/fines/{id}
PATCH  /api/fines/{id}/pay
DELETE /api/fines/{id}
```

## Примечания

- Визуал сделан простым: без иконок, внешних шаблонов и сложных анимаций.
- Авторизация реализована через серверную сессию и cookie.
- Для разработки настроен CORS с `http://localhost:5173`.
- Для учебной работы используется `ddl-auto: create`, поэтому при каждом старте backend таблицы создаются заново и снова заполняются тестовыми данными.
