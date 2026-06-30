# Research Governance — Качество + Лимиты + Exit Gates

> Живой документ: источники информации, план по промптам, разбивка нагрузки (подписка + лимиты, не $-за-токен), exit gates, citation framework. Обновляется по ходу W1 research.
>
> **Важно про «бюджет».** Работа идёт на **подписке Claude** (Pro $20 + $20 кредитов в резерве), а не на API pay-as-you-go. Поэтому ограничение — это **лимиты сообщений (5ч/неделя) и выбор модели**, а НЕ доллары за вызов. Любые «$0.50 за промпт» из ранних черновиков — фантом, удалены.

---

## Часть 1: Source Quality Matrix

### Используемые источники (текущий статус)

| # | Источник | Тип | Качество ⭐ | Когда use | Стоимость | Caveat | Статус |
|---|----------|-----|-----------|-----------|----------|---------|--------|
| **1** | `mobile-app-trends-2026.txt` (assets/) | Макро-отчёт | ⭐⭐⭐ (глобальный сигнал) | [01] idea generation | $0 (local) | B2C/mobile ≠ B2B-web; только macro-тренды | ✅ есть |
| **2** | `state-of-subscription-apps-2025.txt` (assets/) | Макро-отчёт | ⭐⭐⭐ (WTP insights) | [01] idea scoring | $0 (local) | B2C-подписки; extrapolate осторожно | ✅ есть |
| **3** | `unit-economics-practice-1-5.txt` (assets/) | RU-курс | ⭐⭐⭐⭐⭐ (методология) | [06] market data block 1–4 | $0 (local) | Лекции → method; данные Вордстат/SimilarWeb — отдельно | ✅ есть |
| **4** | Яндекс.Вордстат | Живые данные | ⭐⭐⭐⭐ (intent-ориентирована) | [06] block 1 — demand check | $0 (free) | Только запросы РФ; seasonal учитывать | 📌 ручная работа W1 среда |
| **5** | SimilarWeb | Живые данные | ⭐⭐⭐ (estimate traffic) | [06] block 2 — competitors traffic | $0 (free tier) | Not exact; для directional check | 📌 ручная работа W1 вторник |
| **6** | Яндекс.Директ (CPC) | Живые данные | ⭐⭐⭐⭐ (RU acquisition cost) | [06] block 3 — unit-econ | $0 (free) | Только для CAC check, не для ad-spend | 📌 ручная работа W1 среда |
| **7** | Mobbin | Живые данные | ⭐⭐⭐ (UI patterns) | [05] stack-map — design patterns | $0 (free tier) | Mobile-ориентирован; web-примеры есть | ⚠️ опционально |
| **8** | vc.ru (web search) | RU-каталог | ⭐⭐⭐⭐ (RU-стартапы) | [02] competitors, [04] channels | Claude web-search | RU-centric; отзывы + pricing | 📌 Claude prompts |
| **9** | Habr / Habr Career | RU-каталог | ⭐⭐⭐⭐ (tech community) | [02] competitors, [04] channels | Claude web-search | Tech-biased; мнение разработчиков | 📌 Claude prompts |
| **10** | otzovik.com | RU-отзывы | ⭐⭐⭐⭐ (user feedback) | [02] competitors weaknesses | Claude web-search | Реальные юзеры; spam фильтровать | 📌 Claude prompts |
| **11** | Telegram чаты (профильные) | Community | ⭐⭐⭐ (insider talk) | [04] channels — холодный выход | Manual | Insider bias; только for lead gen ideas | 📌 search manually if needed |
| **12** | G2 / Capterra | Глобальный каталог | ⭐⭐⭐⭐ (глобальные в РФ) | [02] competitors — глобальные | Claude web-search | Reviews на EN; фильтр по RU-users | 📌 Claude prompts |
| **13** | Perplexity (fact-check) | Fact-checking AI | ⭐⭐⭐⭐ (verification) | ALL — cross-validation | Claude API call | Не для основного исследования; только verify | 📌 selective use |

### Потенциальные источники (если time/budget позволит)

| # | Источник | Когда полезен | Cost | Приоритет | Статус |
|---|----------|----------|------|-----------|--------|
| **14** | RB.ru / Коммерсантъ (отраслевые обзоры) | [02] post-winner глубина | free/paid | NICE | ❌ skip W1, add post-winner |
| **15** | Crunchbase (funding, market size) | [01] idea scoring — market size | free tier | NICE | ⚠️ опционально |
| **16** | Product Radar (RU-аналог PH) | [02] [04] RU-конкуренция | free | NICE | ⚠️ опционально |
| **17** | TJ.ru (тиже) — expert обзоры | [04] channels for SMB | free | NICE | ❌ skip W1 |
| **18** | LinkedIn (contact research) | [04] channels — B2B ICP profiles | free | NICE | ⚠️ опционально |

---

## Часть 2: Research Plan по Промптам (W1)

### 🟦 Промпт 01 — Niche 7 ideas (Пн, ~2 часа)

| Метрика | Значение |
|---------|----------|
| **Цель** | Сгенерировать 7 B2B SaaS идей по макро-трендам; score каждую |
| **Входные источники** | `mobile-app-trends-2026.txt` + `state-of-subscription-apps-2025.txt` + web search (RU verticals) |
| **Выходной артефакт** | [niche-shortlist.md](../01-niche-shortlist.md) — таблица с 7 идеями + Score |
| **Модель** | **Opus** (critical path — выбор ниши, ошибка стоит спринта) |
| **Ходы** | 2 хода: (1) идеи+scoring, (2) refinement если score unclear |
| **Exit gate** | "Если top-3 идей выглядят обоснованно (score MUST/SHOULD) → STOP, не искать идеальное" |
| **Ограничения** | Только B2B-friendly вертикали; РФ-работаемость проверять на этапе [06] |
| **Citation требования** | Источник каждого macro-тренда (файл + строка) + top-3 конкурирующих идей из vc.ru/Habr |

### 🟦 Промпт 02 — Competitors (Вт, ~3 часа)

| Метрика | Значение |
|---------|----------|
| **Цель** | Deep-dive на #1 нишу: 5–10 конкурентов + gaps |
| **Входные источники** | vc.ru (каталог, обзоры) + G2 (глобальные) + otzovik (отзывы) + Habr + сайты продуктов |
| **Выходной артефакт** | [competitors/{slug}.md](../attempts/) — таблица игроков + gaps + positioning |
| **Модель** | **Opus** (critical path — gaps определяют позиционирование) |
| **Ходы** | 3 хода: (1) find, (2) deep scoring, (3) gaps validation |
| **Exit gate** | "Если найдены 3+ чёткие gaps (с цитатами) и top-3 competitor mapped → STOP" |
| **Ограничения** | ТОЛЬКО цитаты из источников (дословные, с URL); не выдумывать слабые места |
| **Citation требования** | Каждый gap = прямая цитата (otzovik, vc.ru comment, G2 review) + URL + дата источника |
| **Параллель с [06]** | After Claude → ты вручную в SimilarWeb (блок 2) для traffic validation |

### 🟦 Промпт 03 — Landing Brief (Вт–Ср, ~1.5 часа)

| Метрика | Значение |
|---------|----------|
| **Цель** | Копия лендинга на основе ICP + positioning |
| **Входные источники** | [02] gaps + positioning + [06] customer insights (если W1 вторник) |
| **Выходной артефакт** | [landing-brief.md](../04-landing-brief.md) — headline + copy blocks + CTA |
| **Модель** | **Sonnet** (генерация текста по готовым данным из [02] — Opus избыточен) |
| **Ходы** | 2 хода: (1) draft copy, (2) refine if positioning unclear |
| **Exit gate** | "Если copy отражает 1–2 чёткие gaps из [02] → STOP" |
| **Ограничения** | Не писать код; только brief для Cursor/Lovable на неделю 2 |
| **Citation требования** | Gap references: линки на [02] и исходные источники (otzovik, vc.ru) |

### 🟦 Промпт 04 — Channels + Outreach (Вт–Ср, ~2 часа)

| Метрика | Значение |
|---------|----------|
| **Цель** | Карта каналов (cold outreach, organic) для W1 валидации |
| **Входные источники** | vc.ru (сообщества) + Habr Career + TG-каналы (manual) + Habr |
| **Выходной артефакт** | [outreach-templates.md](../05-channels.md) — каналы + скрипты + leads |
| **Модель** | **Sonnet** (research + шаблоны; Haiku ок для шаблонов outreach) |
| **Ходы** | 2 хода: (1) channels research, (2) template refinement |
| **Exit gate** | "Если найдены 3+ рабочих канала с контакт-инфо → STOP" |
| **Ограничения** | Только channels (не сам outreach); листы лидов собирай вручную или через Tally |
| **Citation требования** | Channel source (vc.ru page, TG-link, Habr thread) + количество потенциальных контактов |

### 🟦 Промпт 05 — Stack-map (Ср, ~1 час)

| Метрика | Значение |
|---------|----------|
| **Цель** | Tech stack для MVP: auth, DB, UI framework, deploy (РФ constraints) |
| **Входные источники** | [ru-vpn-checklist.md](../constraints/ru-vpn-checklist.md) + Mobbin (patterns) + [tech-stack.md](../constraints/tech-stack.md) existing |
| **Выходной артефакт** | Updated [tech-stack.md](../constraints/tech-stack.md) или новый блок в [SPEC.md](../../development/projects/product/docs/SPEC.md) |
| **Модель** | **Haiku** (валидация известного stack — почти механика) |
| **Ходы** | 1 ход: (claude знает constraints, просто validate stack) |
| **Exit gate** | "Если stack validated (Timeweb/Selectel + PG + React + Yandex ID) → DONE" |
| **Ограничения** | ТОЛЬКО РФ-friendly; fallback options (Selectel, vk-cloud) if Timeweb unavailable |
| **Citation требования** | Версии libs + документация links (Next.js, Tailwind, @supabase/js alternatives) |

### 🟦 Промпт 06 — Market Data Grounding (Вт–Ср, ~2.5 часа)

| Метрика | Значение |
|---------|----------|
| **Цель** | Валидация спроса (Вордстат) + конкурент-трафик (SimilarWeb) + CAC (Директ) + unit-econ |
| **Входные источники** | ТЫ в браузере: Вордстат → SimilarWeb → Директ (manual collection) |
| **Выходной артефакт** | Заполненные [winner.md](../03-winner.md) § Demand / Traffic / CAC + [unit-econ-snapshot.md](../07-unit-econ.md) |
| **Модель** | **Sonnet** для финального анализа собранных цифр. Сам сбор — 0 вызовов (ты в браузере) |
| **Ходы** | Сбор данных — руками (методология из курса). Post-collection: 1 ход на анализ |
| **Exit gate** | "Если Вордстат показывает спрос ≥200 searches/mo → CONTINUE. Если <100 → PIVOT" |
| **Ограничения** | Не покупать рекламу (TG Ads = skip); только data collection |
| **Citation требования** | Скриншоты Вордстат (query, freq, seasonal) + SimilarWeb (url, traffic est) + Директ (CPC) |

---

## Часть 3: Нагрузка и лимиты (подписка, не $)

> Ограничение на research — это **лимиты сообщений подписки** и **выбор модели**, а не доллары за вызов. Считаем в этих терминах.

### План подписки

| План | Когда нужен | Решение |
|------|------------|---------|
| **Pro $20** | Research-only (W1): промпты 01–06 — лёгкая нагрузка | ✅ **Берём это на W1** |
| **Max $100 (5×)** | Только если на W2 (кодинг MVP) реально упрёшься в лимиты | ⏸ Отложить, не платить вперёд |
| **$20 кредитов** | Аварийный резерв на пиковый день (вт/ср), если выбил лимит подписки | 🔒 Держать нетронутыми |

**Ключевой принцип:** $100 даёт *больше сообщений*, а НЕ *более умные ответы*. Качество research = правильная модель на critical path + хорошие источники. Размер подписки на это не влияет.

### Распределение модели по промптам (главный рычаг)

```
CRITICAL PATH → Opus (не экономить на уме)
├─ 01 Niche 7 ideas:      Opus   ← выбор ниши = single point of failure
└─ 02 Competitors:        Opus   ← gaps определяют позиционирование

ГЕНЕРАЦИЯ по готовым данным → Sonnet (качества хватает, дешевле по лимитам)
├─ 03 Landing brief:      Sonnet
├─ 04 Channels:           Sonnet (Haiku ок для шаблонов)
└─ 06 Market data analysis: Sonnet (сам сбор — руками, 0 вызовов)

МЕХАНИКА → Haiku (валидация известного)
└─ 05 Stack-map:          Haiku
```

### Где экономить лимиты, где нельзя

| Этап | Критичность | Где экономить лимиты | Где не экономить |
|------|----------|----------|----------|
| **01 Niche** | ⭐⭐⭐⭐⭐ CRITICAL | Local .txt вместо web-search | Opus + loop validation (2 хода min) |
| **02 Competitors** | ⭐⭐⭐⭐⭐ CRITICAL | Top-3 конкурента, не 10 | Opus + дословные цитаты |
| **03 Landing brief** | ⭐⭐⭐ HIGH | Sonnet, rough copy (polish на W2) | Positioning обоснован из [02] |
| **04 Channels** | ⭐⭐⭐ HIGH | TG-research руками, не Claude | Минимум 3 канала с lead-gen |
| **05 Stack** | ⭐⭐ MEDIUM | Haiku + existing [ru-vpn-checklist.md] | РФ-constraints — non-negotiable |
| **06 Market data** | ⭐⭐⭐⭐ CRITICAL | Сбор руками = 0 вызовов | 1 Sonnet-ход на анализ обязателен |

**Самая большая экономия — ручной сбор (06).** Вордстат/SimilarWeb/Директ ты собираешь сам за ~30 мин: это и 0 расхода лимитов, и данные качественнее, чем Claude-web-search по тем же метрикам.

### Exit Gates (правила остановки)

**Gate 1 — глубина (когда хватит ходов):**
```
ЕСЛИ (вывод выглядит обоснованным И gaps/идей ≥ 2 с источниками)
  ТО стоп
  ИНАЧЕ ещё 1 ход (потолок — указанные в Части 2 ходы на промпт: 1–3)
```

**Gate 2 — лимит (когда упёрся в потолок подписки):**
```
ЕСЛИ (выбил лимит сообщений на день)
  ТО принять текущий результат ИЛИ переключиться на ручной сбор
  (резерв $20 кредитов трогать только если день критический: вт/ср)
```

**Gate 3 — цитаты (что выкидывать):**
```
ЕСЛИ (клайм без источника)
  ТО пометить на удаление — даже если звучит правильно
  ИНАЧЕ оставить
```

---

## Часть 4: Citation Framework

### Стандарт цитирования

**Для клаймов из источников:**

```markdown
[claim statement] [source_type: source_name, URL/ref, date/context]

Примеры:
- "58% B2B компаний в РФ используют cloud" 
  [source: state-of-subscription-apps-2025.txt, стр. 45, 2024]

- "Главная боль: нет интеграции с 1С"
  [quote: otzovik.com, comment от @user123, дата 2025-06-15]
  
- "SimilarWeb показывает 15K УВ/мес на конкурента"
  [data: SimilarWeb.com, domain: competitor.ru, дата check: 2025-01-14]
```

**Для выводов (без одного источника):**

```markdown
[synthesis: источник1 + источник2 + контекст]

Пример:
- "Ниша не фрагментирована (3 основных игрока, 5-10 micro)"
  [synthesis: vc.ru catalog + G2 ranking + otzovik feedback aggregation]
```

### Citation Checklist (before submitting each prompt output)

- [ ] Каждый важный клайм (number, product name, feature) имеет источник
- [ ] Quotes — дословные, с указанием источника
- [ ] URLs кликабельные (если online source)
- [ ] Дата source (если свежесть важна)
- [ ] Не более 1 "estimated" per section (без источника)

---

## Часть 5: Output Summary Template

**По завершении W1 research все артефакты должны иметь этот блок. Цифры — фактические, заполняются по итогу (не плейсхолдеры):**

```markdown
## Sources & Data Quality Summary

**Total sources used:** ___ (___ live, ___ local files, ___ fact-check)

| Source Type | Count | Quality | Caveat |
|-------------|-------|---------|--------|
| Local files | ___ | ⭐⭐⭐⭐⭐ | — |
| Live data (Яндекс) | ___ | ⭐⭐⭐⭐⭐ | RU-only |
| Web search (Claude) | ___ | ⭐⭐⭐⭐ | Aggregated |
| RU catalogs | ___ | ⭐⭐⭐⭐ | Curation bias |
| Fact-check (Perplexity) | ___ | ⭐⭐⭐⭐ | Selective |

**Confidence (winner selection):** low / medium / high  ← словами, не выдуманный %
**Critical gaps validated:** ___ (with quotes + sources)
```

> Никаких выдуманных «88%». Confidence — словами (low/medium/high) с обоснованием. Числа источников и gaps — реальные, после сбора.

---

## Примечания

1. **Подписка ≠ API.** Лимит — это сообщения (5ч/неделя) и выбор модели, не $-за-вызов. Не считай research в долларах — считай в «сколько ходов Opus я могу себе позволить в пиковый день».

2. **Про кеширование без иллюзий.** Prompt Caching живёт **~5 минут** (TTL), помогает только внутри одной плотной сессии вопрос-ответ. «Закешировать assets на весь спринт» невозможно — между пн и ср кеш остыл в ноль. На подписке этим всё равно не управляешь напрямую.

3. **Ручная работа — главная экономия.** Вордстат, SimilarWeb, Директ собираешь сам (~30 мин): 0 расхода лимитов И данные качественнее, чем Claude-web-search по тем же метрикам.

4. **Цитаты спасают.** Клайм без источника — это weakness, даже если звучит правильно. Лучше skip, чем guess.

5. **Perplexity = страховка**, не основной инструмент. Только verify top-3 фактов (цифры, pricing).

6. **Если упёрся в лимит / спешишь** — приоритет: 01 (идеи) > 06 (спрос) > 02 (конкуренты) > 04 (каналы). 03 и 05 можно грубее / на Haiku.

7. **Цель W1** — не идеальные данные, а **decision-quality**: достаточно, чтобы выбрать нишу и сказать go/no-go.

---

**Обновляется W1 по дням: пн 01, вт 02/04/06, ср 06/03/05**
