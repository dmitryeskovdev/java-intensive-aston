# Микросервисная архитектура на базе Spring Cloud

## Демонстрация работы

---

### 1. Service Discovery (`Eureka Dashboard`)
Регистрация всех активных микросервисов (`API-GATEWAY`, `USER-SERVICE`, `NOTIFICATION-SERVICE`) в реестре Eureka (`http://localhost:8761`):

![Eureka Dashboard](screenshots/EUREKA.png)

---

### 2. API Gateway + HATEOAS
Успешный запрос через единую точку входа (`GET http://localhost:8090/api/v1/users`):

![API Gateway Success](screenshots/POSTMAN_GET_USERS.png)

---

### 3. Circuit Breaker
При остановке `user-service` шлюз размыкает цепь и возвращает контролируемый ответ `503 Service Unavailable` от `FallbackController` вместо ошибки соединения:

![Circuit Breaker Fallback](screenshots/POSTMAN_GET_USERS_OFF_SERVICE.png)

---
