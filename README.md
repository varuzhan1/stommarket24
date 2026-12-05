# Stommarket24 — интернет-магазин стоматологических материалов

Сайт для [@stommarket24_](https://www.instagram.com/stommarket24_/): витрина на трёх языках (HY / RU / EN), корзина, заказ с оплатой наличными, отслеживание заказа и админ-панель. Тот же REST API пригоден для будущих мобильных приложений на Flutter.

**Стек:** Java 21 · Spring Boot 3.5 (Web, Data JPA, Security, Validation) · Maven · PostgreSQL 16 + Flyway · springdoc OpenAPI · чистые HTML/CSS/JavaScript (ES-модули, без сборки).

## Запуск — одна команда

Нужен только JDK 21 или новее (подойдёт уже установленный в IntelliJ, например openjdk-27). PostgreSQL ставить не нужно: приложение само запускает настоящий PostgreSQL 17, данные хранятся в `./data/postgres`.

- **IntelliJ IDEA:** откройте проект и нажмите Run, конфигурация **Stommarket24** уже есть в проекте.
- **Windows:** двойной клик по `start.bat`.
- **Git Bash / macOS / Linux:** `./start.sh`

Скрипты сами находят JDK 21+ (JAVA_HOME или `~/.jdks`), собирают проект и запускают его. После запуска в консоли появятся адреса:

- Сайт: http://localhost:8080
- Админка: http://localhost:8080/admin/ (по умолчанию `admin@stommarket24.local` / `admin12345`)
- Документация API (Swagger): http://localhost:8080/swagger-ui.html

При первом запуске создаются таблицы (Flyway), каталог и администратор, затем в фоне скачиваются фото товаров из Instagram.

### Отдельный сервер PostgreSQL (продакшн или Docker)

Встроенная база нужна для локальной работы. Для своего сервера задайте `APP_DB_EMBEDDED=false` и `DB_URL`, `DB_USER`, `DB_PASSWORD`. Для Docker есть `compose.yaml` (`docker compose up -d`, порт 5432).

### Настройки

Всё в `src/main/resources/application.properties`; главное можно задать переменными окружения:

| Переменная | По умолчанию |
|---|---|
| `APP_DB_EMBEDDED` | `true` — приложение само запускает PostgreSQL |
| `DB_URL` | `jdbc:postgresql://localhost:5432/stommarket24` (если `APP_DB_EMBEDDED=false`) |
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

## Фотографии для дизайна

Фото товаров: при первом запуске сайт сам скачивает официальные фото упаковок производителей (Kerr, Dentsply Sirona, Tokuyama, Coltene, Philips) и приводит их к одному виду: квадрат 1200×1200, белый фон, товар по центру. Если фото упаковки нет, берётся обложка фото-поста из Instagram @stommarket24_ (Reels не используются: их обложки — кадры из видео с кнопкой ▶). Фото, загруженные вручную в админке, никогда не перезаписываются. Список источников: `src/main/java/com/stommarket24/service/ProductPhotoImporter.java`.

Фотографии для оформления (главный экран, категории, блок для клиник) взяты с [Unsplash](https://unsplash.com) по бесплатной [лицензии Unsplash](https://unsplash.com/license): коммерческое использование разрешено, указание автора не обязательно.

Ничего скачивать вручную не нужно. При первом запуске сайт сам загружает фото в `data/uploads/stock/`, а до окончания загрузки показывает их напрямую с CDN Unsplash. Список фото: `src/main/java/com/stommarket24/service/StockPhotos.java`. Чтобы заменить фото, поменяйте ID в этом файле и удалите соответствующий файл в `data/uploads/stock/`.
