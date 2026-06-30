# OVERVIEW — карта проекта

> Живой top-level документ: что это, как связаны части, какие решения и почему. Навигация по фазам — через [research/README.md](research/README.md) и [development/README.md](development/README.md).

Проект: **3-Week Product Sprint** — валидация B2B SaaS под рынок РФ (prod без VPN), solo founder, React, research-first.

- Календарь по дням: [SPRINT.md](SPRINT.md)
- Research-карта (Неделя 1): [research/README.md](research/README.md)
- Development-карта (Недели 2–3): [development/README.md](development/README.md)
- Журналы: [_meta/decision-log.md](_meta/decision-log.md) · [_meta/audit.md](_meta/audit.md)

## Идея в одну строку

За 3 недели: 7 идей → выбор ниши → валидация лендингом и cold outreach → go/no-go → MVP → 5–10 custdev-звонков, решая по данным.

## Поток (pipeline)

```mermaid
flowchart TB
  sources["assets/sources/"] --> method["research/_method/ (промпты)"]
  method --> niche["research/01-niche-shortlist.md"]
  niche --> comp["research/attempts/ (по нише)"]
  comp --> winner["research/03-winner.md"]
  winner --> landing["development/projects/validation/ (лендинг)"]
  landing --> gate["research/08-experiment-log.md (go/no-go)"]
  gate -->|GO| spec["development/.../SPEC.md"]
  spec --> product["development/projects/product/ (MVP)"]
  product --> custdev["development/notes/custdev-log.md"]
```

## Структура репозитория

| Путь | Что внутри |
|------|-----------|
| [research/](research/) | Неделя 1: `_method/` (промпты+гайды) · `01-niche-shortlist` · `attempts/` · `03-winner`…`08` · `constraints/` |
| [development/](development/) | Недели 2–3: `prompts/` · `projects/` (validation+product) · `notes/` |
| [assets/](assets/) | исходные материалы для research (read-only) |
| [_meta/](_meta/) | журналы: decision-log, audit |
| [SPRINT.md](SPRINT.md) | чеклист спринта по дням |

## Приоритизация

Шкала **MoSCoW**: `{score} {VERDICT}` — **MUST ≥90 · SHOULD 70–89 · NICE 40–69 · SKIP ≤39**. Идеи оцениваются взвешенной **ICE/RICE-подобной** формулой.

## Ключевые решения и почему

| Область | Выбор | Почему | Источник |
|---------|-------|--------|----------|
| Рынок | B2B SaaS, РФ, prod без VPN | solo founder, путь к первым ₽ | [research/03-winner.md](research/03-winner.md) |
| Form factor | Web responsive | один React-фронт, B2B-дефолт | [research/constraints/form-factor.md](research/constraints/form-factor.md) |
| Хостинг | Timeweb / Selectel | работает в РФ без VPN, managed Postgres | [research/constraints/ru-vpn-checklist.md](research/constraints/ru-vpn-checklist.md) |
| БД | PostgreSQL (managed) | стандарт B2B, есть в RU-облаках | [research/constraints/tech-stack.md](research/constraints/tech-stack.md) |
| Auth | Yandex ID + JWT / email | RU-friendly; Clerk/Supabase отклонены | [research/constraints/ru-vpn-checklist.md](research/constraints/ru-vpn-checklist.md) |
| Лиды (валидация) | Tally → TG | быстро, без ops | [_meta/decision-log.md](_meta/decision-log.md) |
| Аналитика | Yandex Metrika | RU-доступность | [development/notes/analytics-events.md](development/notes/analytics-events.md) |
| Платежи | Waitlist на спринте | YooKassa после ≥3× «заплатил бы» | [research/07-unit-econ.md](research/07-unit-econ.md) |
| AI-стек | Claude (research) + Perplexity (fact-check) + Cursor (код) | разделение ролей | [_meta/decision-log.md](_meta/decision-log.md) |

Сквозной констрейнт — **«работает в РФ без VPN»** — отсекает Clerk, Supabase Auth, Stripe, Vercel-as-prod (см. [constraints/ru-vpn-checklist.md](research/constraints/ru-vpn-checklist.md)).

## Какие исследования рынка проверяем

| Источник | Тип | Где | Caveat |
|----------|-----|-----|--------|
| `mobile-app-trends-2026.txt` · `state-of-subscription-apps-2025.txt` | глобальные отчёты | [research/_method/01-niche.md](research/_method/01-niche.md) | B2C/mobile — macro осторожно |
| `unit-economics-practice-1-5.txt` | RU-курс | [research/_method/02b-market-data.md](research/_method/02b-market-data.md) | метод; данные собираешь руками |
| Вордстат · SimilarWeb · Директ · Mobbin | живые данные (браузер) | [research/_method/02b-market-data.md](research/_method/02b-market-data.md) | 🧑 ручной сбор |
| web search (vc.ru, Habr, otzovik, G2) | живые данные | [research/_method/02a-competitors.md](research/_method/02a-competitors.md) | fact-check через Perplexity |

## Текущий статус

| Этап | Статус |
|------|--------|
| Каркас, промпты, шаблоны | готово |
| 01 niche-shortlist | ✅ готово (top-3 выбраны) |
| 02 attempts | ❌ 11 done, все CLOSED/слабые. Сильного moat соло не нашлось. Дрейф 09–12 откатан (12 удалена) |
| winner → go/no-go | ❌ winner снят (маркировка: mobile-скан vs web-only + free-инкумбент). Поиск продолжается по [research/02-search-brief.md](research/02-search-brief.md) |
| Development (Недели 2–3) | каркас + roadmap готовы, ждёт go/no-go |

Детали research-статуса: [research/SUMMARY.md](research/SUMMARY.md).
