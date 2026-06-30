# Промпт 02 — Competitors deep + light (вторник)

> **95 MUST** deep · **45 NICE** light ×2

## Как применять

|                    |                                                                                                     |
| ------------------ | --------------------------------------------------------------------------------------------------- |
| **Где запускать**  | **Claude** (Project или чат) + web search                                                           |
| **Что приложить**  | [niche-shortlist.md](../01-niche-shortlist.md) — niche #1: `{NAME}`, `{slug}` из top-3 |
| **Куда сохранить** | [../attempts/{slug}.md](../attempts/) — создать файл по slug        |
| **Проверка**       | **Perplexity** — fact-check pricing URLs после черновика Claude                                      |
| **Cursor**         | вставить markdown в `../attempts/{slug}.md`                                             |
| **После Claude**   | [02b-market-data.md](02b-market-data.md) блок 2 — § Traffic вручную (вторник)       |

Light (#2, #3): тот же flow, optional — отдельный файл `{slug}.md` на каждую нишу.

Сводка: [prompts/README.md](../README.md)

> **Где искать RU-конкурентов и отзывы:** каталоги (Habr, vc.ru, Roman'ы/«Стартап-каталог», Product Radar), отзывы (otzovik.com, T—Ж, comments на vc.ru/Habr), pricing — на сайтах продуктов, тендеры/корп-закупки (если enterprise). Глобальных, продающих в РФ, ищи на G2/Capterra. Цитаты бери дословно с указанием источника.

## Deep (#1 niche)

```
Роль: Competitive intelligence analyst.
Ниша: {NAME} · Slug: {slug}

Язык: содержание — на русском; цитаты — дословно как в источнике.
В ответе — только markdown шаблона, без промежуточных шагов.

Источники: RU-каталоги (Habr, vc.ru, Product Radar), отзывы (otzovik, T—Ж,
комментарии vc.ru/Habr), сайты продуктов (pricing), G2/Capterra (глобальные в РФ).

Шаги (в ответе не выводить):
1. Найди 5–10 игроков (RU + глобальные, продающие в РФ).
2. Таблица: Player, RU?, Pricing, ICP, Strength, Weakness, Gap.
3. Top-3 gaps с дословной цитатой + источник (vc.ru, otzovik, G2).
4. JTBD одним абзацем.
5. Positioning hook одним предложением.

Верни РОВНО:

# Competitors — {niche name} (DEEP)

Niche attractiveness: /10

| # | Player | RU? | Pricing | ICP | Strength | Weakness | Gap for us |
|---|--------|-----|---------|-----|----------|----------|------------|
| 5–10 строк |

## Top-3 gaps (with quotes)
1. **Gap:** — «цитата» (источник)
2.
3.

## JTBD summary
Клиент нанимает продукт, чтобы:

## Positioning hook (1 sentence)
Мы — … для … в отличие от … потому что …

## Traffic (SimilarWeb) — {top competitor domain}

> Заполни вручную после Claude: [02b-market-data.md](02b-market-data.md) блок 2.

| Metric | Value | Date |
|--------|-------|------|
| Total visits/mo | | |
| Organic % | | |
| Paid % | | |
| Social % | | |
| Direct % | | |
| Top country | | |
| Dominant channel → our entry | | |

File: ../attempts/{slug}.md
```

## Light (#2, #3) — optional

```
Те же поля ниши, но только LIGHT-формат:

# Competitors — {niche name} (LIGHT)

| # | Player | RU? | Pricing | ICP | Weakness | Score |
| 5 строк |

File: ../attempts/{slug}.md
Пропустить, если уверен в #1 (45 NICE).
```
