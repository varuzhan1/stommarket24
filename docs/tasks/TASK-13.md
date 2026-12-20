# TASK-13: Разделить конфигурации на окружения local и prod

| Поле | Значение |
|---|---|
| ID | TASK-13 |
| Тип | процесс / инфраструктура |
| Статус | На проверке |
| Версия релиза | 1.0.6 |
| Ветка | `claude/project-thread-osvzb7` (ветка облачной сессии Claude Code) |
| MR | https://github.com/varuzhan1/stommarket24/pull/34 (в `release/1.0.6`) |

## Описание
Разделить конфигурацию сервера и мобильного приложения на окружения. По утверждённому процессу окружений два:
`local` (разработка и проверка) и `prod` (stommarket24.shop). Платный тестовый сервер не делаем.

## Критерии приёмки
- [x] Общие настройки в `application.properties`, отличающиеся в `application-local.properties` и `application-prod.properties`.
- [x] Без настроек запускается `local` (`start.bat`, `start.sh`, IntelliJ); Docker-образ и `compose.prod.yaml` запускают `prod`.
- [x] Поведение prod-сервера не меняется: те же база, пароли из `.env`, HTTPS-cookie, адрес `https://stommarket24.shop`.
- [x] Локальная копия закрыта от поисковиков: `robots.txt` → `Disallow: /`, заголовок `X-Robots-Tag: noindex, nofollow`.
- [x] Автотесты используют свой профиль `junit` (H2 в памяти).
- [x] Мобильное приложение: `mobile/env/local.json` и `prod.json` для `--dart-define-from-file`; без файла сборка смотрит на prod.
- [x] Окружения описаны в `README.md` и `mobile/README.md`.

## Результаты тестирования
Окружение: local.
- `./mvnw test`: все тесты зелёные (число в описании MR), включая `EnvironmentsTest` (у каждого окружения свои значения, noindex на local, файла test нет).
- Запуск jar без профиля: local, встроенная PostgreSQL, `robots.txt` закрыт, заголовок noindex есть.
- `SPRING_PROFILES_ACTIVE=prod`: подключение к внешней базе `postgres:5432`, встроенная база не запускается.
- Workflow «Mobile app» (Android и iOS, analyze и тесты Flutter) зелёный на первой версии MR.
