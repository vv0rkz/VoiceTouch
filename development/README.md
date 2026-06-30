# 🛠 Development — карта (Недели 2–3)

> Включается **после** go/no-go GO (см. [../research/08-experiment-log.md](../research/08-experiment-log.md)). До этого — не начинаем код.

## Гейты перед кодом

- [ ] **99 MUST** go/no-go passed → [../research/08-experiment-log.md](../research/08-experiment-log.md)
- [ ] **77 SHOULD** SPEC approved → [projects/product/docs/SPEC.md](projects/product/docs/SPEC.md)
- [ ] stack подтверждён → [../research/06-stack-map.md](../research/06-stack-map.md)

## Где что лежит

```
development/
├── prompts/        ← dev-промпты
│   ├── 01-spec.md        (SPEC interview)
│   └── 02-analytics.md   (Yandex Metrika + UTM)
├── projects/
│   ├── validation/  ← лендинг (Неделя 1, чт) — Plan A
│   └── product/     ← MVP (Неделя 2) + docs/roadmap
└── notes/
    ├── custdev-log.md      (Неделя 3 — demo calls)
    ├── analytics-events.md
    └── sprint-retro.md
```

## Путь

| № | Шаг | Метод | Где |
|---|-----|-------|-----|
| 1 | SPEC | [prompts/01-spec.md](prompts/01-spec.md) | [projects/product/docs/SPEC.md](projects/product/docs/SPEC.md) |
| 2 | MVP core flow | — (Cursor Agent) | [projects/product/](projects/product/) |
| 3 | Аналитика | [prompts/02-analytics.md](prompts/02-analytics.md) | [notes/analytics-events.md](notes/analytics-events.md) |
| 4 | Custdev 5–10 | — | [notes/custdev-log.md](notes/custdev-log.md) |
| 5 | Ретро | — | [notes/sprint-retro.md](notes/sprint-retro.md) |

Календарь: [../SPRINT.md](../SPRINT.md) · Research: [../research/README.md](../research/README.md)
