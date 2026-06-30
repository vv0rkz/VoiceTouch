# NO_NAME_PROJECT — карта

> Магистерская ВКР «**Стартап как диплом**». Продукт: **Ops Copilot** — AI-агент для devops (NL/голос → function-calling → Docker/GitHub API). Диплом стоит на доказанном тезисе + валидации продукта.

## Навигация (3 входа)

| Куда | Зачем |
|------|------|
| [research/README.md](research/README.md) | диплом-исследование: путь, тезис, доказательства, экономика, критерии |
| [development/README.md](development/README.md) | продукт: спек, стек, релизы, код |
| [research/SUMMARY.md](research/SUMMARY.md) | журнал всех решений (хронология) |

## Структура

```
NO_NAME_PROJECT/
├── README.md                  ← этот файл (карта)
├── research/                  ← диплом-исследование
│   ├── thesis · journey · diploma-criteria · unit-economics   (ядро)
│   ├── search-brief · sweep-results · winner · niche-shortlist
│   ├── SUMMARY (журнал) · constraints (стек) · presentation-outline
│   ├── _method/   (методички ханта: sweep · transplant-hunt · graphical-hunt)
│   └── attempts/  (журнал-доказательства 01–13)
├── development/               ← продукт
│   ├── projects/product/docs/OPS-COPILOT-SPEC.md   (спек)
│   ├── projects/validation/_template/              (лендинг)
│   └── notes/custdev-log.md
└── assets/sources/            ← входы (курсы, критерии диплома, отчёты)
```

## Ключевые документы

- [research/journey.md](research/journey.md) — путь идеи (6 разворотов) — слайды 1–2
- [research/thesis.md](research/thesis.md) — тезис: AI убил defensibility для соло без edge
- [research/sweep-results.md](research/sweep-results.md) — доказательство (~270 ниш/моделей)
- [research/diploma-criteria.md](research/diploma-criteria.md) — критерии диплома → карта на продукт
- [research/unit-economics.md](research/unit-economics.md) — экономика (хрупко, органика-only)
- [research/winner.md](research/winner.md) · [OPS-COPILOT-SPEC](development/projects/product/docs/OPS-COPILOT-SPEC.md) — продукт + спек

## Статус и план

| Этап | Статус |
|------|--------|
| Research / тезис / журнал | ✅ |
| Продукт (Ops Copilot) + спек + юнит-экономика | ✅ |
| **Сборка MVP (R0→R1)** | ⬜ следующее |
| Валидация (custdev + лендинг) → метрики → PMF | ⬜ |
| Текст ВКР (главы из research/) | ⬜ |

> Git инициализирован, история восстановима. Имена файлов — по смыслу (без врущих номеров); `attempts/` — нумерованный журнал.
