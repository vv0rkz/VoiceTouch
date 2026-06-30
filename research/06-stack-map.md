# Stack map — {product name}

Status: Draft | Active | Deployed as mapped  
Date: YYYY-MM-DD

## Diagram

```mermaid
flowchart TB
  idea[Winner_B2B] --> form[Web_responsive]
  form --> valLanding[Validation_Static_Tally]
  form --> product[Product_Next_Postgres]
  valLanding --> tally[Tally_leads]
  product --> host[Timeweb_Selectel]
  product --> auth[YandexID_or_email]
  product --> db[PostgreSQL]
  product --> metrika[Yandex_Metrika]
  git[GitHub_code_only] -.-> host
```

## Validation puzzle (week 1)

| Piece | Choice |
|-------|--------|
| Landing | Static HTML |
| Leads | Tally → TG (+ Sheet optional) |
| Analytics | Metrika (optional) |
| Host | Timeweb static |

**Переносится в product:** Metrika ID, domain, UTM schema

## Product puzzle (week 2+)

| Piece | Choice |
|-------|--------|
| Frontend | Next.js 15 / Vite + React |
| UI | shadcn + Tailwind |
| Host | Timeweb / Selectel |
| DB | PostgreSQL |
| Auth | Yandex ID + JWT / email |
| Analytics | Yandex Metrika |
| Pay (sprint) | Waitlist — **88 SHOULD post-sprint** YooKassa |

## Puzzle table

| Пазл | Тянет за собой | Дружит с | Не дружит | Override если… |
|------|----------------|----------|-----------|----------------|
| B2B winner | demo CTA, seat pricing | Web, Metrika | B2C impulse checkout | ICP 100% в TG |
| Next.js | SSR, API routes | Postgres, Timeweb | SQLite serverless | landing-only |
| Timeweb | managed Postgres, RU IP | YooKassa, Metrika | Vercel-only | — |
| Yandex ID | OAuth, RU users | JWT | Clerk, Google-only | email-only faster |
| Tally | fast validation | sprint | n8n day 0 | Next /api/lead |
| GitHub | CI → deploy | any RU host | prod on GitHub | — |

## Ripple matrix

| Меняем | Обязательно пересмотреть |
|--------|--------------------------|
| Next → Vite SPA | hosting, SEO, API placement |
| Timeweb → Vercel | DB, RU latency, Clerk risk |
| Tally → n8n | ops time — **15 SKIP** until >10 leads/day |
| Web → TG Mini App | весь frontend, payments |

## Bundle score (0–10)

| Критерий | Score | Note |
|----------|-------|------|
| RU без VPN (вся связка) | /10 | |
| Solo FE velocity | /10 | |
| Validation speed | /10 | |
| Path to first ₽ | /10 | waitlist OK |
| Ops burden | /10 | |
| **Total** | /10 | ≥7 или риск записан |

## Changes log

| Date | Piece | From → To | Reason | Ripple updated |
|------|-------|-----------|--------|----------------|
| | | | | |
