# 🛠 Development — продукт (Ops Copilot)

> Сборка выбранного продукта + валидация. Спек и стек уже готовы — можно кодить.

## Где что лежит

```
development/
├── projects/
│   ├── product/
│   │   ├── docs/OPS-COPILOT-SPEC.md   ← спек: user stories / features / releases
│   │   └── README.md
│   └── validation/
│       └── _template/                 ← лендинг (тест покупательского интереса)
└── notes/
    └── custdev-log.md                 ← интервью с devops (валидация)
```

## Спек и стек

- **Спек:** [projects/product/docs/OPS-COPILOT-SPEC.md](projects/product/docs/OPS-COPILOT-SPEC.md)
- **Стек (глобал):** [../research/constraints/tech-stack.md](../research/constraints/tech-stack.md) — Node/TS · Telegram+Whisper · OpenAI/Claude · GitHub OAuth · Postgres · Fly/Render

## Путь (релизы)

| Релиз | Шаг | Где |
|---|-----|-----|
| **R0** | каркас: бэк + Telegram-бот + GitHub OAuth + Postgres | `projects/product/` (скоро) |
| **R1** | Docker read-only (list/logs/stats) + function-calling = **MVP** | `projects/product/` |
| **R2** | голос + GitHub Actions + безопасные действия | |
| **R3** | метрики + веб + (k8s) | |
| — | лендинг + 8–12 custdev → метрики → PMF | `projects/validation/` · `notes/custdev-log.md` |

Карта проекта: [../OVERVIEW.md](../OVERVIEW.md) · Research: [../research/README.md](../research/README.md)
