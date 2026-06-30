# MVP продукта — каркас спринта

> **99 MUST** week 2 core + deploy · **94 MUST** week 3 demo calls

Roadmap: [docs/roadmap/ROADMAP.md](docs/roadmap/ROADMAP.md)

## Before code

- [ ] **99 MUST** go/no-go passed (`research/08-experiment-log.md`)
- [ ] **77 SHOULD** `docs/SPEC.md` approved
- [ ] **79 SHOULD** `research/06-stack-map.md` product puzzle confirmed

## Default product stack (tech-stack.md)

- Next.js 15 or Vite + React
- shadcn + Tailwind
- PostgreSQL on Timeweb/Selectel
- Yandex ID or email auth
- Yandex Metrika

## Skip on sprint

- **16 SKIP** full test/arch-lint gate
- **20 SKIP** YooKassa until ≥3× «заплатил бы»
- **13 SKIP** n8n

## Structure (create when SPEC approved)

```
projects/product/
├── docs/
│   ├── SPEC.md
│   └── roadmap/
│       ├── ROADMAP.md
│       ├── CURRENT_RELEASE.md
│       └── CURRENT_INCREMENT.md
├── design-system/     # 76 SHOULD tokens
└── (app source TBD in SPEC)
```

Public MVP URL: _______________
