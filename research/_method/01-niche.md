# Промпт 01 — 7 идей + scoring (понедельник)

> **92 MUST** — промпт до понедельника · **98 MUST** — результат в `../01-niche-shortlist.md`

## Как применять

| | |
|---|---|
| **Где запускать** | **Claude** (Project или чат) |
| **Что приложить** | `assets/sources/mobile-app-trends-2026.txt`, `assets/sources/state-of-subscription-apps-2025.txt` |
| **Почему эти 2 файла** | trends = macro/verticals (шаги 1–2); subscription report = WTP/монетизация для scoring Pain/WTP. Курс UE — в **среду** via [06-market-data-grounding](02b-market-data.md), не сейчас |
| **Куда сохранить** | [../01-niche-shortlist.md](../01-niche-shortlist.md) |
| **Проверка** | Perplexity — 1–2 цифры из macro-трендов (опционально) |
| **Cursor** | открыть этот файл → скопировать «Контекст» + «Промпт» в Claude → вставить ответ в `niche-shortlist.md` |

Сводка всех промптов: [prompts/README.md](../README.md) · Claude Project: [claude-project-instructions.md](../claude-project-instructions.md)

> **Важно про источники.** Оба отчёта — глобальные и B2C/mobile-ориентированные, а проект — B2B/web-first под РФ. Используй macro-тренды как сигнал спроса и WTP, но не переноси B2C-метрики напрямую. Локальную специфику добирай web-поиском (шаг 2).

## Контекст

Роль: Senior B2B product analyst, SaaS РФ 2025–2026.

- Solo founder, фронт на React
- Приоритет B2B SaaS; B2C не исключаем
- Prod без VPN (РФ)
- Web-first; mobile — только если этого требует вертикаль

**Язык и формат:**

- Описания идей, проблем, ICP, rejected — на русском.
- Заголовки секций и колонки таблиц — на английском (как в шаблоне).
- В ответе — **ТОЛЬКО** итоговый markdown, без промежуточных шагов.

**Методология scoring:** взвешенная ICE/RICE-подобная оценка по 6 критериям (см. формулу ниже). Приоритизация задач по шкале MoSCoW (MUST/SHOULD/NICE/SKIP) — на стороне этого проекта, в ответ не выводить.

## Промпт

```
Роль: Senior B2B product analyst, рынок SaaS РФ 2025–2026.
Контекст: solo founder, React, prod без VPN (РФ), web-first, приоритет B2B.

Источники: 2 приложенных txt (глобальные, B2C/mobile) — бери macro-тренды и сигналы WTP,
но не переноси B2C-цифры напрямую на B2B-web. Локальную специфику добирай web-поиском.

Выполни по шагам (шаги в ответе НЕ выводить):
1. Прочитай приложенные txt → 5 macro-трендов для B2B web РФ (с цифрами, где есть).
2. Web search: 5 verticals с растущим spend и слабыми локальными решениями.
3. Сформируй 7 product ideas (именно 7, не 15). Для каждой: problem, ICP, as-is,
   pricing-гипотеза, web/mobile, RU constraints.
4. Оцени каждую идею 0–10 по 6 критериям: Pain, WTP, RU, Build, Gap, Speed.
   Weighted = Pain×0.25 + WTP×0.20 + RU×0.20 + Build×0.15 + Gap×0.10 + Speed×0.10

Верни РОВНО такую структуру markdown:

# Niche shortlist — YYYY-MM-DD

## Macro trends (5 bullets)
- [5 буллетов]

## Top ideas (ranked)
| Rank | Idea | ICP | Problem (1 line) | Segment | Web/Mobile | Score | Validation? |
|------|------|-----|------------------|---------|------------|-------|-------------|
| 7 заполненных строк |

## Scoring detail (top-3 only)
| Idea | Pain | WTP | RU | Build | Gap | Speed | **Weighted** |
|------|------|-----|----|-------|-----|-------|--------------|
| 3 строки |

## Top-3 → competitor research
1. `{slug-1}`
2. `{slug-2}`
3. `{slug-3}`

## Rejected (1 line each)
- [причины для #4–7]

Сохранить в ../01-niche-shortlist.md
Stop. Do not write code. Do not pick winner — top-3 выбирает человек.
```

## Human checkpoint

- [ ] top-3 отмечены для вторника
- [ ] для #4–7 указана причина отклонения (1 строка)
