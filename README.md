# Автосалон «Прайм Моторс»

Информационная система учёта автомобилей, клиентов и сделок купли-продажи.
Учебная практика по профессиональному модулю **ПМ.11 «Разработка, администрирование и защита баз данных»**
(специальность 09.02.07 «Информационные системы и программирование», НГУЭУ).

## Содержание

- [Возможности](#возможности)
- [Стек технологий](#стек-технологий)
- [Структура репозитория](#структура-репозитория)
- [Требования к окружению](#требования-к-окружению)
- [Запуск с PostgreSQL (основной вариант)](#запуск-с-postgresql-основной-вариант)
- [Запуск без Docker (профиль h2)](#запуск-без-docker-профиль-h2)
- [Учётные записи](#учётные-записи)
- [REST API](#rest-api)
- [Объекты базы данных](#объекты-базы-данных)
- [Тестирование](#тестирование)

## Возможности

- учёт склада автомобилей: марка, модель, VIN, цвет, год выпуска, пробег, цена, статус;
- ведение базы клиентов и сотрудников;
- оформление и отмена сделок купли-продажи (через хранимые процедуры PostgreSQL);
- контроль бизнес-правил на уровне СУБД: нельзя продать автомобиль дважды, цена сделки должна быть положительной;
- журнал аудита изменений (заполняется триггерами);
- отчёты: продажи по дням, продажи по моделям, состояние склада, сводные показатели;
- разграничение прав доступа: роли приложения (ADMIN, MANAGER, VIEWER) и роли СУБД с GRANT/REVOKE;
- REST API с HTTP Basic и веб-интерфейс на Thymeleaf.

## Стек технологий

| Компонент | Версия / реализация |
|---|---|
| Язык | Java 17 |
| Фреймворк | Spring Boot 3.5.16 (Web, Data JPA, Security, Thymeleaf, Validation) |
| СУБД | PostgreSQL 16 |
| Миграции | Flyway |
| Сборка | Maven |
| Тесты | JUnit 5, Spring Boot Test, MockMvc |
| Резервный профиль | H2 (режим совместимости с PostgreSQL) |

## Структура репозитория

```
autosalon/
├── docker-compose.yml            # PostgreSQL 16 в Docker
├── pom.xml                       # сборка Maven
├── restart.ps1                   # перезапуск приложения (Windows)
├── README.md
├── sql/                          # SQL-скрипты для отчёта и ручного запуска
│   ├── 01_schema.sql
│   ├── 02_indexes_views.sql
│   ├── 03_procedures_triggers.sql
│   ├── 04_roles_grants.sql
│   ├── 05_demo_data.sql
│   └── 06_queries.sql
└── src/
    ├── main/
    │   ├── java/ru/ngueu/autosalon/
    │   │   ├── AutosalonApplication.java
    │   │   ├── config/          # безопасность, начальные данные
    │   │   ├── domain/          # сущности JPA
    │   │   ├── dto/             # объекты передачи данных
    │   │   ├── repository/      # Spring Data JPA
    │   │   ├── service/         # бизнес-логика
    │   │   └── web/             # контроллеры страниц и REST API
    │   └── resources/
    │       ├── application.yml
    │       ├── application-h2.yml
    │       ├── db/migration/    # миграции Flyway (V1–V5)
    │       ├── static/css/      # стили интерфейса
    │       └── templates/       # шаблоны Thymeleaf
    └── test/java/ru/ngueu/autosalon/
        ├── service/SaleServiceTest.java
        └── web/SecurityTest.java
```

## Требования к окружению

- JDK 17 или новее;
- Maven 3.9+;
- Docker Desktop (для основного варианта с PostgreSQL) либо установленный PostgreSQL 16.

## Запуск с PostgreSQL (основной вариант)

1. Клонировать репозиторий и перейти в каталог проекта:

```bash
git clone <адрес-репозитория>
cd autosalon
```

2. Запустить базу данных:

```bash
docker compose up -d
```

Контейнер `autosalon-db` публикует порт **5433** (проброс 5433 → 5432), база `autosalon`,
пользователь `postgres`, пароль `postgres`.

3. Собрать и запустить приложение:

```bash
mvn spring-boot:run
```

При первом запуске Flyway автоматически применяет миграции `src/main/resources/db/migration`
(схема, индексы, процедуры, триггеры, роли, демонстрационные данные) и создаёт учётные записи.

4. Открыть в браузере: <http://localhost:8084>

Порт задаётся в `src/main/resources/application.yml` (`server.port`).

### Параметры подключения

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/autosalon
    username: postgres
    password: postgres
```

При необходимости параметры переопределяются переменными окружения Spring Boot, например:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.datasource.url=jdbc:postgresql://localhost:5432/autosalon
```

## Запуск без Docker (профиль h2)

Профиль `h2` поднимает встроенную базу в памяти, создаёт схему по сущностям JPA
и заполняет демонстрационные данные. Хранимые процедуры и триггеры PostgreSQL
в этом режиме не используются — бизнес-логика выполняется на уровне сервисов.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Консоль H2 доступна по адресу <http://localhost:8084/h2-console>
(JDBC URL: `jdbc:h2:mem:autosalon`, пользователь `sa`, пароль пустой).

## Учётные записи

| Логин | Пароль | Роль | Права |
|---|---|---|---|
| admin | admin123 | ADMIN | полный доступ, управление справочниками и сделками |
| manager | manager123 | MANAGER | работа со складом, клиентами и сделками |
| viewer | viewer123 | VIEWER | только просмотр данных и отчётов |

Пароли хранятся в виде хешей BCrypt (таблица `app_user`).

## REST API

Аутентификация — HTTP Basic. Примеры запросов:

```bash
# список автомобилей в наличии
curl -u admin:admin123 "http://localhost:8084/api/cars?status=IN_STOCK"

# добавить автомобиль
curl -u manager:manager123 -X POST "http://localhost:8084/api/cars" \
  -H "Content-Type: application/json" \
  -d '{"vin":"XW7BF4FK9P9999999","modelId":1,"supplierId":1,"color":"белый",
       "productionYear":2024,"mileageKm":0,"price":2500000}'

# оформить сделку (вызывается хранимая процедура sp_register_sale)
curl -u manager:manager123 -X POST "http://localhost:8084/api/sales" \
  -H "Content-Type: application/json" \
  -d '{"carId":1,"clientId":1,"employeeId":2,"price":2890000,"paymentType":"CASH"}'

# отменить сделку
curl -u manager:manager123 -X POST "http://localhost:8084/api/sales/7/cancel"

# отчёты
curl -u viewer:viewer123 "http://localhost:8084/api/reports/daily?month=2026-12"
curl -u viewer:viewer123 "http://localhost:8084/api/reports/models?month=2026-12"
curl -u viewer:viewer123 "http://localhost:8084/api/reports/stock"
curl -u viewer:viewer123 "http://localhost:8084/api/reports/dashboard"
```

Ошибки возвращаются в формате Problem Details (RFC 7807):

```json
{
  "type": "about:blank",
  "title": "Нарушение бизнес-правила",
  "status": 400,
  "detail": "Автомобиль 18 недоступен для продажи (текущий статус: SOLD)",
  "instance": "/api/sales"
}
```

## Объекты базы данных

**Таблицы:** `brand`, `car_model`, `supplier`, `car`, `client`, `employee`, `app_user`,
`supply`, `supply_item`, `sale`, `audit_log`.

**Представления:** `v_car_stock` (склад с маркой и моделью), `v_sales_full` (сделки с ФИО участников).

**Хранимые процедуры (функции):**

| Функция | Назначение |
|---|---|
| `sp_register_sale(car, client, employee, price, payment)` | оформление сделки с проверками и сменой статуса автомобиля |
| `sp_cancel_sale(sale_id)` | отмена сделки и возврат автомобиля в наличие |

**Триггеры:**

| Триггер | Назначение |
|---|---|
| `trg_car_status_audit` | запись в `audit_log` при изменении статуса автомобиля |
| `trg_sale_validate` | запрет продажи автомобиля в статусе SOLD/WRITTEN_OFF |
| `trg_supply_item_recalc` | пересчёт суммы документа поставки по позициям |
| `trg_sale_audit` | запись в `audit_log` при оформлении сделки |

**Роли СУБД:** `autosalon_admin` (полный доступ), `autosalon_manager` (операционные данные
без удаления и без изменения журнала), `autosalon_guest` (только представления и справочники).

## Тестирование

```bash
mvn test
```

Тесты выполняются на профиле `h2` и проверяют:

- оформление сделки и перевод автомобиля в статус SOLD;
- отмену сделки и возврат автомобиля в наличие;
- запрет повторной продажи автомобиля;
- запрет сделки с нулевой ценой;
- разграничение прав: анонимный запрос — 401, VIEWER на запись — 403, MANAGER — 201.
