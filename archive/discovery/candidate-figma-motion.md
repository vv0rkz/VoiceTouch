# Кандидат: Figma → production-анимация (niche-check + скоринг) — 2026-07-04

> Пользователь (edge = **frontend/дизайн/анимация**) принёс идею: экспорт «тяжёлой» интерактивной
> анимации из Figma в прод-код (Framer Motion / GSAP / ScrollTrigger) **или** AI-генерация кода
> микровзаимодействий по компоненту. Два вопроса: (1) впишется ли в техкритерии курса
> ([course-requirements.md](../../research/product/course-requirements.md)); (2) занят ли рынок. Оценка честная, по рубрике
> [opportunity-eval.md](opportunity-eval.md) + Mom-Test для рынка ([mom-test.md](../_method/mom-test.md)).

## TL;DR (вердикт)

- **Занят — и хуже всего: платформа Figma колонизировала слот НАТИВНО ~10 дней назад** (Config 2026,
  24 июня). **Figma Motion** = timeline на канвасе + AI-агент «анимация из текста» + экспорт прод-кода
  (**React/Motion, CSS, JSON**) через Dev Mode, **бесплатно внутри Figma**. Это killer #4 из тезиса
  («AI-native слот колонизирован forming-инкумбентом») в самой жёсткой форме — инкумбент = владелец платформы.
- Прямой плагин **Motion Export** уже экспортит в **6 фреймворков** (CSS/React/Vue/Vanilla/Framer
  Motion/React Spring) за **$9.99 пожизненно** → WTP-сигнал разрушительный (клиент=разработчик, self-serve).
- Техкритериям курса (БД/хостинг/аналитика/paywall/security) **соответствует** — но ТОЛЬКО как
  plugin+cloud SaaS, не как оффлайн-плагин.
- **Первый за ~230 попыток кандидат на РЕАЛЬНОМ edge автора** (frontend/дизайн) → портфолио-сигнал 🔥.
  Но edge не спасает от платформенной колонизации.
- **Итог:** как защищённый бизнес — ☠️ (killer #4 + режим-1 «клиент-разработчик WTP≈0»). Как **глава
  диплома «системность + обоснованная нецелесообразность»** — сильный, свежий материал (A-совместимо,
  [diploma-criteria.md](../../research/product/diploma-criteria.md)). 6-е подтверждение [[research-attempts-saturation-pattern]] —
  самое сильное из всех.

## 1. Скоринг по рубрике (оси как в opportunity-eval, +edge; сравнение с Reins)

Оси 1–5 (выше = лучше), кроме «колонизации» (риск, текстом). Честно.

| Направление | Рынок/боль | Барьер (не за вечер) | WTP | Соло-MVP | Портфолио | Edge автора | Колонизация | Итог |
|---|:--:|:--:|:--:|:--:|:--:|:--:|---|---|
| **Reins** (Docker+CI/CD бот) | 3 | 2 | 2 | 5 | 4 | ⚠️ off-edge (devops) | ⚠️ GitHub-native/commodity | safe-портфолио, низкий WTP |
| **Figma→анимация** | 4 | 4 | **2** | 3 | **5** | ✅ **on-edge** (frontend) | ❌❌ **платформа-native (Figma Motion, 10 дней)** | портфолио 🔥, бизнес ☠️ |

- **Рынок/боль 4:** боль реальная (Figma вынесла её в кейноут Config → валидировано платформой).
- **Барьер 4:** семантика анимации → codegen — честная инженерия (не 5 нод в n8n). Выше, чем у Reins.
- **WTP 2:** клиент = разработчик → self-serve; Motion Export $9.99 lifetime; Figma-native бесплатно. [[wtp-customer-not-developer]].
- **Соло-MVP 3:** AI-генератор подъёмен; но **AI-агент Figma Motion уже делает text→анимацию нативно** → MVP конкурирует с бесплатной фичей платформы. Детерминированный парсер (уровень Shaper) — не соло.
- **Портфолио 5:** сильный frontend+AI-showcase **на реальном edge** автора, в горячем слоте.
- **Колонизация ❌❌:** худшая из всех — владелец платформы + прямой $9.99-плагин + вендор либы Motion + Anima/Locofy/Builder.

**Структура итога = как строка AgentOps в opportunity-eval:** «портфолио 🔥, бизнес ☠️».

## 2. Fit-to-criteria (страх №1: аналитика/хостинг/БД) → ДА, как plugin+cloud

Чистый Figma-плагин (локальный codegen в песочнице) **НЕ** закрывает хостинг/БД/auth/paywall.
Индустриальный стандарт (Anima/Locofy/Builder) = **плагин-фронт + облачный ИИ-бэкенд** — он закрывает всё:

| Критерий курса ([course-requirements.md](../../research/product/course-requirements.md)) | Как закрывается в animation-SaaS |
|---|---|
| Урок 11 — Security MVP (секреты не на фронте, серверные проверки) | LLM-генерация анимаций **на сервере** — образцовая витрина «ключ не на фронте» |
| Урок 6 — БД + роли (гость/юзер/админ) | аккаунты, история генераций, сохранённые пресеты анимаций |
| Урок 7 — Auth flow | Google/Figma OAuth (дизайнеры) |
| Урок 10 — Paywall (лимит→оплата→разблок) | **кредиты генерации** (модель Builder.io: 500 кред/мес, $25/500) |
| Урок 8 — Хостинг/деплой | бэкенд под LLM-вызовы (Fly/Render — стек из [constraints.md](../../archive/reins/constraints.md)) |
| Урок 9 — Аналитика | PostHog на воронку плагина (install → generate → export → upgrade) |
| Урок 4 — Архитектура | Действия×Данные×Пользователи; plugin-front / cloud-back / Postgres |
| Unit-эконом ([unit-economics.md](../../archive/reins/unit-economics.md)) | var.cost = **токены LLM/генерацию** = «кредит» (парадокс CalZen применим) |

**Оговорка:** соответствует ТОЛЬКО как plugin+cloud SaaS. В такой сборке security-витрина даже
**чище**, чем у Reins (серверная ИИ-генерация — идеальный кейс под урок 11).

## 3. Market-scan (страх №2: занят ли) → ДА, платформа-native

Проверено вживую 2026-07-04 (анти-«fake empty niche», урок Shifty из [opportunity-eval.md](opportunity-eval.md)):

| Игрок | Что делает | Модель / цена | Угроза |
|---|---|---|---|
| **Figma Motion** (нативный) | timeline на канвасе + keyframes/bezier/springs + **AI-агент text→анимация** + экспорт **React/Motion, CSS, JSON** через Dev Mode; 3D «coming soon» | **бесплатно в Figma**; Config 2026, 24 июн | ☠️☠️ платформа-колонизация (killer #4) |
| **Motion Export** | Figma-анимации (вкл. новый Figma Motion timeline) → **6 фреймворков** (CSS/React/Vue/Vanilla/Framer Motion/React Spring) + GIF/WebM | free 5 экспортов; **Pro $9.99 lifetime** | прямой; WTP-сигнал ☠️ |
| **Motion** (ex-Framer Motion, motion.dev) | офиц. Figma-интеграция: слой → валидный React/Motion-код | бесплатно (OSS-либа) | вендор библиотеки закрыл сам |
| **Anima** | AI Figma→code (React/Vue/HTML/Tailwind) | free 5/день; Enterprise $500/мес | смежный, докручивает интерактив |
| **Locofy** | Figma→React/RN/Flutter/Next, «Large Design Model» | free 5/день; Starter ~$20, Pro ~$40 | смежный |
| **Builder.io Visual Copilot 2.0** | «**Design to Interactive**», маппинг на компоненты в твоём репо | free ~75 кредитов; Pro ~$19/юзер (500 кред) | смежный, целенаправленно в интерактив |
| Jitter / Aninix / Figmotion / MotionKit | motion в Figma → Lottie / video / CSS | freemium / free | motion-дизайн, экспорт в video/Lottie |
| Cursor / v0 / Bolt | скрин/Dev-Mode-код → компонент через LLM | подписка | съедают общий случай |

⏳ **TODO для диплома (не выдумывать):** трафик конкурентов (SimilarWeb) — добрать числами; здесь
занятость доказана **фактом платформенной колонизации + ценами**, а не трафиком.

**AI-дельта, которая теоретически могла бы пережить Figma Motion (узко, каждая контестед):**
1. **GSAP / ScrollTrigger / scroll-хореография / WebGL** — Figma Motion экспортит Framer Motion/CSS,
   не GSAP-таймлайны. Но частично закрыто Motion Export + собственной экосистемой GSAP.
2. **Codebase-side:** добавить motion к компонентам в **существующем** репо (не Figma-исходник) —
   но это территория Cursor/Builder.
3. **Done-for-you для не-кодеров** (дизайнер/студия) — остаётся проблема плательщика + дистрибуции.

## 4. WTP + плательщик (глубинный риск)

- Frontend-девы возьмут Cursor/Figma Motion/Motion Export ($9.99 lifetime) → **WTP ≈ 0**
  (режим-1 «клиент-разработчик», [[wtp-customer-not-developer]]).
- Единственный выживающий плательщик = **не-кодер**: дизайнер/студия, которым нужна прод-анимация
  **без найма фронта** (done-for-you), либо студии высокобюджетных интерактивных сайтов.
- **Mom-Test вопросы (прошлое поведение, не гипотетика):** «Покажи последний проект, где нужна была
  сложная анимация в проде — что делал? сколько часов? платил за инструмент/подрядчика — сколько?
  что не устроило в Figma Motion / Motion Export?» → потом лендинг-тест на WTP ([[custdev-mom-test]]).

## 5. Solo-MVP scope (развилка отложена автором на дизайн)

- **(a) AI-генератор микровзаимодействий (рекоменд.):** LLM по компоненту → Framer Motion/GSAP-код
  под hover/scroll/click. Соло-подъёмно + закрывает хостинг/БД/security. **НО** конкурирует с
  бесплатным AI-агентом Figma Motion → wedge должен быть в НЕ-колонизированном (GSAP-scroll / codebase-side).
- **(b) Детерминированный Smart-Animate → код:** парсер таймингов/кривых → GSAP. Уровень Shaper
  (финансируемая команда). Не соло на таймлайне диплома.

## 6. Вердикт + рекомендация (для решения автора)

Ни Reins, ни эта идея **не проходят как защищённый бизнес** — но по разным причинам, и обе честно
ложатся в вывод opportunity-eval «ДВА режима провала». Опции:

1. **Не пивотить; взять этот разбор как главу диплома.** «Системность + обоснованная нецелесообразность»
   на свежайших данных (платформа-колонизация T+10 дней) — рубрика ценит на A. Reins остаётся safety-net-MVP.
2. **Если делать всё равно — только узкий wedge на edge + дистрибуция, custdev ПЕРЕД сборкой.**
   GSAP-scroll-хореография ИЛИ done-for-you для конкретного не-dev сегмента. Сначала 8–12 Mom-Test →
   лендинг → и только потом код. Без дистрибуции-edge это карта, не вход (урок Shifty).
3. **Отбросить.**

## ⚠️ Мета-инсайт (важнее самой идеи)

Рубрика [opportunity-eval.md](opportunity-eval.md) назвала «выигрышную форму» = вертикальный B2B-агент,
**где твой домен IT/HR = edge**. Но реальный edge автора — **frontend/дизайн/анимация**. Значит
**и Reins (devops), и «выигрышная форма» (IT/HR-вертикаль) — обе off-edge** для этого автора. А его
настоящий on-edge-слот (design-tooling) — ровно тот, где колонизация максимальна (Figma владеет
платформой). Это фундаментальный расклад: edge автора и наименее-колонизированные слоты **не совпадают**.
→ пересмотреть «выигрышную форму» под реальный edge (например: frontend-heavy, но НЕ Figma-зависимый —
generative-UI / motion в существующих кодовых базах / creative-dev-тулинг вне платформы Figma).

## Источники (market-scan 2026-07-04)

- [Figma Motion — офиц.](https://www.figma.com/motion/) · [Config 2026 recap](https://explainx.ai/blog/figma-config-2026-complete-recap-motion-code-shaders-ai-2026) · [Motion for React — Figma docs](https://motion.dev/docs/figma)
- [Motion Export](https://motionexport.com/) · [Anima pricing](https://www.animaapp.com/pricing) · [Locofy pricing](https://www.locofy.ai/pricing) · [Builder.io Visual Copilot 2.0](https://www.builder.io/blog/visual-copilot-2)
- [Jitter (Figma)](https://www.figma.com/community/plugin/961270034818256057/jitter-animation-for-figma) · [Aninix](https://www.aninix.com/) · [Figma→code animations guide (GSAP/Framer Motion)](https://softwaredevelopmentlondon.co.uk/blog/implementing-complex-animations-from-figma-specs)
