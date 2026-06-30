# 🗺 Research — карта и путь

> Единая точка входа в research-фазу (Неделя 1). **Номера = порядок действий.** Идёшь сверху вниз.
> Метод (промпты, гайды) — в [`_method/`](_method/). Результаты — пронумерованные файлы здесь.

## Как читать значки

- 🤖 **Claude** делает (промпт из `_method/` → вставляешь ответ в numbered-файл)
- 🧑 **Ты** делаешь руками (браузер, выбор, сбор данных)
- ✅ готово · 🔄 в процессе · ⬜ не начато · ⚠️ есть риск/решение

---

## Путь (Неделя 1)

| № | Шаг | Кто | Метод (как) | Результат (куда) | Статус |
|---|-----|-----|-------------|------------------|--------|
| **00** | Как работать | 🧑 | [_method/00-how-to.md](_method/00-how-to.md) | — | ✅ |
| **01** | 7 идей + scoring | 🤖 | [_method/01-niche.md](_method/01-niche.md) | [01-niche-shortlist.md](01-niche-shortlist.md) | ✅ |
| **02** | 🔁 **Попытки** в нишу (конкуренты+спрос→verdict), **до 5** | 🤖+🧑 | [_method/02a-competitors.md](_method/02a-competitors.md) · [02b-market-data.md](_method/02b-market-data.md) | [attempts/](attempts/) | 🔁 4 done · A3 best (6/10) |
| **03** | Выбор winner | 🧑 | — (решает человек) | [03-winner.md](03-winner.md) | ⬜ |
| **04** | Landing brief | 🤖 | [_method/04-landing-brief.md](_method/04-landing-brief.md) | [04-landing-brief.md](04-landing-brief.md) | ⬜ |
| **05** | Каналы + outreach | 🤖 | [_method/05-channels.md](_method/05-channels.md) | [05-channels.md](05-channels.md) | ⬜ |
| **06** | Tech stack | 🤖 | [_method/06-stack-map.md](_method/06-stack-map.md) | [06-stack-map.md](06-stack-map.md) | ⬜ |
| **07** | Unit-экономика | 🧑+🤖 | [_method/02b-market-data.md](_method/02b-market-data.md) бл.3 | [07-unit-econ.md](07-unit-econ.md) | ⬜ |
| **08** | Go/no-go gate | 🧑 | — | [08-experiment-log.md](08-experiment-log.md) | ⬜ |

➡️ **Что дальше:** A3 `vertical-ai-support` — **frontrunner 6/10** (лучший WTP+Build, ломает паттерн «free Сбер»). Чтобы дотянуть до winner: **сузить вертикаль** (не клиники/школы — заняты) + **Вордстат** на спрос. Табло: [SUMMARY.md](SUMMARY.md).

---

## Где что лежит

```
research/
├── README.md            ← этот файл (карта)
├── SUMMARY.md           ← сравнение ниш + решения
├── _method/             ← КАК делать (промпты + гайды, не меняется)
│   ├── 00-how-to.md
│   ├── 01-niche.md           02a-competitors.md   02b-market-data.md
│   ├── 04-landing-brief.md   05-channels.md       06-stack-map.md
│   ├── governance.md         ← лимиты / выбор модели / цитаты
│   ├── claude-project.md     prompts-index.md
├── 01-niche-shortlist.md     ← результаты (нумерованы по шагам)
├── attempts/           ← 🔁 попытки в нишу (до 5), по файлу-досье
│   ├── 01-ai-doc-generator.md   (⛔ CLOSED 5/10)
│   ├── 02-samozanyatye.md       03-vertical-ai-support.md  (⬜ ждут)
├── 03-winner.md … 08-experiment-log.md
└── constraints/         ← РФ-правила (ru-vpn, tech-stack, form-factor)
```

## Текущий статус

- ✅ **01** niche-shortlist готов (7 идей, top-3: ai-doc-generator, samozanyatye, vertical-ai)
- 🔁 **02 attempts: 6 пройдено.** Лучшие: A5 6.5/10 🔒 (AI-продюсер курсов), A3 6/10 (vertical AI-support), **A6 5/10 ⚠️** (переоценён 7→5: GetCourse уже платит авторам КЗ в тенге, moat не держится). A1/A2/A4 4–5/10.
- 🔑 **Итог:** сильного moat соло не нашлось за 6 попыток. Развилка: (A) принять «modest-moat, win on execution» (A5±A6, строить на готовом стеке) или (B) продолжить охоту (диминишинг). См. [SUMMARY.md](SUMMARY.md).

Соседняя фаза (после winner): [../development/README.md](../development/README.md) · Календарь: [../SPRINT.md](../SPRINT.md) · Общая карта: [../OVERVIEW.md](../OVERVIEW.md)
