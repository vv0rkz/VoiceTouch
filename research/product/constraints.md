# Constraints / стек

> Объединяет tech-stack (актуальный), form-factor и RU-VPN (историческое). Продукт: [Ops Copilot](winner.md).

## Tech stack — ГЛОБАЛ (портфолио-продукт)

Цель = **портфолио-продукт для работы** (вакансии СНГ-KZ/UZ + глобал/remote), поэтому констрейнт «RF без VPN» **снят** (нет RF-платящих клиентов). Глобал-стек проще и сильнее как сигнал работодателю + нужен для качественного function-calling.

| Layer | Choice | Note |
|-------|--------|------|
| Frontend | Vite + React | |
| UI | shadcn + Tailwind | |
| Host | **Fly.io / Render / Railway** | западный LLM + GitHub работают чисто |
| DB | **PostgreSQL** (Neon / Render) | юзеры, история команд, audit-log |
| Auth | **GitHub OAuth** + JWT/session | devops-тул → GitHub-native + доступ к GitHub API |
| LLM | **OpenAI / Claude** (function-calling) | лучший tool-calling; в РФ заблок → хост глобально |
| Voice (STT) | **Whisper API** | голосовые в Telegram |
| Interface | **Telegram-бот + голос** (+ опц. веб) | on-call-сценарий |
| Analytics | (опц.) PostHog / Plausible | |

## Form factor

**Telegram-бот + голос** (+ опц. веб с микрофоном). TG Mini App = веб внутри Telegram — годится. Рубрика диплома форм-фактор не диктует.

## Отвергнуто / историческое

- **RF-стек** (Timeweb · Yandex ID · GigaChat · YooKassa) — под прошлую цель «RF B2B SaaS без VPN». Снят 2026-06-28. Брать только при чисто РФ-вакансиях. Полная RU-VPN-таблица — в git-истории.
- **Clerk / Supabase Auth** — избыточно; GitHub OAuth нативнее. **Stripe/платежи** — не нужно (портфолио, не бизнес).
