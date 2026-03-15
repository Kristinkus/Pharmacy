### Pharmacy — веб‑сервис поиска лекарств, сравнения цен и бронирования

**Архитектура:** модульный монолит  
**Backend:** Java 21, Spring Boot 3.2 (REST API)  
**Frontend:** React 18 (SPA, Vite)  
**БД:** MySQL 8, JPA/Hibernate, 8+ связанных таблиц  
**Кэш:** Redis (Spring Cache)  

---

### 1. Структура проектов

- `backend` (текущая Maven‑структура, каталог корня проекта)
  - `src/main/java/com/pharmacy`
    - `domain` — доменные модели (`Medicine`, `Pharmacy`, `PharmacyInventoryItem`, `Reservation`, `UserAccount`, `UserRole` и др.)
    - `domain/repository` — Spring Data JPA‑репозитории
    - `application` — сервисы/юзкейсы (`OfferService`, `ReservationService`, `AuthService` и др.)
    - `api/controller` — REST‑контроллеры (`MedicineController`, `OfferController`, `ReservationController`, `AuthController`, `UtilityController`)
    - `api/dto` — DTO‑объекты на базе `record` и классов
    - `infrastructure/security` — JWT‑логика и Spring Security
    - `infrastructure/cache` — конфигурация Redis‑кэша
    - `infrastructure/validation` — кастомная аннотация `@LogExecution` + AOP‑аспект
    - `integration` — внешние REST‑клиенты (погода, курсы валют)
- `frontend`
  - React 18 SPA (Vite), обращается к backend по HTTP/JSON.

---

### 2. Запуск backend

**Предварительные требования:**
- Java 21
- MySQL 8 (создать БД `pharmacy`)
- (по желанию) Redis на `localhost:6379`

**Настройки БД:** `src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pharmacy?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

**JWT и кэш:**

```properties
app.security.jwt.secret=ChangeThisSecretInRealProject_ChangeThisSecretInRealProject
app.security.jwt.access-ttl-seconds=3600

spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.cache.type=redis
```

**Сборка и запуск (из корня проекта):**

- Через IDE: запустить класс `com.pharmacy.PharmacyApplication`.
- Через консоль (если установлен Maven):
  - `mvn -DskipTests package`
  - `java -jar target/*.jar`

Приложение поднимается на `http://localhost:8080`.

**Docker (только backend):**

```bash
docker build -t pharmacy-backend .
docker run --rm -p 8080:8080 --env-file .env pharmacy-backend
```

(Переменные подключения к БД можно пробросить через `SPRING_DATASOURCE_URL` и т.п.)

---

### 3. Запуск фронтенда (React SPA)

Перейти в каталог `frontend`:

```bash
cd frontend
npm install
npm run dev
```

По умолчанию SPA работает на `http://localhost:5173` и обращается к API по адресу `http://localhost:8080`.  
Можно переопределить через `.env`:

```bash
VITE_API_BASE=http://localhost:8080
```

---

### 4. Основные REST‑эндпоинты

**Поиск лекарств и CRUD (админ):**

- `GET /api/v1/medicines?query=&page=&size=&sort=` — поиск по имени/междунар. названию (пагинация + сортировка).
- `GET /api/v1/medicines/{id}` — детальная информация.
- `POST /api/v1/medicines` — создать лекарство (для администратора).
- `PUT /api/v1/medicines/{id}` — обновить лекарство.
- `DELETE /api/v1/medicines/{id}` — удалить лекарство.

**Сравнение цен / предложения:**

- `GET /api/v1/offers?medicineId=&city=&page=&size=&sort=`  
  Возвращает список предложений по конкретному лекарству в аптеках города (цены, остаток).

**Бронирование:**

- `POST /api/v1/reservations`  
  Тело: `{"inventoryItemId":1,"quantity":2,"customerEmail":"user@example.com"}`  
  Создаёт бронь и при необходимости автоматически создаёт пользователя.
- `GET /api/v1/reservations/{id}` — статус конкретной брони.
- `POST /api/v1/reservations/{id}/cancel` — отмена брони.
- `GET /api/v1/reservations?email=user@example.com` — список броней по email (для пользователя).

**Аутентификация и JWT (access + refresh):**

- `POST /api/v1/auth/register` — регистрация (email, пароль, ФИО).
- `POST /api/v1/auth/login` — логин, возвращает:

```json
{
  "accessToken": "jwt-access",
  "refreshToken": "jwt-refresh"
}
```

- `POST /api/v1/auth/refresh` — принимает `refreshToken` в теле запроса (строкой) и возвращает новый `accessToken` + новый `refreshToken`.

**Интеграции с внешними API:**

- `GET /api/v1/utils/weather?lat=&lon=` — погода по координатам (Open‑Meteo API).
- `GET /api/v1/utils/rate?base=&target=` — курс валют (exchangerate.host).

**Мониторинг и метрики:**

- `GET /actuator/health` — состояние приложения.
- `GET /actuator/metrics` (при включении метрик) — базовые метрики.

---

### 5. Пользовательские сценарии (use cases)

Фактически реализованы 15+ high‑level use cases:

1. **Поиск лекарств** по названию/международному названию с пагинацией и сортировкой (backend + React UI).
2. **Просмотр детальной информации о лекарстве** (`GET /medicines/{id}`).
3. **Поиск предложений по лекарству** в аптеках конкретного города с сортировкой по цене.
4. **Фильтрация предложений по городу** (query‑параметр `city`).
5. **Создание брони** на конкретное лекарство/аптеку с проверкой остатка.
6. **Автоматическое создание учётной записи** пользователя по email при первой брони.
7. **Просмотр статуса конкретной брони** по `id`.
8. **Отмена брони**.
9. **Регистрация пользователя** с email/паролем и хешированием пароля (BCrypt).
10. **Логин и получение JWT access + refresh токенов**.
11. **Обновление access‑токена по refresh‑токену**.
12. **Логирование времени выполнения важнейших операций** через `@LogExecution` + AOP.
13. **Кэширование результатов поиска предложений** в Redis.
14. **Интеграция с внешним погодным API** (погодные условия по координатам аптек).
15. **Интеграция с внешним API курсов валют** (сравнение/пересчёт цен).
16. **CRUD-операции по справочнику лекарств (админ‑операции)**.
17. **Просмотр списка броней пользователя по email** (UI «Мои брони» на фронтенде).

---

### 6. Динамика на фронтенде

Интерфейс React SPA (`frontend/src/ui/App.jsx`) реализует следующие шаги:

1. **Поиск лекарства** по строке запроса и городу.
2. **Просмотр списка лекарств** и переход к сравнению цен в аптеках.
3. **Просмотр предложений** по выбранному лекарству (аптека, адрес, цена, остаток).
4. **Создание брони** на выбранное предложение по email и количеству.
5. **Просмотр своих броней** по email (секция «Мои брони»).
6. **Админ‑операции по лекарствам** могут выполняться через вызовы `POST/PUT/DELETE /api/v1/medicines` (готово на backend, UI может быть расширен).

---

### 7. Соответствие ключевым требованиям

- **Архитектура:** модульный монолит, разделение на backend (Spring Boot REST) и frontend (React SPA).
- **Язык и платформа:** Java 21, Spring Boot 3.2, Spring Web, Spring Data JPA, Spring Security, Spring Validation.
- **ООП и язык:**
  - Используются `record`‑типы для DTO (`ReservationDto`, `CreateReservationRequest`, `OfferDto`, `AuthDtos.*`).
  - Используется `Optional` (например, в `WeatherClient`, `CurrencyRateClient`, репозиториях).
  - Лямбда‑выражения и Stream API (`ReservationService.getByUserEmail` и др.).
  - Пользовательская аннотация `@LogExecution` и AOP‑аспект (`LogExecutionAspect`) демонстрируют работу с Reflection API.
- **Паттерны проектирования:**
  - **Builder** — доменные сущности (`Medicine`, `Pharmacy`, `Reservation`, `UserAccount` и др.) с Lombok `@Builder`.
  - **Strategy/Facade (по смыслу)** — сервисы `WeatherClient` и `CurrencyRateClient` инкапсулируют доступ к внешним API (фасад над сторонними сервисами).
  - **Decorator/Аспект** — `LogExecutionAspect` добавляет к методам кросс‑срезочную функциональность логирования без изменения их кода.
- **Безопасность:**
  - JWT‑аутентификация с access и refresh токенами (`JwtService`, `AuthService`, `AuthController`).
  - Хеширование паролей через `BCryptPasswordEncoder`.
  - Готовность к RBAC и URL/method‑based authorisation (`@EnableMethodSecurity`, сущность `UserRole`, связи `user_roles`).
- **Интеграции:**
  - Два внешних REST API:
    - Погода (Open‑Meteo).
    - Курсы валют (exchangerate.host).
  - Под OAuth2/OpenID (Google/GitHub и т.п.) проект подготовлен через Spring Security; для включения потребуется добавить зависимости `spring-boot-starter-oauth2-client` и заполнить параметры клиента в `application.properties`.
- **Кэширование:** Redis‑кэш для эндпоинта предложений (`@Cacheable` в `OfferService`).
- **Мониторинг и логирование:** Actuator + точечное структурированное логирование через `@LogExecution`.

---

### 8. План дальнейшего развития

- Расширение RBAC (роли USER/ADMIN) и ограничение админ‑эндпоинтов через `@PreAuthorize`.
- Полная интеграция OAuth2‑провайдера (например, Google или GitHub) для social‑login.
- Вынесение frontend в отдельный репозиторий и настройка Docker Compose (MySQL, Redis, backend, frontend).
- Добавление интеграционных тестов (JUnit 5, Mockito, Testcontainers).
- Настройка CI/CD (GitHub Actions) и статического анализа (Checkstyle уже подключён, можно добавить SonarQube/SpotBugs).

## Веб‑сервис для поиска лекарств с модулем сравнения цен и бронирования

Веб‑приложение, позволяющее пользователям:

- **искать лекарства** по названию, действующему веществу, производителю;
- **сравнивать цены** и наличие в аптеках города;
- **бронировать** выбранное лекарство в конкретной аптеке на ограниченное время;
- **просматривать на карте** ближайшие аптеки, фильтровать по режиму работы и услугам;
- работать с **личным кабинетом** (история бронирований, избранные аптеки/лекарства).

Приложение реализовано как два независимых проекта (Backend + Frontend), взаимодействующих по HTTP/HTTPS в формате JSON.

---

## Архитектура

- **Тип архитектуры**: модульный монолит на Backend с элементами Clean/Hexagonal Architecture (слои: `domain`, `application`, `infrastructure`, `api`).
- **Взаимодействие**: RESTful API (JSON), уровнь Richardson Maturity Model 2+.
- **Версионирование API**: префикс в URI (например, `/api/v1/...`).
- **Отдельные проекты**:
  - **Backend** – Spring Boot REST API (Java 17+ / 21 LTS).
  - **Frontend** – SPA на React 18+ (TypeScript) или MPA на шаблонизаторе (например, Thymeleaf).
- **Коммуникация**: HTTP/HTTPS, методы **GET/POST/PUT/DELETE** (и **PATCH**, по возможности).
- **Пагинация, фильтрация, сортировка**:
  - backend – `Pageable`/`Slice` (Spring Data);
  - frontend – обработка параметров `page`, `size`, `sort`, фильтров через query‑параметры.

---

## Технологический стек

### Backend

- **Язык**: Java 17+ (ориентир на Java 21 LTS).
- **Фреймворк**: Spring Boot 3+ (Web, Data, Security, Validation).
- **Доступ к данным**: Spring Data JPA / Spring Data JDBC + `JdbcTemplate` для оптимизированных SQL‑запросов.
- **База данных (основная)**: **MySQL 8+** (реляционная БД, минимум 8 связанных таблиц в 3НФ).
- **Кэширование**: Redis (кэш цен, наличия, справочников).
- **Безопасность**: Spring Security + JWT (access/refresh tokens, RBAC).
- **Документация API**: SpringDoc OpenAPI 3 (Swagger UI).
- **Миграции БД**: Liquibase или Flyway.
- **Логирование и мониторинг**: SLF4J + Logback/Log4j2, Spring Boot Actuator, (опционально Micrometer + Prometheus/Grafana).
- **Паттерны проектирования** (помимо Repository/Unit of Work):
  - **Builder** (создание сложных DTO/запросов к БД);
  - **Strategy** (разные стратегии поиска и сортировки лекарств/аптек);
  - **Factory / Factory Method** (создание доменных объектов и адаптеров интеграций);
  - (опционально) **Facade** для объединения внешних интеграций.
- **Принципы**: SOLID, DRY, KISS, YAGNI.
- **ООП и современный Java‑подход**:
  - собственные **generics**;
  - **абстрактные классы** и **интерфейсы** (domain‑слой, порты);
  - **лямбда‑выражения**, **Stream API**;
  - **record** для DTO/Value Objects;
  - **Optional** для потенциально отсутствующих значений;
  - **custom exceptions** (наследование от `RuntimeException`/`Exception`);
  - **собственные аннотации** и использование Reflection API для валидации/логирования.

### Frontend

Вариант A (рекомендуемый):

- **React 18+** + **TypeScript** + **Vite**;
- управление состоянием: **Redux Toolkit** или **Zustand**;
- маршрутизация: React Router;
- работа с API: Axios/TanStack Query;
- валидация форм: React Hook Form + Zod;
- стилизация: Tailwind CSS / Material UI.

Вариант B:

- MPA с серверным рендерингом (Thymeleaf/другой шаблонизатор) + динамика через JavaScript (HTMX/Alpine.js и т.п.).

### DevOps и инфраструктура

- Сборка: Maven (используется `mvnw` / `mvnw.cmd`).
- Контейнеризация: Docker (образ backend), рекомендуется Docker Compose для поднятия связки **Backend + DB + Redis + Frontend**.
- CI/CD (опционально): GitHub Actions / GitLab CI.

---

## Структура репозитория (план)

- `backend/` – Spring Boot REST API (текущий проект или будет перенесён в эту папку);
  - `src/main/java/...` – доменная логика, сервисы, контроллеры, репозитории;
  - `src/main/resources` – конфигурация (`application.yml/properties`, Liquibase/Flyway миграции);
  - `src/test/java/...` – unit‑ и integration‑тесты.
- `frontend/` – React SPA или MPA‑фронтенд;
  - `src/` – компоненты, роутинг, состояние;
  - `public/` – статика.
- `docker/` – Dockerfile, docker‑compose.yml, скрипты деплоя (по мере реализации).

На текущем этапе в репозитории уже есть базовый Spring Boot‑проект (`Pharmacy`), который будет доработан под описанные требования.

---

## Быстрый старт (Backend)

Требования:

- Java 17+;
- (опционально) Maven, но можно использовать wrapper.

### Локальный запуск через Maven Wrapper

Windows (PowerShell):

```bash
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Запуск тестов:

```bash
.\mvnw.cmd test
```

## Быстрый старт (Frontend)

Минимальный тестовый UI лежит в папке `frontend/` (React + Vite, JS).

```bash
cd frontend
npm install
copy .env.example .env
npm run dev
```

По умолчанию фронт ожидает backend по адресу `http://localhost:8080` (настраивается через `VITE_API_BASE`).

### Запуск через Docker (план)

1. Собрать jar:

```bash
.\mvnw.cmd clean package -DskipTests
```

2. Собрать Docker‑образ backend (пример):

```bash
docker build -t pharmacy-backend ./backend
```

3. Запустить через Docker Compose (пример):

```bash
docker compose up -d
```

Фактические имена образов и сервисов будут описаны в `docker-compose.yml`.

---

## Конфигурация

Основные параметры конфигурации задаются в `src/main/resources/application.properties` или `application.yml`:

- настройки подключения к **MySQL**;
- настройки **Redis**;
- параметры **JWT** (секрет, время жизни access/refresh токенов);
- профили (`dev`, `prod`).

### Пример настроек для MySQL

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pharmacy?useSSL=false&serverTimezone=UTC
spring.datasource.username=pharmacy
spring.datasource.password=pharmacy
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Пример настроек Redis

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

---

## Основные пользовательские сценарии (минимум 15 use cases)

Примеры высокоуровневых бизнес‑сценариев:

1. **Поиск лекарства** по названию/аналогам и действующему веществу.
2. **Сравнение цен** на выбранное лекарство в аптеках города.
3. **Фильтрация аптек** по расстоянию, режиму работы, наличию услуги бронирования/доставки.
4. **Бронирование лекарства** в выбранной аптеке на ограниченное время.
5. **Управление бронированием**: подтверждение, отмена, продление (при наличии).
6. **Отображение аптек на карте** с использованием внешнего картографического API.
7. **Уведомление пользователя** о изменении статуса бронирования (email/push, опционально).
8. **Управление личным кабинетом пользователя** (регистрация/логин, настройки профиля).
9. **История бронирований** с фильтрацией по статусу и периодам.
10. **Список избранных лекарств** и аптек.
11. **Рекомендации аналогов** (по действующему веществу или цене).
12. **Администрирование справочников** (лекарства, категории, производители) с правами администратора.
13. **Управление аптечными точками** (админ‑панель для владельцев аптек: расписание, адреса, услуги).
14. **Импорт/обновление прайс‑листов аптек** (через файл или внешний API).
15. **Аналитические отчёты** для администраторов (популярность лекарств, спрос по аптекам и районам).

Сценарии CRUD на уровне сущностей считаются частью этих use cases, а не отдельными use cases.

---

## API (REST)

- **Формат данных**: JSON.
- **Методы**: `GET`, `POST`, `PUT`, `DELETE` (желательно `PATCH` для частичных обновлений).
- **Версионирование**: `/api/v1/...`.
- **Пагинация, сортировка, фильтрация**:
  - query‑параметры: `page`, `size`, `sort`, `filterBy...`.
- **Пример группировки endpoint‑ов**:
  - `/api/v1/medicines` – поиск, детали лекарств, аналоги;
  - `/api/v1/pharmacies` – поиск аптек, карта, расписание;
  - `/api/v1/reservations` – управление бронированиями;
  - `/api/v1/auth`, `/api/v1/users` – аутентификация, пользователи;
  - `/api/v1/admin/...` – административные операции.

Документация API (Swagger/OpenAPI) будет доступна по URL вида `/swagger-ui.html` или `/swagger-ui/index.html`.

### Примеры запросов (curl)

> Ниже — минимальный набор запросов для ручного тестирования.  
> Базовый URL: `http://localhost:8080`

#### Поиск лекарств (пагинация + сортировка)

```bash
curl "http://localhost:8080/api/v1/medicines?query=парацетамол&page=0&size=10&sort=name,asc"
```

#### Предложения аптек по лекарству (сравнение цен)

```bash
curl "http://localhost:8080/api/v1/offers?medicineId=1&city=Казань&page=0&size=10&sort=price,asc"
```

#### Создать бронирование

```bash
curl -X POST "http://localhost:8080/api/v1/reservations" ^
  -H "Content-Type: application/json" ^
  -d "{\"inventoryItemId\": 10, \"quantity\": 1, \"customerEmail\": \"test@example.com\"}"
```

#### Отменить бронирование

```bash
curl -X POST "http://localhost:8080/api/v1/reservations/123/cancel"
```

#### Получить бронирование по id

```bash
curl "http://localhost:8080/api/v1/reservations/123"
```

---

## Интеграции с внешними сервисами

Планируется минимум 2 внешних REST API, один из них — с OAuth 2.0 / OpenID Connect:

- **Картографический сервис** (например, Yandex Maps / Google Maps) для отображения аптек на карте.
- **Сервис с OAuth2** (Google, GitHub, VK, Yandex ID) для:
  - авторизации пользователей через внешние аккаунты;
  - получения базовой информации профиля.

Дополнительно (по желанию):

- сервис курсов валют;
- сервис погоды (например, для отображения локальной информации по городу).

---

## Безопасность

- **Spring Security + JWT**:
  - access token + refresh token;
  - хранение токенов на клиенте (HTTP‑only cookie / local storage — по выбранной стратегии).
- **RBAC**:
  - роли `ROLE_USER`, `ROLE_ADMIN`, `ROLE_PHARMACY_OWNER` и др.;
  - аннотации `@PreAuthorize`, `@Secured` для ограничения доступа к методам/URL.
- **Хеширование паролей**:
  - `BCryptPasswordEncoder` через `PasswordEncoder`.

---

## Тестирование

- **Unit‑тесты**: JUnit 5 + Mockito (покрытие ≥ 20–40% бизнес‑логики).
- **Интеграционные тесты**:
  - тестирование REST API (MockMvc / TestRestTemplate);
  - тестирование слоя данных (`@DataJpaTest`, Testcontainers для MySQL).

---

## Логирование и мониторинг

- **Логирование**: SLF4J + Logback/Log4j2 с структурированными логами.
- **Мониторинг**:
  - Spring Boot Actuator (health‑checks, метрики);
  - (опционально) экспорт метрик в Prometheus/Grafana.

Точечное логирование и метрики добавляются в критичных местах (поисковые запросы, операции бронирования, интеграции с внешними API).

---

## Планы по дальнейшей доработке

- Полная реализация всех 15+ high‑level use cases.
- Введение Redis для кэширования справочников и результатов поиска.
- Подключение внешних API (карты, OAuth2‑провайдер).
- Вынесение frontend в отдельный проект/репозиторий.
- Настройка Docker Compose и базового CI/CD.

