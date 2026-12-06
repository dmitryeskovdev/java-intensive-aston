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
| `GET` | `/api/v1/users/{id}` | Получить пользователя по ID | `200 OK` | `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/v1/users/by-email?email=...` | Найти пользователя по email | `200 OK` | `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/v1/users/search?name=...&age=...` | Найти пользователей по имени и возрасту | `200 OK` | `400 Bad Request` |
| `PUT` | `/api/v1/users/{id}` | Обновить данные пользователя по ID | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/v1/users/{id}` | Удалить пользователя по ID | `204 No Content` | `400 Bad Request`, `404 Not Found` |


## Результат работы API:

### 1. Проверка предварительно созданных пользователей (`GET /api/v1/users`)
![Проверка предварительно созданных пользователей](screenshots/GET_USERS_FIRST.png)

### 2. Создание нового пользователя Юлия (`POST /api/v1/users`)
![Создание нового пользователя Юлия](screenshots/POST_USERS_YULIA.png)

### 3. Получение пользователя по ID = 15 (`GET /api/v1/users/1`)
![Получение пользователя по ID = 15](screenshots/GET_USERS_BY_ID.png)

### 4. Поиск по email = alexghost@gmail.com (`GET /api/v1/users/by-email?email=alexghost@gmail.com`)
![Поиск по email = alexghost@gmail.com](screenshots/GET_USERS_BY_EMAIL.png)

### 5. Поиск пользователей по фильтру name = dmitry (`GET /api/v1/users/search?name=dmitry`)
![Поиск пользователей по фильтру name = dmitry](screenshots/GET_USERS_BY_FILTER.png)

### 6. Обновление пользователя Юлия по ID = 18 (`PUT /api/v1/users/18`)
![Обновление пользователя Юлия по ID = 18](screenshots/PUT_USERS_BY_ID.png)

### 7. Удаление пользователя alex по ID = 17 и проверка всех текущих пользователей (`DELETE /api/v1/users/17`)
![Удаление пользователя alex по ID = 17](screenshots/DELETE_USERS_BY_ID.png)


## Проверка логов:
![Проверка логов](screenshots/LOGS.png)


## Проверка тестов:
![Проверка тестов](screenshots/TESTS.png)
