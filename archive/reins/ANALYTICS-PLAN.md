# Reins — план аналитики (и связь с монетизацией)

> Закрывает критерий no-code-курса (урок 9 «Аналитика MVP») + критерий диплома «продуктовые метрики + управление + PMF». Связь: спек-метрики [REINS-SPEC.md](REINS-SPEC.md) §10 · критерии [../../../../research/product/diploma-criteria.md](../../research/product/diploma-criteria.md) · требования курсов [../../../../research/product/course-requirements.md](../../research/product/course-requirements.md).

## 0. Главная мысль (зачем это здесь)

Аналитика — не «прикрутить трекер», а **источник реальных цифр** для трёх вещей сразу:
1. **PMF-вывод диплома** (retention-кривая + Sean-Ellis) — главный результат.
2. **Юнит-экономика** — реальные CR воронки → CAC; реальный retention → LT → LTV. Без аналитики цифры «из головы» (прямой запрет из unit-eco-курса, лекция 6).
3. **Решение по монетизации** (§12.1 спека) — какие действия ценны и частотны настолько, чтобы за них платили / что прятать за paywall.

Поэтому каждое событие ниже привязано к метрике **и** к монетизационному смыслу.

## 1. Две поверхности аналитики

Курс показывает Microsoft Clarity, но Clarity — это веб-heatmaps. У Reins две разные поверхности, и трекать их надо по-разному:

| Поверхность | Что это | Инструмент | Что меряем |
|---|---|---|---|
| **Лендинг** (валидация спроса) | страница «заплатил бы / оставь email» | **Microsoft Clarity** (как в курсе) + Plausible | покупательский интерес: scroll, клики CTA, конверсия в заявку |
| **Бот** (сам продукт) | Telegram-бот + бэкенд | **PostHog** (event-аналитика, self-host или cloud) | продуктовая воронка: activation, engagement, retention, paywall |

Clarity закрывает букву требования курса (на лендинге), PostHog закрывает суть (продуктовые метрики бота). Лендинг даёт **покупательский** интерес, бот — **пользовательский** + retention для PMF.

## 2. Событийная модель бота (PostHog) — по AARRR

Каждое действие пользователя = событие. Группируем по воронке.

| Этап | Событие | Свойства | Метрика | Монетизация-смысл |
|---|---|---|---|---|
| **Acquisition** | `bot_started` | source (utm/ref) | новые юзеры | какой канал дешевле → CAC по каналам |
| **Activation-1** | `github_oauth_completed` | — | signup CR | шаг воронки для CAC |
| **Activation-2** | `stack_connected` | type (docker/github), mode (readonly/write) | **activation core** | без подключения ценности нет — узкое место |
| **Activation-3** | `first_command_success` | tool, latency_ms | **activation = «подключил + 1я успешная команда»** (спек §10) | момент «ага» → точка, после которой можно показывать оффер |
| **Engagement** | `command_issued` | tool, intent_ok, success, latency_ms, via (text/voice) | **команд/юзера/неделя** (главный engagement) | частота = есть ли смысл в подписке vs разовом |
| Engagement | `voice_command_used` | — | adoption голоса (R2) | premium-кандидат |
| Engagement | `write_action` | stage (requested/confirmed/cancelled), tool | adoption опасных действий | **главный premium-кандидат** (gate за платный план) |
| Engagement | `cicd_triage` | stage (rca_shown/rerun), repo, helpful (y/n) | adoption **wedge (CI/CD-триаж)** | ключевой WTP-сигнал: платят ли за разбор пайплайнов сильнее, чем за docker-status |
| **Reliability** | `command_failed` | reason (intent/validation/api), tool | **% успешных команд** = 1 − failed/issued (гипотеза «Решение», спек §3) | низкая надёжность → отток → бьёт по LTV |
| **Retention** | (из `command_issued`) | week_n | **retention-кривая когорт** | **форма кривой = PMF = диплом**; плоская кривая → LTV |
| **Revenue** | `team_limit_hit` | limit_type (connections/seats/actions) | сколько упёрлись в лимит | спрос на платный план |
| Revenue | `upgrade_viewed` → `upgrade_clicked` → `subscribed` | plan | paywall-воронка (урок 10) | конверсия free→paid для LTV |
| **Referral** | `invite_sent` | — | виральность в командах | снижает CAC |
| Качеств. | `sean_ellis_answered` | answer (very/somewhat/not) | **«очень расстроюсь» ≥40%** | качественный критерий PMF (спек §10) |

## 3. Как события считаются в метрики диплома

| Метрика (спек §10) | Формула из событий |
|---|---|
| Activation rate | `stack_connected` ∩ `first_command_success` / `bot_started` |
| Engagement | `command_issued` / weekly_active_user |
| Value (time-to-answer) | median `latency_ms` бота vs ручной бенч (SSH+docker ps) из custdev |
| Reliability | 1 − `command_failed` / `command_issued` |
| Retention (PMF-сигнал) | когортная кривая по неделям из `command_issued` |
| PMF | форма retention + Sean-Ellis ≥40% + качеств. интервью |

## 4. Связь «аналитика → монетизация» (ответ на твой вопрос)

Решение по монетизации (§12.1: team-подписка / **free self-host + платный cloud** ⭐ / B2C-seat) **нельзя принять без этих данных**. Что какой сигнал решает:

1. **Частотность нужна для подписки?** → `command_issued`/неделя. Если 1–2 команды в месяц — подписка не сходится, и это валидный диплом-вывод «экономика не сходится».
2. **Что прятать за paywall?** → топ-используемые `tool` + `write_action`. Гипотеза: read-only бесплатно (хук), **write-действия / GitHub Actions / >1 подключение / team-seats / голос — платно**. Подтверждается по adoption этих событий.
3. **Seat-based реально?** → число подключений и приглашений на команду (`invite_sent`, connections). Команда 2–15 инж. (ICP) → seat-прайсинг.
4. **Self-host vs cloud?** → выбор на онбординге + Sean-Ellis-сегмент. Devs часто выбирают free self-host → проверяем, готов ли кто-то платить за cloud-удобство.
5. **Цифры для CAC/LTV** → вся воронка `bot_started → … → subscribed` даёт сквозную конверсию (→ CAC) и retention (→ LT → LTV). Это прямой вход в unit-eco-модель.

**Вывод-связка:** engagement-события говорят, есть ли вообще регулярная боль (→ подписка имеет смысл); paywall-события говорят, за что готовы платить; retention-кривая = и PMF, и LT для LTV. Одна система событий питает три раздела диплома (метрики, PMF, юнит-экономика).

## 5. Минимальный план внедрения (под релизы)

| Релиз | Что трекаем |
|---|---|
| Лендинг (до кода) | Clarity + Plausible: CTA-клики, конверсия в заявку (покупательский интерес) |
| R1 (MVP) | PostHog: `bot_started`, `github_oauth_completed`, `stack_connected`, `first_command_success`, `command_issued`, `command_failed` → activation + reliability |
| R2 | + `cicd_triage` (wedge), `voice_command_used`, `write_action`, retention-когорты |
| R3 / валидация | + paywall-воронка (`team_limit_hit`→`subscribed`), `sean_ellis_answered` → PMF + монетизация |

## 6. Что закрыто

✅ где аналитика (2 поверхности: лендинг/Clarity + бот/PostHog) · ✅ на какие действия (событийная модель AARRR) · ✅ как считается в метрики и PMF · ✅ как сопрягается с монетизацией и юнит-экономикой (раздел 4).
Дальше: при сборке R1 — завести PostHog и эти события; при валидации — собрать когорты и Sean-Ellis.
