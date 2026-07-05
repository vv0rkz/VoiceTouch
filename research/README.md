# 🗺 Research — карта

> Диплом-исследование. **Активный продукт — [VoiceTouch](product/voicetouch.md)** (Android, голосовое управление, офлайн, RU). Здесь — только продуктовые доки VoiceTouch. Прежнее исследование (поиск ниши, попытки, методички ханта) и прежний продукт-кандидат Reins перенесены в **[../archive/](../archive/README.md)**.

## product/ — VoiceTouch

| Файл | Что это |
|------|---------|
| [product/voicetouch.md](product/voicetouch.md) | **Продукт: VoiceTouch** — one-liner, сегмент, moat-гипотеза, команда, риски |
| [product/market.md](product/market.md) | рынок (TAM/SAM/SOM) + конкуренты (матрица 5 осей) + ReviewInsight + УТП |
| [product/unit-economics.md](product/unit-economics.md) | юнит-экономика (trial→подписка, LTV/CAC ≈3,6, 3 сценария, честный вывод) |
| [product/constraints.md](product/constraints.md) | стек (Android · on-device AI · Accessibility Service · RuStore/Play) |
| [product/diploma-criteria.md](product/diploma-criteria.md) | критерии диплома → карта на VoiceTouch |
| [product/course-requirements.md](product/course-requirements.md) | требования курсов (no-code / unit-economics) → VoiceTouch |

## Папки

```
research/
├── README.md      ← этот файл
└── product/       ← VoiceTouch: voicetouch · market · unit-economics · constraints · diploma-criteria · course-requirements
```

## Прежнее исследование → архив

Весь прежний поиск ниши и продукт-кандидат Reins — в [../archive/](../archive/README.md):
- `archive/discovery/` — путь поиска (journey · thesis · sweep-results · SUMMARY) + эвалы направлений
- `archive/attempts/` — журнал-досье по 13 нишам (01–13)
- `archive/_method/` — методички ханта (sweep · transplant-hunt · **mom-test** — переиспользуется в VoiceTouch-custdev)
- `archive/reins/` — прежний продукт-кандидат Reins (полный комплект доков)

## Статус

- ✅ **Продукт выбран и исследован:** [VoiceTouch](product/voicetouch.md) · рынок + конкуренты + экономика посчитаны.
- 🟡 **Custdev проведён** (4 реальных интервью, сигнал H1/H3/H6; добор до N=8–12) → [../development/notes/custdev-log.md](../development/notes/custdev-log.md).
- ⬜ **Дальше:** трафик на лендинг → WTP → пилот → метрики → PMF. Продукт/сборка: [../development/README.md](../development/README.md) · карта: [../README.md](../README.md).
