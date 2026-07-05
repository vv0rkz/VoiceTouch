# 🛠 Development — продукт (VoiceTouch)

> Сборка и валидация VoiceTouch — Android-приложения голосового управления любым приложением (естественный русский, офлайн, через Accessibility Service). Здесь: **сам проект (код) + лендинг** в `projects/`, продуктовые доки в `docs/`, заметки в `notes/`.

## Структура

```
development/
├── docs/                 ← продуктовые доки: VOICETOUCH-SPEC · ARCHITECTURE · ANALYTICS-PLAN
├── notes/                ← custdev-log
└── projects/
    ├── voicetouch-app/   ← Android-приложение (Kotlin/Gradle, multi-module) — «VoiceAgent»
    └── landing/          ← лендинг (index.html + utm) + шаблон
```

## Проект (приложение)

- **Код:** [projects/voicetouch-app/](projects/voicetouch-app/) — нативный Android (Kotlin), модули `app · core · data{accessibility,llm,speech,tools,models,settings} · feature{dashboard,playground,settings}`. Внутренний README: [projects/voicetouch-app/README.md](projects/voicetouch-app/README.md).
- ⚠️ **Большие бинарники (модели Whisper `*.onnx`, либы `*.aar`) — не в git** (`.gitignore`), их надо до-скачать перед сборкой — см. README приложения § «Большие файлы вне git».
- On-device LLM (FunctionGemma / Gemma 3n) скачиваются **в приложении** (Settings → Модели).

## Лендинг

- [projects/landing/voicetouch/](projects/landing/voicetouch/) — рабочий `index.html` (статический, GitHub Pages) + `utm.js`. Прежний Replit-лендинг отключён.
- [projects/landing/_template/](projects/landing/_template/) — переиспользуемый шаблон fake-door.

## Доки и стек

- **Спека:** [docs/VOICETOUCH-SPEC.md](docs/VOICETOUCH-SPEC.md) (30 user stories → [../assets/VOICE_TOUCH/02_user_stories.xlsx](../assets/VOICE_TOUCH/02_user_stories.xlsx)).
- **Архитектура:** [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) (on-device, без сервера).
- **Аналитика/метрики:** [docs/ANALYTICS-PLAN.md](docs/ANALYTICS-PLAN.md).
- **Стек:** [../research/product/constraints.md](../research/product/constraints.md).
- **Custdev:** [notes/custdev-log.md](notes/custdev-log.md).

## Путь (релизы)

| Релиз | Содержание | Статус |
|---|---|---|
| **R0** | Discovery: JTBD, 9 гипотез, custdev, лендинг, рынок, юнит-экономика | ✅ Done |
| **R1** | On-device прототип: онбординг, офлайн-модель, песочница, естественный язык → действие | ✅ Done |
| **R2** | Каталог функций поверх реальных приложений + подтверждение критичных действий + отмена | 🟡 в коде (частично) |
| **R3** | Пилот 10 пользователей + 14-дн триал + подписка + RuStore | ⬜ Backlog |
| **R4** | Английский язык, ASO, партнёрства с ОВЗ-сообществами, B2B-пилот | ⬜ Backlog |

> ⏭ **Сейчас:** приложение (R1) в репозитории, лендинг сверстан → трафик из ОВЗ-сообществ → замер WTP (H8) → пилот R3.

Карта проекта: [../README.md](../README.md) · Research: [../research/README.md](../research/README.md) · Прежний продукт (Reins): [../archive/README.md](../archive/README.md)
