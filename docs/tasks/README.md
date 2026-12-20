# Задачи Stommarket24

Задачи ведутся по принципу Jira: одна задача = один файл `TASK-N.md` в этой папке. Правила процесса: раздел «Процесс разработки и релизов» в `CLAUDE.md` / `AGENTS.md`.

## Сводная таблица

| ID | Название | Тип | Статус | Релиз | Ветка | MR |
|---|---|---|---|---|---|---|
| [TASK-9](TASK-9.md) | Процесс разработки, окружения и структура Git | процесс | На проверке | 1.0.6 | `claude/project-thread-32o7q8` | [PR 36](https://github.com/varuzhan1/stommarket24/pull/36) |
| [TASK-10](TASK-10.md) | Уведомления при создании заказа | feature | Backlog | 1.0.6 | `feature/TASK-10-order-notifications` | — |
| [TASK-11](TASK-11.md) | Профиль пользователя | feature | Backlog | 1.0.6 | `feature/TASK-11-user-profile` | — |
| [TASK-12](TASK-12.md) | Ошибка входа | bugfix | Backlog | 1.0.6 | `bugfix/TASK-12-login-error` | — |
| [TASK-13](TASK-13.md) | Разделить конфигурации на окружения local и prod | feature | На проверке | 1.0.6 | `claude/project-thread-osvzb7` | [PR 34](https://github.com/varuzhan1/stommarket24/pull/34) |

Статусы: `Backlog` → `В работе` → `На проверке` (MR открыт) → `Готово` (влито в релизную ветку) → `Выпущено` (в `master` с тегом), а также `Отменено`.

## Шаблон карточки

Скопируйте блок в новый файл `TASK-N.md` (N = максимальный номер + 1).

```markdown
# TASK-N: Краткое название

| Поле | Значение |
|---|---|
| ID | TASK-N |
| Тип | feature / bugfix / hotfix / процесс |
| Статус | Backlog |
| Версия релиза | X.Y.Z |
| Ветка | feature/TASK-N-slug |
| MR | — |

## Описание
Что нужно сделать и зачем.

## Критерии приёмки
- [ ] Проверяемый пункт 1
- [ ] Проверяемый пункт 2

## Результаты тестирования
Окружение: local. Что запускали, сколько тестов, итог, ручные проверки.
```
