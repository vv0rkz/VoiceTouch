# RU VPN / services checklist

> ⚠️ **СНЯТ/УСТАРЕЛ (2026-06-28).** Цель сменилась на **портфолио-продукт для работы** (глобал-стек, вакансии KZ/UZ+глобал) — RF-платящих клиентов нет, «RF без VPN» больше не требование. Актуальный стек → [tech-stack.md](tech-stack.md) (Fly/Render + GitHub OAuth + OpenAI/Claude). Таблица ниже оставлена для истории / на случай RF-only-вакансий.

> **72 SHOULD** — 15 min

| Service | RU without VPN | Risk | In stack-map? |
|---------|----------------|------|---------------|
| Yandex Metrika | Yes | Low | ☑ |
| Yandex ID | Yes | Low | ☑ |
| Timeweb / Selectel | Yes | Low | ☑ |
| YooKassa | Yes | Needs ИП | post-sprint |
| Tally | Check | Medium | validation |
| Clerk | Often blocked | **High** | ✗ reject |
| Supabase Auth | Often blocked | **High** | ✗ reject |
| Stripe | No | **High** | ✗ reject |
| Vercel (prod only) | Latency/block | Medium | code on GitHub OK |
| Microsoft Clarity | Restricted | Medium | ✗ use Metrika |
| n8n cloud | Data abroad | Medium | **15 SKIP** sprint |

## Default

Prod: Timeweb + Postgres + Yandex ID + Metrika + Tally (validation)
