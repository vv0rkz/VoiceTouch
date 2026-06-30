# Промпт 05 — Stack map (среда)

> **79 SHOULD** после tech-stack

## Как применять

|                    |                                                                                                                                                             |
| ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Где запускать**  | **Claude**                                                                                                                                                 |
| **Что приложить**  | [winner.md](../03-winner.md), [tech-stack.md](../constraints/tech-stack.md), [ru-vpn-checklist.md](../constraints/ru-vpn-checklist.md) |
| **Куда сохранить** | [../06-stack-map.md](../06-stack-map.md)                                                                                               |
| **Проверка**       | **Ты** — approve bundle score ≥7 перед четвергом                                                                                                           |
| **Cursor**         | вставить mermaid + таблицы в `stack-map.md`                                                                                                                 |

Перед промптом: заполни [tech-stack.md](../constraints/tech-stack.md) (Claude или 15 мин вручную).

Сводка: [prompts/README.md](../README.md)

```
Язык: описания в таблицах — на русском; mermaid labels можно EN.
В ответе — только markdown для stack-map.md.

Inputs:
- ../03-winner.md
- ../constraints/tech-stack.md
- ../constraints/form-factor.md (default Web)
- ../constraints/ru-vpn-checklist.md

Заполни ../06-stack-map.md:
1. Mermaid: validation puzzle (Static+Tally) vs product puzzle (Next+Postgres+Yandex ID).
2. Puzzle table 8+ строк — включить Tally vs n8n (15 SKIP).
3. Ripple matrix.
4. Bundle score 0–10 — отметить риск, если <7.
5. Анти-паттерны: CampusBook (Supabase/Vercel) и Happy News (Clerk/Fly).

Человек должен approve bundle score до сборки лендинга в четверг.
Do not deploy. Do not write application code.
```
