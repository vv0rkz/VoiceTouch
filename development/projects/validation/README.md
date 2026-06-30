# Лендинги для валидации

> **97 MUST** — live URL четверг нед 1

## Workflow

1. Copy `_template/` → `{slug}/` (slug from `research/03-winner.md`)
2. Fill copy from `research/04-landing-brief.md`
3. Embed Tally form (**82 SHOULD** — register tally.so, TG notify in Tally settings)
4. Deploy to Timeweb static / GitHub Pages
5. Log URL in `research/08-experiment-log.md`

## Stack (from stack-map validation puzzle)

| Piece | Choice |
|-------|--------|
| HTML | Static + Tailwind CDN |
| Leads | **Tally** (n8n **15 SKIP**) |
| Analytics | Metrika optional |

## UTM example

```
https://your-domain.ru/?utm_source=telegram&utm_medium=cold&utm_campaign={slug}
```

## Do not

- Start MVP code here (week 2 → `projects/product/`)
- Setup n8n for first 5 leads
