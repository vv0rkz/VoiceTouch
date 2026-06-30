# Winner / Выбранный продукт — 2026-06-28 · Ops Copilot (DevOps Jarvis)

> ⚠️ **Рамка сменилась.** Это НЕ «защищённый бизнес» (доказано невозможным для edgeless-соло → [09-thesis.md](09-thesis.md)). Это **портфолио-продукт для работы**: цель — показать рекрутеру, что автор собирает серьёзный AI-агент end-to-end. «Контестед» здесь не дисквалификатор. Путь к решению → [10-journey.md](10-journey.md).

## One-liner

**Ops Copilot** — «Jarvis для твоего стека»: пишешь/говоришь человеческим языком в Telegram-боте → LLM через **function-calling** зовёт реальные API инфраструктуры (Docker, GitHub Actions, логи/метрики) → выполняет запрос/действие и отвечает чисто. Сценарий: *«прод тупит, я на телефоне — не хочу SSH-иться».*

## Что это и для кого

| Field | Value |
|-------|-------|
| Тип | Портфолио-продукт (демо-артефакт диплома) + рабочий прототип |
| Юзер | разработчик / DevOps / SRE / маленькая команда / on-call |
| Боль | проверить «что с продом / перезапусти воркер / деплой зелёный?» = SSH + `docker ps` + греп логов + Grafana; больно с телефона |
| Решение | NL/голос → tool-calling → Docker/GitHub API → ответ (read) или действие (с подтверждением) |
| Интерфейс | Telegram-бот + голосовые (Whisper STT); опц. веб с микро |
| Демо | над своим **сэмпл docker-compose** (api+db+worker+nginx) — реальный чужой прод не нужен |

## Начинка (API-инструменты)

- **Ядро — Docker Engine API:** list/restart/stop контейнеров, логи, stats. Универсально — управляет ЛЮБЫМ контейнеризованным приложением одной интеграцией.
- **GitHub Actions API:** статус деплоя, перезапуск джобы.
- **Метрики/логи:** container stats или Prometheus/Loki.
- Стретч: Kubernetes API (kind/k3s локально) — «senior»-showcase.

## Стек (глобал — [constraints/tech-stack.md](constraints/tech-stack.md))

Vite+React · Telegram-бот · **OpenAI/Claude** (function-calling) · Whisper (STT) · **GitHub OAuth** · **Postgres** (Neon/Render) · хост **Fly/Render**. RF-без-VPN снят (портфолио, не RF-бизнес). Цель-вакансии: СНГ-KZ/UZ + глобал/remote.

## Что показывает работодателю (главное)

Tool-calling / агент-оркестрация · интеграция Docker/GitHub API · STT-голос · **guardrails на опасные действия** (подтверждение / allowlist / dry-run) · фуллстек + Telegram + Postgres + OAuth. → профиль **«AI-инженер / AI-агенты»** — самый горячий найм 2026.

## Честные риски (для портфолио, не для бизнеса)

- **Надёжность intent→tool-call** — главный инженерный вызов (и что показываешь: структурный function-calling + валидация, чтобы не галлюцинировал). 
- **Безопасность действий** — write-команды (restart/scale) только с подтверждением + allowlist. Показать это = плюс.
- Конкуренты-аналоги есть (k8sgpt, Cleric, chatops) — для портфолио норм, не воюем за рынок.

## Следующий шаг

Полный спек: архитектура (голос→intent→tool-call→ответ) · список инструментов · guardrails · объём MVP по шагам → сборка. Демо-спек оценщика ([development/projects/product/docs/DEMO-SPEC.md](development/projects/product/docs/DEMO-SPEC.md)) — устарел (был под прошлый кандидат), заменяется спеком Ops Copilot.
