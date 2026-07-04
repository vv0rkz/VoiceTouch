# Критерии диплома → карта на VoiceTouch

> Извлечено из [assets/sources/diploma-criterias.txt](../../assets/sources/diploma-criterias.txt) (рубрикатор ВКР «Стартап как диплом», фреймворк PAF). Цель: зафиксировать ПРОДУКТОВЫЕ критерии и сопоставить с продуктом [VoiceTouch](voicetouch.md). Детальная сшивка с курсами (no-code / unit-economics) → [course-requirements.md](course-requirements.md). План аналитики → [ANALYTICS-PLAN.md](../../development/projects/product/docs/ANALYTICS-PLAN.md).

## 🔑 Рамочный вывод

**Диплом оценивает ПРОЦЕСС product discovery + валидацию + экономику.** У VoiceTouch есть **тестируемая moat-гипотеза** (RU-язык + офлайн/on-device + accessibility-ниша + first-mover-окно — [voicetouch.md](voicetouch.md) § «Защищённость как гипотеза»), которую мы валидируем.
- **Честность обязательна:** окно узкое (Google Intelligent OS), экономика хрупкая (ниша мала, WTP низкий). Рубрика прямо допускает «обосновать ограниченную целесообразность» — сильный результат, если вывод доказан данными.
- **Готовые главы:** рынок/конкуренты ([market.md](market.md)), экономика ([unit-economics.md](unit-economics.md)), custdev ([custdev-log.md](../../development/notes/custdev-log.md)), требования ([VOICETOUCH-SPEC.md](../../development/projects/product/docs/VOICETOUCH-SPEC.md)).

## Карта: критерий → что нужно для VoiceTouch → статус

| Критерий диплома | Что делаем для VoiceTouch | Статус |
|---|---|---|
| Прототип для проверки гипотез | R1: on-device голос → действие через Accessibility Service (песочница + узкий каталог) | ✅ R1 done |
| Развитие в динамике (итерации) | релизы R0→R1→R2→R3→R4 (менять по фидбеку/метрикам) | ✅ дорожная карта |
| Системное исследование, валидация ПРОБЛЕМЫ | проблема «сенсорный экран — барьер при моторных ограничениях» → custdev с ОВЗ | ✅ 5–6 интервью (H1–H4/H6 подтв.) |
| Конкуренты (таблицей) + позиционирование/УТП | [market.md](market.md) — матрица 5 осей (Voice Access/Panda/Assistant/Алиса/Bixby/Tasker) + ReviewInsight (3300+ отзывов) | ✅ |
| Рынок + объём (TAM/SAM/SOM) (таблицей) | [market.md](market.md) — bottom-up РФ+СНГ и мир + ресёрч спроса (Вордстат/Trends/SEMRush) | ✅ |
| Юр-аспекты + риски | Accessibility Service disclosure (Play), **152-ФЗ** (согласие/локальная обработка), ЗоЗПП (триал/подписка), ответственность за действия (банк/госуслуги), платформенная угроза Google | 🟡 разобрано в спеке §8/§11 |
| Гипотезы на релевантных сегментах + выборки | 9 гипотез ([VOICETOUCH-SPEC.md](../../development/projects/product/docs/VOICETOUCH-SPEC.md) §3) + N=8–12 интервью (обосновать N) | 🟡 добрать до N |
| Требования (user stories, features, releases) | [VOICETOUCH-SPEC.md](../../development/projects/product/docs/VOICETOUCH-SPEC.md) — 30 US, 5 релизов | ✅ |
| Тест пользовательского + ПОКУПАТЕЛЬСКОГО интереса | лендинг + WTP (клики/заявки) → [validation/voicetouch/](../../development/projects/validation/voicetouch/) | 🟡 лендинг готов, нужен трафик |
| Продуктовые метрики + управление | подписочная воронка + retention + NPS ([ANALYTICS-PLAN.md](../../development/projects/product/docs/ANALYTICS-PLAN.md)) | ✅ план |
| Наличие/ОТСУТСТВИЕ PMF | retention-когорты + Sean-Ellis ≥40% + NPS ≥50 (пилот R3) | ⬜ пилот |
| Достоверность (дов. интервалы, выборки) | обосновать N интервью; цифры экономики → дов. интервалы после первых 50–100 платящих | 🟡 |
| **Детальная юнит-экономика** | [unit-economics.md](unit-economics.md) — trial→подписка, LTV/CAC ≈3,6, 3 сценария, честный вывод | ✅ |
| План развития | релизы R2–R4 + B2B (реабцентры) + английский | ✅ |
| ≥20 источников | продуктовый документ + fin_model.xlsx (RevenueCat SOSA 2026, Adjust, data.ai, ВОЗ, Росстат, StatCounter…) | ✅ десятки |

## Бизнес-модель / юнит-экономика (критерий на A)

- **Монетизация:** 14-дн триал → подписка (249 ₽/мес · 1990 ₽/год РФ; $4.99/$39.99 global) + B2B через реабцентры. Схема зафиксирована.
- **Юнит-экономика:** CAC (органика ОВЗ-сообществ + партнёрства), LTV (подписка × retention), Contribution (маржа 88% — on-device), Break-even (низкий), Payback (~4 мес). Модель — [unit-economics.md](unit-economics.md).
- **Честно:** ниша мала, WTP ограничен, реклама нерентабельна → вывод «жизнеспособно как community-led, не рекламно-масштабируемо». Валидный результат на A.

## Форм-фактор

Рубрика **не диктует** форм-фактор — нужен «прототип, проверяющий гипотезы». VoiceTouch = нативное Android-приложение + лендинг (инструмент валидации WTP). Всё совместимо.

## Что УЖЕ есть vs пробелы

**Есть:** JTBD/сегменты, 9 гипотез, конкурент-анализ (ReviewInsight), TAM/SAM/SOM, ресёрч спроса, 30 user stories + релизы, юнит-экономика, custdev (5–6), лендинг, on-device прототип R1, десятки источников.
**Пробелы:** добор custdev до N, трафик на лендинг (WTP/H8), пилот R3 (метрики/PMF), юр-раздел добить, дов. интервалы по реальным данным.

## Следующие шаги (под критерии)

1. Трафик на лендинг → замер WTP (H8) → [validation/voicetouch/](../../development/projects/validation/voicetouch/).
2. Добор custdev до N=8–12 (частота боли, офлайн/приватность).
3. Пилот R3 → метрики → PMF-вывод (наличие/отсутствие).
4. Юр-раздел (152-ФЗ, store-policies, ответственность) — оформить главой.
