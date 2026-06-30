# Гайд 06 — Market data + прототип (Лекция 6)

> **83–85 SHOULD** (вт–ср) · **45 NICE** Plan B прототип · ручная работа в браузере

Источник курса: [unit-economics-practice-1-5.txt](../../assets/sources/unit-economics-practice-1-5.txt) (стр. 2946–3266, финальное задание 3213–3240, чеклист 3242–3266).

## Как применять

|                    |                                                                                                      |
| ------------------ | ---------------------------------------------------------------------------------------------------- |
| **Где**            | **Ты** в браузере (Claude не подставляет цифры Вордстата/SimilarWeb)                                 |
| **Когда**          | **Вторник** — блок 2; **Среда** — блоки 1, 3, 4; **Среда вечер** — блок 5 (optional)                 |
| **Вход**           | [winner.md](../03-winner.md), [competitors/{slug}.md](../attempts/)  |
| **Куда записать**  | секции в winner, competitors, unit-econ-snapshot, landing-brief (см. ниже)                           |
| **Cursor**         | вставить цифры в md-шаблоны после сбора                                                              |

Сводка: [prompts/README.md](../README.md) · календарь: [notes/SPRINT.md](../../SPRINT.md)

**CPC из Директа** — для unit-econ sanity-check, **не** для закупки трафика (TG Ads = **17 SKIP** на спринте).

---

## Блок 1 — Спрос: Яндекс.Вордстат (~15 мин, среда)

**Когда:** после выбора winner (среда).

1. Открой [wordstat.yandex.ru](https://wordstat.yandex.ru)
2. Введи 3–5 запросов по winner-нише
3. Зафиксируй в [winner.md](../03-winner.md) § **Demand (Wordstat)**:

| Query | Freq/mo | Seasonal? | Top region | Intent OK? |
|-------|---------|-----------|------------|------------|
| | | | | |

**Verdict:** есть спрос / нет спроса / спрос не тот

**Ловушка интента:** запрос выглядит целевым, но люди ищут другое (пример курса: «каолиновая вата для дымохода»). Всегда проверяй интент.

**Триггер PIVOT:** verdict «нет» или «не тот» → не начинай outreach, смени нишу.

---

## Блок 2 — Трафик конкурентов: SimilarWeb (~15 мин, вторник)

**Когда:** после competitors deep (вторник).

1. Открой [similarweb.com](https://www.similarweb.com) (бесплатной версии достаточно)
2. Найди 1–2 конкурента winner-ниши (домены из [competitors/{slug}.md](../attempts/))
3. Запиши в § **Traffic (SimilarWeb)** для каждого конкурента:

| Metric | Value | Date |
|--------|-------|------|
| Total visits/mo | | |
| Organic % | | |
| Paid % | | |
| Social % | | |
| Direct % | | |
| Top country | | |
| Dominant channel → our entry | | |

**Результат:** реальные данные о каналах для [04-channels-outreach](05-channels.md) и unit-econ.

### B2B fallback (если `.ru` нет в SimilarWeb)

- SEMRush / Ahrefs (free tier) — платные ключевики и CPC
- vc.ru / Habr — косвенные сигналы трафика
- Запиши: `paid N/A`, `direct + organic dominant` — честно, не выдумывай

---

## Блок 3 — Бенчмарки CPC, CTR, CR (~10 мин, среда)

**Формула курса:** `CAC = CPC ÷ сквозная конверсия`

1. **Яндекс.Директ** → [Прогноз бюджета](https://direct.yandex.ru) — 3–5 ключей по нише → CPC, CTR
2. **CR** — из отчётов (DataInsight, Statista, vc.ru) или допущение с пометкой `assumption`
3. Запиши в [unit-econ-snapshot.md](../07-unit-econ.md) § **Data sources**

| Metric | Source | Value | Date |
|--------|--------|-------|------|
| CPC paid | Yandex Direct forecast | ₽ | |
| CTR | Yandex Direct forecast | % | |
| CR landing→lead | assumption / industry report | % | |
| CAC paid | CPC ÷ CR | ₽ | |
| CAC organic | ~0 (cold outreach sprint) | | |

**Sensitivity:** если CAC paid > 3× ARPU → pivot канала (см. [niche-shortlist](../01-niche-shortlist.md) caveats).

---

## Блок 4 — Референсы UI: Mobbin (~15 мин, среда)

1. Открой [mobbin.com](https://mobbin.com) — поиск по функции, категории, платформе
2. Сохрани 3–5 скринов / ссылок в [landing-brief.md](../04-landing-brief.md) § **UI references (Mobbin)**

| Ref | Product | Pattern to copy | Link/screenshot |
|-----|---------|-----------------|-----------------|
| | | | |

**Инсайт курса:** референсы важнее промптов. AI понимает картинки, плохо — «сделай красиво».

Используй референсы в [03-landing-brief](04-landing-brief.md) и при сборке лендинга (четверг).

---

## Блок 5 — Plan B: быстрый прототип (~30 мин, среда вечер, NICE)

**Зачем:** тест конверсии UI без затрат на dev; fallback если Cursor-лендинг в четверг не успеет.

1. Возьми лучший Mobbin-референс из блока 4
2. Запусти **2–3 инструмента параллельно** (лайфхак курса), выбери лучший hero:

| Инструмент | URL | Приоритет для РФ |
|------------|-----|------------------|
| **Claude Artifacts** | [claude.ai](https://claude.ai) | **рекомендуется** — без VPN |
| **Lovable** | [lovable.dev](https://lovable.dev) | NICE — проверь доступность |
| v0.dev | [v0.dev](https://v0.dev) | optional — VPN-риск как Vercel |

3. Запиши в [landing-brief.md](../04-landing-brief.md) § **Prototype tracks** → Plan B URL

**Plan A (default):** Cursor Agent → `projects/validation/{slug}/` (четверг).

---

## Чеклист курса (сводка)

| Что | Инструмент | Артефакт |
|-----|------------|----------|
| Спрос | Яндекс.Вордстат | winner § Demand |
| Трафик конкурентов | SimilarWeb / SEMRush | competitors § Traffic |
| CPC / CTR | Прогнозаторы Директа | unit-econ § Data sources |
| CR по отрасли | DataInsight / vc.ru / assumption | unit-econ § Data sources |
| Референсы UI | Mobbin | landing-brief § UI references |
| Прототипы | Lovable / Artifacts | landing-brief § Plan B |

Теперь цифры в финмодели — не из головы, а из данных.

---

## Триггеры Plan A → Plan B

| Сигнал | Действие |
|--------|----------|
| Чт, Plan A не live к обеду | outreach на Plan B URL |
| Вордстат «спрос не тот» | PIVOT до outreach |
| ≥3 leads на Plan B без prod | GO; Cursor догоняет в нед 2 |
