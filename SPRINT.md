# Чеклист спринта

3-Week Product Sprint (RU, B2B SaaS, React).  
**Формат:** `{score} {VERDICT} — пояснение` · MUST ≥90 · SHOULD 70–89 · NICE 40–69 · SKIP ≤39

Материалы: [assets/sources/](assets/sources/) · Обзор проекта: [OVERVIEW.md](OVERVIEW.md) · План спринта (этот файл)

---

## Как пользоваться

| Слой              | Где                                       | Инструмент            | Зачем                          |
| ----------------- | ----------------------------------------- | --------------------- | ------------------------------ |
| **Календарь**     | этот файл (SPRINT.md)                     | —                     | когда что делать               |
| **Как делать**    | [research/_method/](research/_method/) | **Claude**            | промпт — скопировать в Claude, |
| **Куда записать** | [research/](research/)                        | **Cursor** (редактор) | вставить ответ в шаблон        |
| **Код**           | [projects/](development/projects/)                 | **Cursor Agent**      | лендинг (чт), MVP (нед 2)      |

Карта промптов и «куда заводить»: [индекс промптов](research/_method/prompts-index.md)

**28 блоков ≠ 28 MD.** Большинство SKIP или влиты в один файл. Нужно ~11 шаблонов + промпты.

---

## Неделя 1 — по дням

### Понедельник — Market

Промпт: [01-niche.md](research/_method/01-niche.md)

- [ ] **98 MUST** — 7 идей + scoring → [niche-shortlist.md](research/01-niche-shortlist.md)
- [ ] **92 MUST** — top-3 для competitor day (в niche-shortlist)
- [ ] **47 NICE** — macro trends (5 bullets в shortlist, optional)

**Результат дня:** заполнен [niche-shortlist.md](research/01-niche-shortlist.md), top-3 отмечены.

### Вторник — Competitors

Промпт: [02a-competitors.md](research/_method/02a-competitors.md) · гайд: [02b-market-data.md](research/_method/02b-market-data.md) блок 2

- [ ] **95 MUST** — competitors deep → [competitors/{slug}.md](research/attempts/) _(папку `research/attempts/` создаёшь во вторник)_
- [ ] **83 SHOULD** — SimilarWeb traffic top-1–2 → `competitors/{slug}.md` § Traffic
- [ ] **45 NICE** — light #2, #3 (skip если уверен в #1)

**Результат дня:** [competitors/{slug}.md](research/attempts/) по идее #1 — pricing, gaps, positioning, **channel mix** для channels day.

### Среда — Decisions

Промпты: [03-landing-brief](research/_method/04-landing-brief.md) · [04-channels-outreach](research/_method/05-channels.md) · [05-stack-map](research/_method/06-stack-map.md) · гайд: [02b-market-data.md](research/_method/02b-market-data.md)

- [ ] **97 MUST** — winner → [winner.md](research/03-winner.md)
- [ ] **85 SHOULD** — Вордстат по winner → `winner.md` § Demand
- [ ] **80 SHOULD** — tech stack RU → [tech-stack.md](research/constraints/tech-stack.md)
- [ ] **79 SHOULD** — stack-map v1 → [stack-map.md](research/06-stack-map.md)
- [ ] **81 SHOULD** — CPC/CTR/CR → CAC → [07-unit-econ.md](research/07-unit-econ.md) § Data sources
- [ ] **78 SHOULD** — unit-econ-snapshot → [07-unit-econ.md](research/07-unit-econ.md)
- [ ] **76 SHOULD** — Mobbin refs 3–5 → [landing-brief.md](research/04-landing-brief.md) § UI references
- [ ] **75 SHOULD** — landing-brief → [landing-brief.md](research/04-landing-brief.md)
- [ ] **74 SHOULD** — landing-teardown — секция в landing-brief или experiment-log
- [ ] **72 SHOULD** — ru-vpn-checklist → [ru-vpn-checklist.md](research/constraints/ru-vpn-checklist.md)
- [ ] **45 NICE** — Plan B прототип (Lovable / Claude Artifacts) → `landing-brief.md` § Prototype tracks
- [ ] **38 SKIP** — form-factor ADR («Web» в winner)

**Результат дня:** [winner.md](research/03-winner.md) + [stack-map](research/06-stack-map.md) + [landing-brief](research/04-landing-brief.md) готовы к четвергу; unit-econ **на данных**, не из головы; Plan B URL если успел.

### Четверг — Landing

- [ ] **97 MUST** — landing live (Plan A) → [projects/validation/{slug}/](development/projects/validation/_template/) · **Cursor Agent**
- [ ] **96 MUST** — Tally / form → TG · вручную [tally.so](https://tally.so) (регистрация и форма — сегодня, не д0)
- [ ] **48 NICE** — Metrika + UTM (<10 visits ok skip) · промпт [dev/02-analytics-ru](development/prompts/02-analytics.md) в Cursor Agent
- [ ] **52 NICE** — 1–2 screen-share custdev (PO-стиль) → [experiment-log](research/08-experiment-log.md)

**Результат дня:** live URL (Plan A **или** Plan B к обеду) + Tally встроена, URL в [experiment-log](research/08-experiment-log.md).

**Триггер Plan B:** если Plan A не live к обеду → outreach на Plan B URL из `landing-brief.md`.

### Пятница–суббота

- [ ] **96 MUST** — cold outreach 30–50 → [05-channels.md](research/05-channels.md) _(uni-lite: 10–15 — см. ниже)_
- [ ] **77 SHOULD** — experiment-log → [experiment-log.md](research/08-experiment-log.md)
- [ ] **52 NICE** — screen-share custdev 2–3 → experiment-log / [custdev-log.md](development/notes/custdev-log.md)
- [ ] **17 SKIP** — TG Ads

**Результат дня:** 30–50 сообщений отправлено (или 10–15 в uni-lite), цифры (sent / replies) в experiment-log.

### Воскресенье

- [ ] **99 MUST** — go/no-go gate → [experiment-log.md](research/08-experiment-log.md)

**Go (достаточно одного):** ≥3 leads · ≥2 «когда будет?» · 7/10 confidence + gaps · pivot записан

**Результат дня:** решение **GO / PIVOT / STOP** в experiment-log. Без GO — MVP не начинаем. Заполни § **Защита кейса** при PIVOT или для презентации.

---

## Plan A / Plan B (лендинг)

| Track | Инструмент | Когда | Артефакт |
|-------|------------|-------|----------|
| **Plan A** | Cursor Agent → `projects/validation/` | четверг | prod URL в git |
| **Plan B** | Lovable / Claude Artifacts | среда вечер (45 NICE) | URL в `landing-brief.md` § Prototype tracks |

Гайд: [02b-market-data.md](research/_method/02b-market-data.md) блоки 4–5.

| Сигнал | Действие |
|--------|----------|
| Чт, Plan A не live к обеду | outreach на Plan B URL |
| <2 replies из 15 при сильном оффере | 2–3 screen-share custdev |
| Вордстат «спрос не тот» | PIVOT нишу до outreach |
| ≥3 leads на Plan B без prod | GO; Cursor догоняет в нед 2 |

---

## Режим uni-lite (зачёт / универ)

Не заменяет полный трек — **смягчает пороги**. Без поездок и питчей.

| Полный спринт | uni-lite |
|---------------|----------|
| outreach 30–50 | **10–15** (TG, знакомые) |
| go/no-go ≥3 leads | **≥1–2 отклика** или честный **PIVOT** |
| custdev 5–10 (нед 3) | **3–5** Zoom из дома; можно чт–сб |
| MVP нед 2 MUST | **SHOULD** — прототип + roadmap в SPEC достаточно |
| Lecture 6 SHOULD | рекомендуются для защиты, не блокируют зачёт |

**MUST для зачёта:** niche-shortlist, competitors deep, winner, unit-econ (частично с данными), **любой live URL** (Plan A или B), experiment-log + go/no-go, [PRESENTATION-OUTLINE.md](PRESENTATION-OUTLINE.md) в Gamma.

---

## Неделя 2 — по шагам

- [ ] **99 MUST** — core flow E2E → [projects/product/](development/projects/product/)
- [ ] **95 MUST** — deploy public URL
- [ ] **88 SHOULD** — PostgreSQL + host RU (if multi-user)
- [ ] **77 SHOULD** — SPEC.md → [SPEC.md](development/projects/product/docs/SPEC.md) · промпт [01-spec-interview](development/prompts/01-spec.md)
- [ ] **76 SHOULD** — shadcn + design tokens
- [ ] **16 SKIP** — tests / arch-lint gate

**Результат недели:** working core flow на public URL, SPEC согласован.

---

## Неделя 3 — по шагам

- [ ] **94 MUST** — 5–10 demo calls → [custdev-log.md](development/notes/custdev-log.md)
- [ ] **75 SHOULD** — custdev top-3 insights (в custdev-log)
- [ ] **72 SHOULD** — Metrika events → [analytics-events.md](development/notes/analytics-events.md)
- [ ] **20 SKIP** — YooKassa
- [ ] **13 SKIP** — n8n LeadCapture
- [ ] **44 NICE** — sprint-retro → [sprint-retro.md](development/notes/sprint-retro.md)

**Результат недели:** 5–10 звонков в custdev-log, top-3 insights, MVP показан живым людям.

---

## Post-sprint (триггеры)

| Score     | Пункт           | Триггер           |
| --------- | --------------- | ----------------- |
| 88 SHOULD | YooKassa        | ≥3× «заплатил бы» |
| 15 SKIP   | CompetitorWatch | MRR               |
| 48 NICE   | Prompt audit    | MVP stable        |

---

## MUST artifacts (outputs ≥90)

1. [ ] [niche-shortlist.md](research/01-niche-shortlist.md)
2. [ ] [competitors/{winner-niche}.md](research/attempts/)
3. [ ] [winner.md](research/03-winner.md)
4. [ ] Live landing + Tally URL: **\*\***\_\_\_**\*\***
5. [ ] [experiment-log.md](research/08-experiment-log.md) + go/no-go
6. [ ] Public MVP URL: **\*\***\_\_\_**\*\***
7. [ ] [custdev-log.md](development/notes/custdev-log.md)

---

## Быстрые ссылки

| Что                | Путь                                                                 |
| ------------------ | -------------------------------------------------------------------- |
| Промпты            | [индекс промптов](research/_method/prompts-index.md)                            |
| Исходники курса    | [assets/sources/](assets/sources/)                                |
| Validation landing | [projects/validation/\_template/](development/projects/validation/_template/) |
| MVP                | [projects/product/](development/projects/product/)                            |
| Outreach           | [05-channels.md](research/05-channels.md)                |
