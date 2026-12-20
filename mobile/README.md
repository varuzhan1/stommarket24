# Stommarket24 — мобильное приложение (Flutter)

Одно приложение на Flutter, из которого собираются версии для **Android (Google Play)** и **iPhone (App Store)**.
Работает с тем же сервером, что и сайт: `https://stommarket24.shop` (REST API `/api/v1`, тот же вход и те же заказы).

## Что умеет

- Каталог: поиск, категории, фильтр по брендам, сортировка; карточка товара с ценой, наличием, описанием и характеристиками.
- Корзина (хранится в телефоне), оформление заказа: без регистрации или с входом.
- Вход по e-mail или телефону, регистрация (покупатель или владелец клиники).
- Подтверждение телефона SMS-кодом перед первым заказом (статус NEW → VERIFIED).
- Клиника и адрес подставляются из профиля, в заказе их можно изменить (профиль не меняется).
- Личный кабинет: профиль, мои заказы и их статусы, уведомления.
- Клиника: общая корзина, приглашение врачей (поиск по e-mail или подтверждённому телефону),
  врач принимает приглашение в уведомлениях, оформить заказ клиники может только владелец, заказы клиники.
- Языки: HY / RU / EN / KA (тексты взяты с сайта, файл `assets/i18n.json`).
- Статус заказа для гостей (номер + телефон), доставка и оплата, Instagram.

## Где взять готовые файлы

Каждое изменение в папке `mobile/` автоматически собирается на GitHub (вкладка **Actions → Mobile app**).
На странице запуска внизу, в разделе **Artifacts**:

| Файл | Для чего |
|---|---|
| `stommarket24-android-apk-prod` (или `-test`) | установить на Android-телефон для проверки; окружение выбирается при «Run workflow» |
| `stommarket24-android-aab` | файл для Google Play (после настройки подписи, см. ниже) |
| `stommarket24-ios-unsigned` | проверка, что iOS-версия собирается; на iPhone так не установить |

Установка APK на Android: скачать файл на телефон, открыть, разрешить «установку из неизвестных источников».

## Публикация (нужны аккаунты владельца)

**Google Play** — аккаунт разработчика $25 один раз (play.google.com/console).
1. Создать ключ подписи (один раз, хранить в надёжном месте, потеря ключа = нельзя обновлять приложение):
   `keytool -genkey -v -keystore upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload`
2. Файл `mobile/android/key.properties` (в git не попадает):
   ```
   storeFile=/полный/путь/upload.jks
   storePassword=...
   keyAlias=upload
   keyPassword=...
   ```
3. `flutter build appbundle --release` → загрузить `build/app/outputs/bundle/release/app-release.aab` в Play Console.

**App Store** — Apple Developer Program $99 в год (developer.apple.com). Сборку для iPhone делает только macOS:
свой Mac с Xcode или облачная сборка (например, Codemagic, есть бесплатный план; GitHub Actions на macOS тоже подходит).
Сборка в TestFlight настроена в GitHub Actions (job `testflight`, подпись автоматическая, сертификаты хранить не нужно):
1. App Store Connect → Apps → «+» → новое приложение, Bundle ID `shop.stommarket24.app` (если его нет в списке,
   создать в developer.apple.com → Certificates, IDs & Profiles → Identifiers).
2. App Store Connect → Users and Access → Integrations → App Store Connect API → создать ключ с доступом **Admin**,
   скачать файл `AuthKey_XXXX.p8` (скачивается один раз).
3. GitHub → Settings → Secrets and variables → Actions → добавить секреты:
   `APPLE_TEAM_ID`, `ASC_KEY_ID`, `ASC_ISSUER_ID`, `ASC_KEY_P8` (весь текст файла .p8, открыть в Блокноте и скопировать).
4. Actions → Mobile app → Run workflow → отметить «testflight». Через 10–30 минут сборка появится в TestFlight.
5. TestFlight → добавить тестировщиков (себя) → установить приложение TestFlight на iPhone и поставить сборку.

Идентификатор приложения в обоих магазинах: `shop.stommarket24.app`.

## Для разработчика

```bash
cd mobile
flutter pub get
flutter run --dart-define-from-file=env/local.json   # local: сервер на вашем компьютере (эмулятор Android)
flutter run --dart-define-from-file=env/test.json    # test: тестовый сервер
flutter run --dart-define-from-file=env/prod.json    # prod: настоящий магазин stommarket24.shop
flutter analyze && flutter test
# проверка API против локального сервера (SMS в режиме log):
flutter test test/api_flow_test.dart --dart-define=API_BASE=http://localhost:8080
```

### Окружения: local, test, prod

Адрес сервера для каждого окружения лежит в `env/local.json`, `env/test.json`, `env/prod.json`.
Без файла приложение собирается для prod, поэтому сборки для App Store и Google Play всегда смотрят на настоящий магазин.

- **local** — `http://10.0.2.2:8080` (так эмулятор Android видит ваш компьютер). Для симулятора iOS или браузера:
  `--dart-define-from-file=env/local.json --dart-define=API_BASE=http://localhost:8080`.
- **test** — тестовый сервер (`launch.ps1 -AppEnv test`, см. `deploy/aws/README.md`). Если у него другой адрес, поменяйте `env/test.json`.
- **prod** — `https://stommarket24.shop`.

Тестовая сборка APK: `flutter build apk --release --dart-define-from-file=env/test.json`.

- `lib/api.dart` — HTTP-клиент; сессия сайта (cookie `JSESSIONID`) хранится в защищённом хранилище телефона.
- `lib/state.dart` — язык, корзина, вход.
- `lib/ui/` — экраны: `catalog.dart`, `product.dart`, `cart.dart`, `checkout.dart`, `auth.dart`, `account.dart`.
- Иконки приложения: `assets/icon.png` → `dart run flutter_launcher_icons`.
- Для локального сервера по `http://` на Android нужен `android:usesCleartextTraffic="true"` (только для отладки).
