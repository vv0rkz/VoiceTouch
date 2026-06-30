# Промпт 04 — Channels + cold template (среда)

> **96 MUST** выполнить outreach · **48 NICE** этот файл

## Как применять

|                    |                                                                                                                                                                        |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Где запускать**  | **Claude**                                                                                                                                                            |
| **Что приложить**  | [winner.md](../03-winner.md) — ICP, one-liner; [competitors/{slug}.md](../attempts/) — § Traffic (Dominant channel) |
| **Куда сохранить** | секция `## Channels` в [experiment-log.md](../08-experiment-log.md) + при необходимости [outreach-templates.md](../05-channels.md) |
| **Проверка**       | —                                                                                                                                                                    |
| **Cursor**         | вставить шаблоны в md-файлы; **отправка** сообщений пт–сб — **ты** в TG/LinkedIn                                                                                      |

Сводка: [prompts/README.md](../README.md)

> **RU B2B-каналы (конкретика):** профильные TG-чаты по нише и по роли ICP, vc.ru (посты + комментарии), Habr / Habr Career, отраслевые Telegram-каналы и их чаты, LinkedIn (если ICP там есть), холодные письма по найденным контактам. Тон cold outreach — по принципам «The Mom Test»: спрашивай про прошлое и реальную боль, не продавай в первом сообщении.

> **Вход из Лекции 6:** если заполнен [competitors § Traffic](02a-competitors.md) — используй **Dominant channel → our entry** как приоритет канала (после [06-market-data-grounding](02b-market-data.md)).

```
ICP: {роль, размер компании}
Winner one-liner: {из ../03-winner.md}
Dominant channel (конкуренты): {из competitors/{slug}.md § Traffic, если есть}

Язык: шаблоны писем и постов — на русском.
В ответе — только markdown для experiment-log / outreach-templates.

Добавь в ../08-experiment-log.md (новая секция ## Channels):
- Top-5 каналов под этот ICP (конкретные типы TG-чатов, Habr Career, LinkedIn,
  vc.ru — называй конкретно, под нишу).
- Укажи, какой канал совпадает с Dominant channel конкурентов (SimilarWeb).
- Cold-шаблон 3 строки (проблема → оффер → CTA на demo/waitlist), тон «Mom Test».
  CTA URL: Plan A landing или Plan B prototype URL из landing-brief.
- 3 варианта поста для TG-чатов (короткие).

Также обнови ../05-channels.md, если шаблоны отличаются от дефолтных.

B2B: cold > ads (17 SKIP TG Ads на спринте).
```
