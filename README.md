# Stommarket24 — интернет-магазин стоматологических материалов

Сайт для [@stommarket24_](https://www.instagram.com/stommarket24_/): витрина на трёх языках (HY / RU / EN), корзина, заказ с оплатой наличными, отслеживание заказа и админ-панель. Тот же REST API пригоден для будущих мобильных приложений на Flutter.

**Стек:** Java 21 · Spring Boot 3.5 (Web, Data JPA, Security, Validation) · Maven · PostgreSQL 16 + Flyway · springdoc OpenAPI · чистые HTML/CSS/JavaScript (ES-модули, без сборки).

## Запуск

Нужны **JDK 21 или новее** (проверено на 21, на JDK 27 тоже должно работать) и **PostgreSQL**. Байткод собирается под Java 21, поэтому запускать можно на любой более новой версии.

### 1. База данных

С Docker:
```bash
docker compose up -d
```

Без Docker: установите PostgreSQL (https://www.postgresql.org/download/) и создайте пользователя и базу:
```sql
CREATE USER stommarket24 WITH PASSWORD 'stommarket24';
CREATE DATABASE stommarket24 OWNER stommarket24;
```

### 2. Приложение

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
Или откройте проект в IntelliJ IDEA и запустите `Stommarket24Application`.

- Сайт: http://localhost:8080
- Админка: http://localhost:8080/admin/ (по умолчанию `admin@stommarket24.local` / `admin12345`)
- Документация API (Swagger): http://localhost:8080/swagger-ui.html

При первом запуске Flyway создаёт таблицы, приложение заполняет каталог и создаёт администратора, а затем в фоне скачивает фото товаров из публичных постов Instagram в `./data/uploads`.

### Настройки

Всё в `src/main/resources/application.properties`; главное можно задать переменными окружения:

| Переменная | По умолчанию |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/stommarket24` |
| `DB_USER` / `DB_PASSWORD` | `stommarket24` / `stommarket24` |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@stommarket24.local` / `admin12345` (поменяйте до первого запуска) |
| `UPLOADS_DIR` | `./data/uploads` |

### Тесты

```bash
./mvnw test     # интеграционные тесты API на H2 в режиме PostgreSQL, Docker не нужен
```

## Структура

```
src/main/java/com/stommarket24/
  domain/      JPA-сущности: Product, Category, Brand, CustomerOrder, OrderItem, CallbackRequest, AdminUser
  repo/        Spring Data репозитории
  service/     CatalogService, OrderService, ImageStorage, InstagramPhotoImporter
  payment/     PaymentProvider (интерфейс), CashPaymentProvider, PaymentRegistry
  web/         REST-контроллеры /api/v1/**
  config/      Security, CORS, OpenAPI, начальные данные
src/main/resources/
  db/migration/   Flyway-миграции (схема БД)
  static/         сайт: *.html, css/, js/ (core.js — общий код, pages/ — страницы, admin.js — админка)
```

## REST API (v1)

| Метод | Путь | |
|---|---|---|
| GET | `/api/v1/meta` | категории, бренды, способы оплаты, страны доставки |
| GET | `/api/v1/products?q=&category=&brand=&sort=&featured=` | каталог |
| GET | `/api/v1/products/{slug}` | товар + похожие |
| POST | `/api/v1/orders` | оформить заказ |
| GET | `/api/v1/orders/{number}?phone=` | статус заказа |
| POST | `/api/v1/messages` | заявка на звонок |
| POST | `/api/v1/auth/login`, `/logout`, GET `/me` | вход в админку (cookie-сессия) |
| … | `/api/v1/admin/**` | товары, фото, категории, бренды, заказы, заявки (только для админа) |

JSON в `snake_case`. Цены берутся только из базы, клиентские цены игнорируются. Полное описание в Swagger.

## Онлайн-оплата позже

Создайте `@Component`, реализующий `PaymentProvider` (например, `IdramPaymentProvider`, `AmeriabankPaymentProvider`, для Грузии TBC/BoG), верните в `createPayment()` ссылку на оплату (`redirectUrl`) и добавьте его id в `app.payment.methods=cash,card`. Страница оформления заказа сама покажет новый способ и перенаправит покупателя на оплату. В заказе уже есть поля `payment_status` и `payment_ref`.

## Цены

В Instagram цены не публикуются, поэтому у товаров стоит «Цена по запросу». Цены проставляются в админке (Товары → поле «Цена»).
