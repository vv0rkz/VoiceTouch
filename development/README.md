# 🛠 Development — продукт (VoiceTouch)

> Сборка и валидация VoiceTouch — Android-приложения голосового управления любым приложением (естественный русский, офлайн, через Accessibility Service). Спека и стек готовы; R0 (discovery) и R1 (on-device прототип) закрыты.

## Где что лежит

```
development/
├── projects/
│   ├── product/docs/
│   │   ├── VOICETOUCH-SPEC.md   ← спека: user stories / features / releases / guardrails
│   │   ├── ARCHITECTURE.md      ← on-device тех-граф + рейтинг стека
│   │   └── ANALYTICS-PLAN.md    ← подписочная воронка / метрики / PMF
│   └── validation/
│       ├── _template/           ← шаблон лендинга
│       └── voicetouch/          ← лендинг VoiceTouch (тест WTP)
└── notes/
    └── custdev-log.md           ← интервью с ОВЗ-аудиторией (валидация проблемы)
```

## Спека и стек

- **Спека:** [projects/product/docs/VOICETOUCH-SPEC.md](projects/product/docs/VOICETOUCH-SPEC.md) (30 user stories → [02_user_stories.xlsx](../assets/VOICE_TOUCH/02_user_stories.xlsx)).
- **Стек:** [../research/product/constraints.md](../research/product/constraints.md) — Kotlin/Android · Accessibility Service · overlay · **on-device STT** · **FunctionGemma 270МБ / Gemma 3n E2B** (function-calling) · Android TTS · RuStore/Play Billing + RevenueCat · Firebase. **Без сервера** — весь inference на устройстве.
- **Архитектура:** [projects/product/docs/ARCHITECTURE.md](projects/product/docs/ARCHITECTURE.md).

## Путь (релизы)

| Релиз | Содержание | Статус |
|---|---|---|
| **R0** | Discovery: JTBD, 9 гипотез, custdev, лендинг, рынок, юнит-экономика | ✅ Done |
| **R1** | On-device прототип: онбординг, офлайн-модель, песочница (Wi-Fi/Bluetooth/будильник), естественный язык через function-calling | ✅ Done |
| **R2** | Каталог функций поверх реальных приложений (открыть app / tap / прокрутка / звонок / уведомления) + подтверждение критичных действий + отмена | ⬜ Backlog |
| **R3** | Пилот 10 пользователей + 14-дн триал + подписка + RuStore | ⬜ Backlog |
| **R4** | Английский язык, ASO, партнёрства с ОВЗ-сообществами, B2B-пилот | ⬜ Backlog |

> ⏭ **Сейчас:** лендинг сверстан («остановились на лендингах») → трафик из ОВЗ-сообществ → замер WTP (H8) → пилот R3. Билд R2 в полном объёме — по сигналу валидации.

Карта проекта: [../README.md](../README.md) · Research: [../research/README.md](../research/README.md) · Прежний продукт (Reins): [../archive/README.md](../archive/README.md)
