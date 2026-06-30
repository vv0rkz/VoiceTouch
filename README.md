# NO_NAME_PROJECT — карта

> Магистерская ВКР «**Стартап как диплом**». Продукт: **Ops Copilot** — AI-агент для devops (NL/голос → function-calling → Docker/GitHub API). Диплом стоит на доказанном тезисе + валидации продукта.

## Навигация (3 входа)

| Куда | Зачем |
|------|------|
| [research/README.md](research/README.md) | диплом-исследование: путь, тезис, доказательства, экономика, критерии |
| [development/README.md](development/README.md) | продукт: спек, стек, релизы, код |
| [research/discovery/SUMMARY.md](research/discovery/SUMMARY.md) | журнал всех решений (хронология) |

## Структура

```
NO_NAME_PROJECT/
├── README.md                  ← этот файл (карта)
├── research/                  ← диплом-исследование
│   ├── README.md   (единственный md на уровне research/)
│   ├── discovery/  (journey · thesis · sweep-results · search-brief · niche-shortlist · SUMMARY)
│   ├── product/    (winner · unit-economics · constraints · diploma-criteria)
│   ├── _method/    (sweep · transplant-hunt · graphical-hunt)
│   └── attempts/   (журнал-доказательства 01–13)
├── development/               ← продукт
│   ├── projects/product/docs/OPS-COPILOT-SPEC.md   (спек)
│   ├── projects/validation/_template/              (лендинг)
│   └── notes/custdev-log.md
└── assets/sources/            ← входы (курсы, критерии диплома, отчёты)
```

## Ключевые документы

- [research/discovery/journey.md](research/discovery/journey.md) — путь идеи (6 разворотов) — слайды 1–2
- [research/discovery/thesis.md](research/discovery/thesis.md) — тезис: AI убил defensibility для соло без edge
- [research/discovery/sweep-results.md](research/discovery/sweep-results.md) — доказательство (~270 ниш/моделей)
- [research/product/diploma-criteria.md](research/product/diploma-criteria.md) — критерии диплома → карта на продукт
- [research/product/unit-economics.md](research/product/unit-economics.md) — экономика (хрупко, органика-only)
- [research/product/winner.md](research/product/winner.md) · [OPS-COPILOT-SPEC](development/projects/product/docs/OPS-COPILOT-SPEC.md) — продукт + спек

## Статус и план

| Этап | Статус |
|------|--------|
| Research / тезис / журнал | ✅ |
| Продукт (Ops Copilot) + спек + юнит-экономика | ✅ |
| **Сборка MVP (R0→R1)** | ⬜ следующее |
| Валидация (custdev + лендинг) → метрики → PMF | ⬜ |
| Текст ВКР (главы из research/) | ⬜ |

> Git инициализирован, история восстановима. Имена файлов — по смыслу (без врущих номеров); `attempts/` — нумерованный журнал.
