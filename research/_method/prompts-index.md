# Промпты — индекс метода

> Все промпты и гайды research лежат здесь, в `_method/`. Навигация и статус — в [../README.md](../README.md). Как работать — [00-how-to.md](00-how-to.md).

## Карта промптов

| № | Промпт | Где запускать | Вход | Результат |
|---|--------|---------------|------|-----------|
| 01 | [01-niche.md](01-niche.md) | Claude (Project) | 2 txt из [assets/sources/](../../assets/sources/) | [01-niche-shortlist.md](../01-niche-shortlist.md) |
| 02a | [02a-competitors.md](02a-competitors.md) | Claude + web | top-3 из niche-shortlist | [attempts/](../attempts/) |
| 02b | [02b-market-data.md](02b-market-data.md) | 🧑 браузер | winner, competitors | 03-winner / 07-unit-econ |
| 04 | [04-landing-brief.md](04-landing-brief.md) | Claude | winner + competitors + Mobbin | [04-landing-brief.md](../04-landing-brief.md) |
| 05 | [05-channels.md](05-channels.md) | Claude | winner | [05-channels.md](../05-channels.md) + [08-experiment-log.md](../08-experiment-log.md) |
| 06 | [06-stack-map.md](06-stack-map.md) | Claude | winner, tech-stack, ru-vpn | [06-stack-map.md](../06-stack-map.md) |
| dev 1 | [01-spec.md](../../development/prompts/01-spec.md) | Claude (интервью) | winner, stack-map | [SPEC.md](../../development/projects/product/docs/SPEC.md) |
| dev 2 | [02-analytics.md](../../development/prompts/02-analytics.md) | Cursor Agent | product/validation | код + analytics-events |

## Задачи без промпта (делает человек)

winner (03), market-data в браузере (02b), Plan B прототип, outreach, go/no-go (08) — см. календарь [../../SPRINT.md](../../SPRINT.md).

## Как пользоваться

1. Открыть нужный `_method/0X-*.md` → скопировать блок «Промпт».
2. Запустить в Claude (для 02a — разрешить WebSearch).
3. Вставить ответ в соответствующий `research/0X-*.md`.

Claude Project setup: [claude-project.md](claude-project.md) · Governance (модели/лимиты/цитаты): [governance.md](governance.md)
