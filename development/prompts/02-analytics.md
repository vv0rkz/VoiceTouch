# Промпт dev 02 — Аналитика RU (Yandex Metrika)

> **73 SHOULD** Metrika · **12 SKIP** Clarity

## Как применять

| | |
|---|---|
| **Где запускать** | **Cursor Agent** — это код, не research |
| **Что приложить** | `@projects/product/` или `@projects/validation/_template/` + этот файл |
| **Куда сохранить** | код в проекте + цели в [development/notes/analytics-events.md](../notes/analytics-events.md) |
| **Проверка** | Metrika UI — счётчик и цели видны в отчётах |
| **Claude** | не нужен для вставки счётчика |

Сводка: [prompts/README.md](../README.md)

Контекст: validation landing + MVP, рынок РФ, Yandex Metrika (не Microsoft Clarity).

## Промпт 1 — счётчик

```
Next.js or static landing. Add Yandex Metrika:
- Counter ID from env METRIKA_ID, empty = disabled
- Standard snippet in layout or index.html
- UTM params readable in Metrika reports
No hardcode counter in public repo — use env or config.js
```

## Промпт 2 — цели воронки

```
Events for B2B SaaS validation + MVP:
lead_submit, signup, login, core_action, paywall_view (later)

Map to development/notes/analytics-events.md
Metrika goals setup instructions (UI steps)
```

## Промпт 3 — privacy

```
One paragraph for footer: Metrika cookies, 152-FZ minimal disclosure.
```

**Skip:** Clarity, GA4 для RU-спринта.
