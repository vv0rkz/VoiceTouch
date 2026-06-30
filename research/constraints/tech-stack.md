# Tech stack — ГЛОБАЛ (портфолио-продукт)

Status: Accepted (2026-06-28, под новую цель)  
Date: 2026-06-28

## Context

**Цель изменилась:** не RF B2B SaaS, а **портфолио-продукт для работы** (вакансии СНГ-KZ/UZ + глобал/remote). Поэтому **констрейнт «RF без VPN» СНЯТ** — нет RF-платящих клиентов, аудитория = рекрутеры + автор. Берём современный глобал-стек: он и проще (всё из коробки), и сильнее как сигнал работодателю, и нужен для качественного function-calling. Продукт: **Ops Copilot** (NL/голос → tool-calling → Docker/GitHub API). См. [../03-winner.md](../03-winner.md).

## Decision (глобал-стек)

| Layer | Choice | Note |
|-------|--------|------|
| Frontend | Vite + React | |
| UI | shadcn + Tailwind | |
| Host | **Fly.io / Render / Railway** (глобал) | западный LLM + GitHub работают чисто |
| DB | **PostgreSQL** (Neon / Render managed) | юзеры, история команд, audit-log действий |
| Auth | **GitHub OAuth** + JWT/session | devops-тул → GitHub-native + даёт доступ к GitHub API |
| LLM | **OpenAI / Claude** (function-calling) | лучший tool-calling; в РФ заблок → хост глобально |
| Voice (STT) | **Whisper API** | голосовые в Telegram |
| Interface | **Telegram-бот + голос** (+ опц. веб с микро) | on-call-сценарий |
| Analytics | (опц.) PostHog / Plausible | |

## Alternatives rejected

| Yandex ID / Timeweb / GigaChat | RF-стек — под прошлую цель; слабее function-calling + RF-специфичный сигнал. Брать только если метишь в чисто РФ-вакансии |
| Clerk / Supabase Auth | избыточно; GitHub OAuth нативнее для devops-тула |
| Stripe/платежи | не нужно — это портфолио, не бизнес |
