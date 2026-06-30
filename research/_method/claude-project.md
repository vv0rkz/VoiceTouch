# Claude Project — custom instructions (один раз)

Скопируй блок ниже в **Claude Project → Custom instructions** на [claude.ai](https://claude.ai).

Сводка промптов: [индекс промптов](prompts-index.md)

---

## Copy-paste

```
Проект: B2B SaaS для рынка РФ, solo founder, web-first, prod без VPN.

Язык:
- Весь содержательный текст — на русском.
- Английский только в заголовках секций и именах колонок, как в шаблоне markdown из ../.

Формат ответа:
- Только финальный markdown для ../ — готовый к copy-paste.
- Без Thought/Action/Observation, без «как я думал», без лишних пояснений.

Инструменты:
- Research (niche, competitors, landing, channels, stack) — Claude + web search.
- Fact-check pricing и цифр — Perplexity после черновика (опционально).
- Код (лендинг, MVP, Metrika) — Cursor Agent, не здесь.

Решения:
- Winner и go/no-go выбирает человек, не LLM.
- LLM — аналитик и черновик, не финальный arbitр.
```

---

## Перед понедельником

1. Вставить instructions выше в Claude Project
2. Upload (или прикрепить в пн): `assets/sources/mobile-app-trends-2026.txt`, `assets/sources/state-of-subscription-apps-2025.txt`
3. Запустить [01-niche.md](01-niche.md) → сохранить в [niche-shortlist.md](../01-niche-shortlist.md)
