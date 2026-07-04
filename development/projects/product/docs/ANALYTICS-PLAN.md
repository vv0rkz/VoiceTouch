# VoiceTouch — план аналитики (и связь с монетизацией)

> Закрывает критерий диплома «продуктовые метрики + управление + PMF» + урок no-code-курса «Аналитика MVP». Связь: метрики [VOICETOUCH-SPEC.md](VOICETOUCH-SPEC.md) §10 · критерии [diploma-criteria.md](../../../../research/product/diploma-criteria.md) · экономика [unit-economics.md](../../../../research/product/unit-economics.md).

## 0. Главная мысль

Аналитика — источник реальных цифр для трёх вещей сразу:
1. **PMF-вывод диплома** (retention-кривая + Sean-Ellis + NPS) — главный результат.
2. **Юнит-экономика** — реальные CR воронки → CAC; реальный retention → LT → LTV (без аналитики цифры «из головы»).
3. **Решение по монетизации** — Trial→Paid, first-month churn, что удерживает.

⚠️ **Приватность-констрейнт:** продукт позиционируется как офлайн/приватный → **минимум телеметрии**, только агрегированные события воронки/подписки, никакого содержимого команд/экрана. Это и требование доверия, и 152-ФЗ.

## 1. Две поверхности аналитики

| Поверхность | Что это | Инструмент | Что меряем |
|---|---|---|---|
| **Лендинг** (валидация спроса) | страница «оставь заявку / попробовать» | **Microsoft Clarity** + счётчик | покупательский интерес: scroll, клики CTA, конверсия в заявку; A/B офлайн-акцента (H6) |
| **Приложение** (продукт) | Android-app | **Firebase + RevenueCat** | продуктовая воронка: activation, retention, подписка |

## 2. Событийная модель приложения (AARRR)

| Этап | Событие | Свойства | Метрика | Монетизация-смысл |
|---|---|---|---|---|
| **Acquisition** | `install` | source (utm/ref/community) | новые юзеры | какой ОВЗ-канал дешевле → CAC |
| **Activation-1** | `onboarding_completed` | — | прошли мастер разрешений | узкое место (3 разрешения) |
| **Activation-2** | `model_downloaded` | size, net (wifi) | скачали офлайн-модель | без модели ценности нет |
| **Activation-3** | `first_command_success` | tool, latency_ms | **activation = «первая победа»** | момент «ага» → точка оффера |
| **Engagement** | `command_issued` | tool, intent_ok, success, latency_ms | **команд/юзера/неделя** | есть ли регулярная привычка |
| Engagement | `command_failed` | reason (stt/intent/notfound) | **% успешных команд** (надёжность, H3-тех) | низкая надёжность → отток |
| Engagement | `critical_action_confirmed` | package | adoption безопасных действий | доверие к продукту |
| **Retention** | (из `command_issued`) | day_n / week_n | **retention-кривые D1/D7/D30** | форма = PMF; **first-month churn** (риск ~43%) |
| **Revenue** | `trial_started` | — | старт триала | верх воронки подписки |
| Revenue | `paywall_viewed` → `subscribed` | plan (мес/год), store | **Trial→Paid (D35)** | конверсия для LTV |
| Revenue | `subscription_renewed` / `churned` | month_n | **monthly churn** | LT → LTV |
| **Referral** | `shared` / `family_purchase` | — | сарафан; покупка «за родителя» (Job 6) | снижает CAC |
| Качеств. | `nps_answered` · `sean_ellis_answered` | score | **NPS ≥50 · «очень расстроюсь» ≥40%** | качественный PMF |

## 3. Как события считаются в метрики диплома

| Метрика (спека §10) | Формула из событий |
|---|---|
| Activation rate | `onboarding_completed` ∩ `model_downloaded` ∩ `first_command_success` / `install` |
| Engagement | `command_issued` / weekly active user |
| Надёжность | 1 − `command_failed` / `command_issued` |
| Retention (PMF-сигнал) | когорты D1/D7/D30 из активности; отдельно first-month churn подписки |
| Trial→Paid | `subscribed` / `trial_started` (D35) |
| PMF | форма retention + Sean-Ellis ≥40% + NPS ≥50 (пилот) + интервью |

## 4. Связь «аналитика → монетизация»

1. **Есть ли привычка (нужна ли подписка)?** → `command_issued`/неделя. Редкое использование → подписка не сходится (валидный вывод).
2. **Где теряем деньги?** → `first_month_churn` (риск ~43%) → усилить онбординг/«первую победу»/напоминания.
3. **Кто платит?** → `family_purchase` (дети за родителя, Job 6) vs сам пользователь → сегментировать оффер лендинга («для мамы» vs «для себя»).
4. **Цифры для CAC/LTV** → вся воронка `install → … → subscribed` + `renewed/churned` → вход в [unit-economics.md](../../../../research/product/unit-economics.md).

## 5. Минимальный план внедрения (по релизам)

| Релиз | Что трекаем |
|---|---|
| Лендинг (сейчас) | Clarity: CTA-клики, конверсия в заявку, A/B офлайн-акцента |
| R1 (прототип) | Firebase: `install`, `onboarding_completed`, `model_downloaded`, `first_command_success`, `command_issued/failed` → activation + надёжность |
| R3 (пилот+монетизация) | + RevenueCat: `trial_started`, `paywall_viewed`, `subscribed`, `renewed/churned`; retention-когорты; `nps_answered`, `sean_ellis_answered` → PMF + Trial→Paid |

## 6. Что закрыто

✅ где аналитика (лендинг/Clarity + app/Firebase+RevenueCat) · ✅ событийная модель AARRR (privacy-min) · ✅ как считается в метрики и PMF · ✅ связь с монетизацией и юнит-экономикой. Целевые значения метрик и трекинг по месяцам — лист «Метрики проверки» в [fin_model.xlsx](../../../../assets/VOICE_TOUCH/fin_model.xlsx).
