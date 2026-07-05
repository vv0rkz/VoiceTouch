# VoiceTouch

Рабочая папка продукта **VoiceTouch** — Android-приложение для голосового управления телефоном (Университет Иннополис, 2026).

Здесь лежат продуктовые документы, исследования, финансовая модель, генераторы презентации и офлайн-снэпшот лендинга. Исходный код приложения в этой папке не хранится.

## Структура

| Папка | Содержимое |
|---|---|
| `docs/` | Продуктовый документ, JTBD, гипотезы, анализ конкурентов |
| `economics/` | Unit-экономика: описание и генератор Excel |
| `presentations/` | Генератор PowerPoint-презентации |
| `research/` | Исследование рынка, контакты для интервью, отчёт RevenueCat |
| `landing/` | Офлайн-копия лендинга (сохранённая из браузера) |

## Зависимости

```bash
pip install -r requirements.txt
```

## Генерация артефактов

**Unit-экономика (Excel):**

```bash
python economics/create_unit_economics.py
```

Создаёт `economics/VoiceTouch_Unit_Economics.xlsx`.

**Презентация (PowerPoint):**

```bash
python presentations/create_presentation_v2.py
```

Создаёт `presentations/VoiceTouch_Presentation_v2.pptx`.

## Лендинг

⚠️ Прежняя живая версия на Replit **отключена**. Рабочий лендинг переехал в репозиторий: [development/projects/landing/voicetouch/](../../development/projects/landing/voicetouch/) (статический `index.html`, деплой на GitHub Pages).

Файлы в `landing/` здесь — оригинальный дизайн-снэпшот (браузерный «Save As») для референса; как есть не хостится (нет JS-бандла, часть секций скрыта анимацией).
