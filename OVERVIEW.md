# OVERVIEW — карта проекта

> Магистерская ВКР в формате **«Стартап как диплом»**. Продукт: **Ops Copilot** (AI-агент для devops — NL/голос → Docker/GitHub API). Диплом стоит на доказанном тезисе + валидации продукта.

## Что это

- **Продукт:** [Ops Copilot](development/projects/product/docs/OPS-COPILOT-SPEC.md) — «Jarvis для стека»: команды человеческим языком → function-calling → реальные API инфры.
- **Двойная цель:** портфолио для работы (собранный MVP) + диплom (валидация + экономика + тезис).
- **Стек:** глобал — Node/TS · Telegram+Whisper · OpenAI/Claude · GitHub OAuth · Postgres · Fly/Render ([tech-stack](research/constraints/tech-stack.md)).

## Структура

| Путь | Что внутри |
|------|-----------|
| [research/](research/) | Диплом-исследование: путь, тезис, конкуренты, экономика, критерии |
| [development/](development/) | Продукт: спек, код (скоро), лендинг-валидация |
| [assets/sources/](assets/) | Входы: курсы (no-code, unit-econ), критерии диплома, отчёты |

## Ключевые документы

| Документ | Зачем |
|----------|------|
| [research/10-journey.md](research/10-journey.md) | путь идеи (6 разворотов) — слайды 1–2 |
| [research/09-thesis.md](research/09-thesis.md) | тезис: AI убил defensibility для соло без edge |
| [research/02a-sweep-results.md](research/02a-sweep-results.md) | доказательство: ~270 ниш/моделей проверены |
| [research/11-diploma-criteria-map.md](research/11-diploma-criteria-map.md) | критерии диплома → карта на продукт |
| [research/12-unit-economics.md](research/12-unit-economics.md) | юнит-экономика (вердикт: хрупко, органика-only) |
| [research/03-winner.md](research/03-winner.md) | выбранный продукт (Ops Copilot) |
| [research/SUMMARY.md](research/SUMMARY.md) | журнал решений (хронология) |
| [development/.../OPS-COPILOT-SPEC.md](development/projects/product/docs/OPS-COPILOT-SPEC.md) | спек: user stories / features / releases |

## Текущий статус

| Этап | Статус |
|------|--------|
| Research / тезис / журнал | ✅ готово |
| Выбор продукта (Ops Copilot) | ✅ |
| Спек (требования) + юнит-экономика | ✅ |
| **Сборка MVP (R0→R1)** | ⬜ следующее |
| Валидация (custdev + лендинг) → метрики → PMF | ⬜ |
| Текст диплома (главы из research/) | ⬜ |

## План (роадмап к диплому)

1. **R0→R1** — каркас + Docker read-only (Telegram-бот + function-calling) = MVP.
2. **Валидация** — лендинг (покупательский интерес) + 8–12 custdev с devops.
3. **Метрики → вывод PMF** (наличие/отсутствие — оба валидны).
4. **Текст ВКР** — собрать главы из research/ (≥20 источников уже копятся).

> Git инициализирован; история восстановима. Методички ханта — [research/_method/](research/_method/) (03-sweep · 04-transplant · 05-graphical).
