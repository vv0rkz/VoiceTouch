# VoiceTouch — карта проекта

> Магистерская ВКР «**Стартап как диплом**». Продукт: **VoiceTouch** — Android-приложение голосового управления любым приложением на естественном **русском** языке, **офлайн**, через Accessibility Service. **Командный** проект: идею инициировал Ленар (отходит), автор диплома ведёт продукт и разработку. Диплом стоит на валидации продукта + **тестируемой moat-гипотезе** (RU-язык + офлайн-приватность + accessibility-ниша + first-mover-окно).

## Навигация (3 входа)

| Куда | Зачем |
|------|-------|
| [research/README.md](research/README.md) | диплом-исследование: продукт, рынок, конкуренты, экономика, критерии |
| [development/README.md](development/README.md) | продукт: спека, стек, релизы, валидация, custdev |
| [research/product/voicetouch.md](research/product/voicetouch.md) | **точка входа в продукт** (one-liner, сегмент, moat-гипотеза, риски) |

## Структура

```
NO_NAME_PROJECT/               ← корень проекта
├── README.md                  ← этот файл (карта)
├── research/                  ← диплом-исследование (только VoiceTouch)
│   └── product/    (voicetouch · market · unit-economics · constraints · diploma-criteria · course-requirements)
├── development/               ← продукт
│   ├── docs/       (VOICETOUCH-SPEC · ARCHITECTURE · ANALYTICS-PLAN)
│   ├── notes/      (custdev-log)
│   └── projects/   (voicetouch-app/ = Android-код · landing/ = лендинг)
├── archive/                   ← ВСЁ прежнее как история: reins/ (продукт) · discovery/ · attempts/ · _method/ (поиск ниши)
└── assets/
    ├── VOICE_TOUCH/           ← входы VoiceTouch (продуктовый документ, JTBD, гипотезы, xlsx-модели, лендинг)
    └── sources/               ← курсы, критерии диплома, отчёты
```

## Ключевые документы

- [research/product/voicetouch.md](research/product/voicetouch.md) — продукт + moat-гипотеза + команда + риски
- [research/product/market.md](research/product/market.md) — рынок (TAM/SAM/SOM) + конкуренты (матрица) + УТП
- [development/docs/VOICETOUCH-SPEC.md](development/docs/VOICETOUCH-SPEC.md) — спека (30 user stories / features / releases / guardrails)
- [development/docs/ARCHITECTURE.md](development/docs/ARCHITECTURE.md) — on-device тех-граф + стек
- [research/product/unit-economics.md](research/product/unit-economics.md) — экономика (trial→подписка, LTV/CAC, честный вывод)
- [development/docs/ANALYTICS-PLAN.md](development/docs/ANALYTICS-PLAN.md) — метрики / воронка / PMF
- [development/notes/custdev-log.md](development/notes/custdev-log.md) — custdev (9 гипотез, интервью с ОВЗ)

## 📋 Мастер-чеклист (что сделано / надо)

Легенда: ✅ сделано · 🟡 частично · ⬜ надо.

**Фаза A — Исследование и определение продукта** ✅ _(закрыта)_
- ✅ Продукт выбран — VoiceTouch (командный, идея Ленара → ведёт автор) → [voicetouch.md](research/product/voicetouch.md)
- ✅ JTBD + сегменты + приоритизация → [assets/VOICE_TOUCH](assets/VOICE_TOUCH)
- ✅ Рынок + конкуренты (матрица 5 осей + ReviewInsight 3300+ отзывов) + УТП → [market.md](research/product/market.md)
- ✅ Ресёрч спроса (Вордстат/Trends/SEMRush): поиск не канал, канал = ОВЗ-сообщества → [market.md](research/product/market.md) §3
- ✅ Требования (30 user stories / features / releases) → [VOICETOUCH-SPEC.md](development/docs/VOICETOUCH-SPEC.md)
- ✅ Юнит-экономика (trial→подписка, 3 сценария, LTV/CAC ≈3,6) → [unit-economics.md](research/product/unit-economics.md)
- ✅ Стек + архитектура (on-device, без сервера) → [constraints.md](research/product/constraints.md) · [ARCHITECTURE.md](development/docs/ARCHITECTURE.md)
- ✅ План аналитики (воронка / retention / PMF) → [ANALYTICS-PLAN.md](development/docs/ANALYTICS-PLAN.md)

**Фаза B — Валидация** 🟡 _(текущее — «остановились на лендингах»)_
- 🟡 Custdev проблемы: 4 реальных интервью (CustDev_2) — сильный сигнал H1/H3/H6 → [custdev-log.md](development/notes/custdev-log.md)
- 🟡 Добор custdev до N=8–12 (H4 фраза-vs-команды — не проверена, офлайн/приватность, каналы)
- 🟡 **Лендинг сверстан** → нужен **трафик из ОВЗ-сообществ + замер WTP (H8)** → [landing/voicetouch/](development/projects/landing/voicetouch/)

**Фаза C — Прототип** 🟡
- ✅ R0 (discovery) · ✅ R1 (on-device прототип: голос → действие, песочница)
- ⬜ R2 — каталог функций поверх реальных приложений + подтверждение критичных действий

**Фаза D — Пилот и вывод** ⬜
- ⬜ R3 — пилот 10 пользователей → NPS/retention/Trial→Paid → PMF-вывод
- ⬜ Юнит-экономика v2 (реальные данные + дов. интервалы)

**Фаза E — Текст ВКР** ⬜
- ⬜ Главы из research/ + development/ (≥20 источников — уже копятся)

> ⏭ **Сейчас на очереди:** Фаза B — трафик на лендинг + замер WTP, параллельно добор custdev. Билд R2 — по сигналу валидации, не по умолчанию.
> Прежний поиск ниши и продукт-кандидат Reins сохранены как история → [archive/](archive/README.md).
