# Требования курсов → VoiceTouch (сводка + сшивка с критериями диплома)

> Объединяет deliverables двух методичек — **no-code** ([assets/sources/no-coode-course.txt](../../assets/sources/no-coode-course.txt)) и **unit-economics** ([assets/sources/unit-economics-course.txt](../../assets/sources/unit-economics-course.txt)) — и сшивает с рубрикой диплома ([diploma-criteria.md](diploma-criteria.md)). Цель: один чеклист «что сдать».

## 0. Рамка: курсы RU-инструментальные, продукт RU-нативный

Обе методички заточены под RU-инструменты (GigaChat, Supabase, Replit, ЮKassa, Яндекс.Вордстат). У VoiceTouch **RU-контекст релевантен напрямую** (в отличие от прежнего глобал-Reins): Вордстат — реальный источник спроса, RuStore — обязательная площадка, оплата МИР/СБП, RU-сообщества — канал. **Но** VoiceTouch — не web/no-code-приложение, а **нативное Android + on-device AI**, поэтому курс задаёт ТРЕБОВАНИЕ (что должно быть), мы закрываем его стеком-эквивалентом.

| Требование курса | RU-инструмент в методичке | Наш эквивалент (VoiceTouch) |
|---|---|---|
| Аналитика | Microsoft Clarity | Clarity (лендинг) + **Firebase** (приложение) |
| Монетизация / платёж | ЮKassa / CloudPayments | **RuStore/Play Billing + RevenueCat**; триал→подписка; МИР/СБП |
| LLM | GigaChat | **on-device: FunctionGemma / Gemma 3n** (офлайн, без облака) |
| БД + auth | Supabase | локальное хранилище (Room/DataStore); «auth» = онбординг разрешений |
| Спрос | Яндекс.Вордстат | **Вордстат (реально релевантен)** + Google Trends + SEMRush |

## 1. No-code курс — deliverables (адаптация под нативное приложение)

| Урок | Требование-артефакт | Статус для VoiceTouch |
|---|---|---|
| 1 | Описать проблему / ЦА / ценность MVP | ✅ [voicetouch.md](voicetouch.md) + спека §1–2 |
| 2 | От ИИ: аудитория, JTBD, функции, user flow, MVP scope | ✅ 6 JTBD + 30 user stories |
| 3 | Лендинг (заголовок, CTA, форма, «как работает») | ✅ сверстан → [validation/voicetouch/](../../development/projects/validation/voicetouch/) |
| 4 | Декомпозиция: Действия × Данные × Пользователи; архитектура | ✅ [ARCHITECTURE.md](../../development/projects/product/docs/ARCHITECTURE.md) (on-device поток) |
| 5 | Работа с AI-кодом + документировать | 🟡 при сборке R2 |
| 6 | БД + роли | ✅ локальное хранилище (без облака — приватность) |
| 7 | Auth flow / приватный доступ | ✅ онбординг разрешений (спец. возможности / overlay / микрофон) + согласие 152-ФЗ |
| 8 | Публикация (деплой/хостинг/домен), объяснить выбор | ✅ **RuStore + Google Play** (dual-store, обоснование — санкции) |
| **9** | **Аналитика MVP** | ✅ план → [ANALYTICS-PLAN.md](../../development/projects/product/docs/ANALYTICS-PLAN.md) (Firebase + Clarity) |
| **10** | **Paywall + первая монетизация** | ✅ схема: 14-дн триал → hard paywall → подписка (RevenueCat), US-27–29 |
| **11** | **Безопасность MVP** (секреты не на фронте, серверные проверки) | 🟢 наш **главный showcase — приватность by design**: on-device inference (данные не уходят), 152-ФЗ, подтверждение критичных действий, disclosure Accessibility |
| 12 | Готовый MVP | ✅ R1 on-device прототип done |

**Вывод по no-code:** урок 11 (безопасность/приватность) — ядро продукта (on-device = данные не покидают устройство). Пробел под курс — трафик на лендинг (3) + Firebase-события при R2/R3 (9).

## 2. Unit-economics курс — deliverables

### 2.1 Расчётная часть
- **CAC** = затраты / платящих по каналам (органика ОВЗ-сообществ, партнёрства; реклама нерентабельна).
- **LTV** = Net ARPU × Lifetime (через retention). VoiceTouch: 219 ₽ × 14,3 ≈ **3 130 ₽**.
- **LTV/CAC ≈ 3,6** · **Payback ≈ 4 мес** · **Contribution** маржа **88%** (on-device — нет inference-костов) · **Break-even** низкий (near-zero fixed).
- **Фин-модель 3 сценария + помесячная воронка** → [fin_model.xlsx](../../assets/VOICE_TOUCH/fin_model.xlsx).
- Ключевой параметр var.cost — **комиссия стора + эквайринг** (не токены LLM, т.к. inference on-device). Полный разбор → [unit-economics.md](unit-economics.md).

### 2.2 Ресёрч-часть («исследуем рынок») — Вордстат и другие
Чеклист источников (НЕ из головы) — уже собран, лист «Исследование рынка» в [fin_model.xlsx](../../assets/VOICE_TOUCH/fin_model.xlsx):

| Что | Инструмент | Результат для VoiceTouch |
|---|---|---|
| **Спрос RU** | Яндекс.Вордстат + Прогнозатор | ~3 839 показов/мес (падает); Директ нерентабелен → **поиск не канал** |
| **Тренд** | Google Trends | `voice control android` ×10 за год → рынок растёт |
| **Спрос global / конкуренты** | SEMRush | global ~3–4k, RU ~50–60; конкуренты без нишевого трафика → рынок = сообщества |
| **Каналы** | Telegram/VK | ОВЗ-сообщества ~30k доступной аудитории |
| **Бенчмарки подписок** | RevenueCat SOSA 2026 / Adapty / Adjust | Trial→Paid, churn, retention, LTV/payer |

⚠️ **Ловушка интента подтвердилась:** высокий не-спрос в Вордстате — это **данные** (канал не поиск, а сообщества), а не провал. Метод отработан.

## 3. Сшивка с критериями диплома

| Критерий | Артефакт | Курс |
|---|---|---|
| Требования (US/features/releases) | спека §4–6 (30 US) | — |
| Архитектура / стек | [ARCHITECTURE.md](../../development/projects/product/docs/ARCHITECTURE.md) | no-code 4 |
| Прототип MVP + безопасность | R1 + приватность by design | no-code 11–12 |
| Метрики + PMF | [ANALYTICS-PLAN.md](../../development/projects/product/docs/ANALYTICS-PLAN.md) | no-code 9 |
| Монетизация / paywall | триал→подписка (RevenueCat) | no-code 10 + unit-eco |
| Рынок (TAM/SAM/SOM) + спрос | [market.md](market.md) + Вордстат/Trends | unit-eco лек.6 |
| Детальная юнит-экономика | [unit-economics.md](unit-economics.md) | unit-eco весь |
| Конкуренты | [market.md](market.md) (матрица + ReviewInsight) | unit-eco лек.6 |
| ≥20 источников | собраны | — |

## 4. Что осталось (пробелы под курсы)

1. **Трафик на лендинг** (no-code 3) → замер WTP.
2. **Firebase-события** (no-code 9) — внедрить при R2/R3.
3. **Пилот** → реальные CAC/retention/Trial→Paid → дов. интервалы в модель (unit-eco).
