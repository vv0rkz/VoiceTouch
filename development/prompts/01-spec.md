# Промпт dev 01 — SPEC interview (неделя 2)

> **77 SHOULD** до кода MVP

## Как применять

|                    |                                                                                            |
| ------------------ | ------------------------------------------------------------------------------------------ |
| **Где запускать**  | **Claude** (интервью, один вопрос за раз) до approve SPEC                                   |
| **Что приложить**  | [winner.md](../../research/03-winner.md), [stack-map.md](../../research/06-stack-map.md) |
| **Куда сохранить** | [projects/product/docs/SPEC.md](../projects/product/docs/SPEC.md)                        |
| **Проверка**       | **Ты** — approve SPEC перед кодом                                                           |
| **Cursor Agent**   | **после approve** — MVP в [projects/product/](../projects/product/)                      |

Сводка: [prompts/README.md](../README.md)

Базируется на Claude prompt library: `draft-a-spec-by`.

```
Язык: интервью и SPEC.md — на русском; tech-термины (PostgreSQL, Next.js) — EN ok.

Хочу собрать {core flow из research/03-winner.md} для {ICP}.

Проведи со мной интервью по темам:
- UX и основной user journey (для спринта — только 1 путь).
- Edge cases и пустые состояния (минимум).
- Auth: что нужно (Yandex ID vs email vs demo-режим).
- Модель данных (таблицы PostgreSQL, максимум 1–2 сущности для MVP).
- Что вне scope для 2-недельного MVP.

Задавай по одному вопросу за раз. Когда закончим, напиши projects/product/docs/SPEC.md:
- Problem / solution
- User stories (макс. 5)
- Acceptance criteria
- Non-goals
- Ссылка на research/06-stack-map.md

Do not write code until I approve SPEC.
```
