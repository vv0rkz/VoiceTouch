# Промпт 03 — Landing brief + teardown (среда)

> **74 SHOULD** teardown · **75 SHOULD** brief

## Как применять

|                    |                                                                                                                              |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------- |
| **Где запускать**  | **Claude** (код лендинга — в четверг, в Cursor Agent)                                                                       |
| **Что приложить**  | [winner.md](../03-winner.md), [competitors/{slug}.md](../attempts/) — top-5 имён конкурентов |
| **Куда сохранить** | [../04-landing-brief.md](../04-landing-brief.md) — Part A teardown + Part B brief                       |
| **Проверка**       | —                                                                                                                          |
| **Cursor**         | вставить ответ в `landing-brief.md`; код лендинга — **четверг** в Cursor Agent (Plan A)                                      |
| **До Claude**      | [02b-market-data.md](02b-market-data.md) блок 4 — § UI references (Mobbin), если уже заполнены              |

Сводка: [prompts/README.md](../README.md)

**Plan A / Plan B:** Plan A = Cursor → `projects/validation/` (чт). Plan B = Lovable / Claude Artifacts URL в § Prototype tracks (ср вечер, 45 NICE). Используй Mobbin-референсы в промпте и при codegen.

```
B2B SaaS РФ.
Winner: {из ../03-winner.md — заполнить после выбора}
Конкуренты: {top-5 имён}
Mobbin refs: {если есть — из landing-brief § UI references}

Язык: headlines, CTA, waitlist — на русском.
В ответе — только markdown шаблона landing-brief.md, без пояснений.

Part A — секция teardown в landing-brief:
- Таблица 5 конкурентов: hero, CTA, pricing на странице, social proof, copy score.
- Top-3 паттерна «скопировать», top-3 анти-паттерна.
- Если есть Mobbin refs — привяжи паттерны к ним.

Part B — тело landing-brief:
- Build choice score: Static HTML vs Next vs Tally embed (solo dev, 1 день).
- 3 headlines A/B/C.
- Outline из 7 блоков.
- Формулировка fake door / waitlist под РФ.
- Отметить ☑ один build-вариант.
- Не затирай секции UI references и Prototype tracks (Plan A/B).

Сохранить в ../04-landing-brief.md (использовать существующую структуру файла).
Do not implement HTML yet.
```
