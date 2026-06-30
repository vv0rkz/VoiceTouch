# Outline презентации (Gamma)

> Послайдовый каркас под [Gamma](https://gamma.app). Каждый слайд = заголовок + тезисы. Текст на русском, термины — EN. Картинки/диаграммы — по желанию (mermaid из [OVERVIEW.md](OVERVIEW.md) можно пересобрать визуалом).

**Как использовать:** скопировать этот файл целиком в Gamma («Paste in text» / import) — каждый `## Слайд` станет отдельной страницей. Цифры и факты подтянуть из [research/](research/) после прохождения спринта.

---

## Слайд 1 — Титул

- **3-Week Product Sprint** — от идеи до валидированного MVP за 3 недели
- B2B SaaS · рынок РФ · solo founder · research-first
- Подзаголовок: «решения по данным, а не по интуиции»

## Слайд 2 — Проблема / зачем спринт

- Solo founder легко 3 месяца строить продукт, который никому не нужен
- Нужен дешёвый и быстрый способ проверить спрос до написания кода
- Ограничение рынка: всё должно работать **в РФ без VPN**

## Слайд 3 — Метод (как устроен спринт)

- Неделя 1 — research → выбор ниши → лендинг → go/no-go
- Неделя 2 — MVP (core flow на public URL)
- Неделя 3 — 5–10 custdev-звонков → инсайты
- Приоритеты по MoSCoW: MUST / SHOULD / NICE / SKIP

## Слайд 4 — Какие исследования рынка проверили

- 2 глобальных отчёта (mobile trends, subscription apps) — macro-спрос и WTP
- RU-курс по unit-экономике — для pricing и юнитов
- **Лекция 6 (инструменты PO):** Вордстат → SimilarWeb → Директ CPC → Mobbin → прототип (Plan A/B)
- Живой web-research: конкуренты (vc.ru, Habr, otzovik, G2)
- **Вывод-предупреждение:** глобальные отчёты B2C/mobile → переносим на B2B-web осторожно
- _(цифры из [winner.md](research/03-winner.md) § Demand, [unit-econ-snapshot.md](research/07-unit-econ.md) § Data sources)_

## Слайд 4b — Откуда цифры в unit-econ (не из головы)

- **Спрос:** Яндекс.Вордстат — частотность, интент, сезонность
- **Каналы:** SimilarWeb — organic / paid / social / direct у конкурентов
- **CAC:** Яндекс.Директ прогноз CPC ÷ CR из отчётов
- **UI:** Mobbin-референсы → Plan A (Cursor) или Plan B (Lovable / Artifacts)
- Гайд: [06-market-data-grounding.md](research/_method/02b-market-data.md)

## Слайд 5 — Воронка идей (funnel)

- 7 идей → scoring (ICE/RICE-подобный: Pain, WTP, RU, Build, Gap, Speed) → top-3
- top-3 → competitor research → winner
- _(вставить реальную таблицу из [niche-shortlist.md](research/01-niche-shortlist.md))_

## Слайд 6 — Winner (выбранная ниша)

- One-liner: {ICP} теряет {X} из-за {problem} → {product} даёт {result}
- ICP, ценовая гипотеза, почему она, а не #2
- _(из [winner.md](research/03-winner.md))_

## Слайд 7 — Конкуренты и наш gap

- Таблица 5–10 игроков: RU?, pricing, сильные/слабые стороны
- Top-3 gap с цитатами пользователей
- Positioning hook: «Мы — … для … в отличие от …»

## Слайд 8 — Какие проблемы встретились на пути

- Источники B2C/mobile vs продукт B2B/web — риск неверных выводов
- Констрейнт «РФ без VPN» отсекает привычный стек (Clerk, Supabase, Stripe, Vercel-prod)
- Соблазн усложнить (n8n, платежи, тесты) до первого подтверждённого спроса
- Навигация/документация: легко утонуть в файлах без карты проекта

## Слайд 9 — Что выбрали и почему: архитектура

```mermaid
flowchart LR
  user["Пользователь (РФ)"] --> fe["Next.js / Vite + React + shadcn"]
  fe --> auth["Yandex ID + JWT"]
  fe --> api["API routes"]
  api --> db["PostgreSQL (managed)"]
  fe --> metrika["Yandex Metrika"]
  host["Timeweb / Selectel"] --- fe
  host --- db
```

- Frontend: Next.js 15 / Vite + React, shadcn + Tailwind
- Всё хостится в РФ (Timeweb/Selectel), работает без VPN

## Слайд 10 — Что выбрали и почему: БД и сервисы

- **БД: PostgreSQL (managed)** — стандарт B2B, есть в RU-облаках; SQLite отклонён (serverless mismatch)
- **Auth: Yandex ID / email** — Clerk и Supabase Auth отклонены (VPN-риск)
- **Лиды: Tally → TG** — быстро; n8n отложен (15 SKIP) до >10 лидов/день
- **Платежи: waitlist** → YooKassa только после ≥3× «заплатил бы»
- **Аналитика: Yandex Metrika** (не Clarity/GA4)

## Слайд 11 — Валидация: лендинг + outreach

- **Plan A:** Static HTML / Cursor → `projects/validation/` + Tally
- **Plan B (fallback):** Lovable / Claude Artifacts — быстрый URL для демо
- Cold outreach 30–50 (uni-lite: 10–15), тон «The Mom Test»
- Каналы: из SimilarWeb § Traffic + TG, vc.ru, Habr Career

## Слайд 12 — Go / No-Go gate

- Полный трек: ≥3 leads · ≥2 «когда будет?» · 7/10 confidence · pivot
- **uni-lite:** ≥1–2 отклика или честный PIVOT + § Защита кейса в experiment-log
- Без GO — MVP не начинаем (экономим 2 недели)
- _(из [experiment-log.md](research/08-experiment-log.md))_

## Слайд 13 — MVP и custdev

- Один core flow E2E на public RU URL
- 5–10 demo-звонков → top-3 инсайта
- _(из [custdev-log.md](development/notes/custdev-log.md))_

## Слайд 14 — Итоги и решение

- Что сработало / что урезать в следующий раз (из [sprint-retro.md](development/notes/sprint-retro.md))
- Финал: **GO / PIVOT / STOP** + следующий шаг
- AI-стек как мультипликатор: Claude (research) + Perplexity (проверка) + Cursor Agent (код)
