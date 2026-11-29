# Домашнее задание №4

## Реализация приложения User-Service с помощью Spring. Разработка API для User-Service


## Стек технологий
* **Java 21**
* **Spring Boot 3.5**
* **PostgreSQL**
* **Maven**
* **JUnit 5**, **Mockito**, **MockMvc**


## REST API

Базовый URL: `http://localhost:8080/api/v1/users`

### Сводная таблица эндпоинтов

| HTTP Метод | URL | Описание | Успешный статус | Возможные ошибки |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/users` | Создать нового пользователя | `201 Created` | `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/users` | Получить список всех пользователей | `200 OK` | — |
| `GET` | `/api/v1/users/{id}` | Получить пользователя по ID | `200 OK` | `404 Not Found` |
| `GET` | `/api/v1/users/by-email?email=...` | Найти пользователя по email | `200 OK` | `404 Not Found` |
| `GET` | `/api/v1/users/search?name=...&age=...` | Найти пользователей по имени и возрасту | `200 OK` | — |
| `PUT` | `/api/v1/users/{id}` | Обновить данные пользователя по ID | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/v1/users/{id}` | Удалить пользователя по ID | `204 No Content` | `404 Not Found` |


### Примеры запросов и ответов

#### 1. Создание пользователя (`POST /api/v1/users`)


#### 2. Получение пользователя по ID (`GET /api/v1/users/1`)


#### 3. Поиск по email (`GET /api/v1/users/by-email?email=dmitry99@gmail.com`)


#### 4. Поиск по фильтру (`GET /api/v1/users/search?name=alex&age=28`)


#### 5. Обновление пользователя (`PUT /api/v1/users/14`)


#### 6. Удаление пользователя (`DELETE /api/v1/users/16`)

