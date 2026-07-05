# VoiceAgent

Offline-first Android voice agent that controls apps via AccessibilityService, local speech stack, and on-device LLM routing.

## Архитектура

```mermaid
flowchart TD
    app[:app] --> coreDomain[:core:domain]
    app --> coreCommon[:core:common]
    app --> coreUi[:core:ui]
    app --> featureDashboard[:feature:dashboard]
    app --> featurePlayground[:feature:playground]
    app --> featureSettings[:feature:settings]

    app --> dataAccessibility[:data:accessibility]
    app --> dataTools[:data:tools]
    app --> dataLlm[:data:llm]
    app --> dataSpeech[:data:speech]
    app --> dataModels[:data:models]
    app --> dataSettings[:data:settings]

    dataAccessibility --> coreDomain
    dataTools --> coreDomain
    dataLlm --> coreDomain
    dataSpeech --> coreDomain
    dataModels --> coreDomain
    dataSettings --> coreDomain

    featureDashboard --> coreCommon
    featureDashboard --> coreUi
    featureDashboard --> coreDomain
    featurePlayground --> coreCommon
    featurePlayground --> coreUi
    featurePlayground --> coreDomain
    featureSettings --> coreCommon
    featureSettings --> coreUi
    featureSettings --> coreDomain
```

## Модули

- `:app` — entry-point приложения, навигация, foreground-service и orchestration.
- `:core:domain` — чистые доменные модели/порты/use-cases без Android зависимостей.
- `:core:common` — общие MVI/корутины утилиты и application scope.
- `:core:ui` — Material3 тема и переиспользуемые UI компоненты.
- `:feature:dashboard` — статус сервиса, быстрый старт/стоп и health-блоки.
- `:feature:playground` — текстовый playground с логом этапов выполнения.
- `:feature:settings` — язык, режим маршрутизации, ASR и управление моделями.
- `:data:accessibility` — адаптеры AccessibilityService и исполнение UI действий.
- `:data:tools` — ToolRegistry и инструменты автоматизации/управления приложениями.
- `:data:llm` — локальные/гибридные LLM провайдеры и эвристический роутер.
- `:data:speech` — ASR (Whisper, built-in) и TTS интеграции.
- `:data:models` — каталог моделей и downloader с resume/progress.
- `:data:settings` — персистентные пользовательские настройки.

## Большие файлы вне git (модели и нативные либы)

Крупные бинарники исключены из репозитория (`.gitignore`) — их нужно положить локально **перед сборкой**:

| Файл | Размер | Куда положить | Где взять |
|---|---|---|---|
| `encoder.int8.onnx`, `decoder.int8.onnx` (Whisper-tiny) | ~99 МБ | `app/src/main/assets/models/whisper-tiny/` (рядом с уже закоммиченным `tokens.txt`) | sherpa-onnx Whisper model zoo — `k2-fsa/sherpa-onnx`, HF `csukuangfj/sherpa-onnx-whisper-tiny` |
| `sherpa-onnx-android.aar` | ~54 МБ | `libs/` | релизы `k2-fsa/sherpa-onnx` (Android AAR) |

> `tokens.txt` и `.gitkeep` **остаются в git** — не удалять.
> ⚠️ `libs/sherpa-onnx-1.12.39.aar` в сборке **не используется** (build ссылается только на `sherpa-onnx-android.aar`) — дубликат, можно удалить.
> LLM-модели (FunctionGemma ~290 МБ, Gemma 3n/4 E2B ~1.9 ГБ) скачиваются **в самом приложении** при первом запуске (Settings → Модели) — в git их и не было.

## Инструкции запуска

1. Убедись, что установлен Android SDK (API 35) и заполнен `local.properties`.
2. Собери приложение:
   ```bash
   ./gradlew assembleDebug
   ```
3. Установи APK на устройство API 34+:
   ```bash
   ./gradlew :app:installDebug
   ```
4. При первом запуске выдай разрешения на микрофон и уведомления.

## Демо-сценарий

1. Установи APK, запусти. Разреши микрофон и уведомления.
2. Перейди в Settings -> Модели LLM -> скачай FunctionGemma (~290 МБ) и Gemma 4 E2B (~1.9 ГБ).
3. Settings -> Accessibility -> "Открыть настройки Android" -> включи VoiceAgent в списке сервисов.
4. Вернись на Dashboard.
5. Попробуй через Playground:
   - "Открой YouTube" -> видишь в логе Routed->Simple, Planned с open_app, YouTube запускается.
   - "Открой YouTube и поставь на паузу первое видео" -> Routed->Agentic, Gemma 4 планирует два шага.
   - "Назад" -> Routed->Simple, возврат.
6. На Dashboard нажми Старт, скажи "Открой калькулятор" — увидишь Listening -> Processing -> Executing -> Idle.

## Ограничения MVP

- Часть сценариев UI-автоматизации зависит от структуры конкретного приложения и может быть нестабильной.
- Gemma4/OpenRouter покрыты частично: есть skeleton/ограниченная интеграция.
- Выбор активного распознавателя речи пока не полностью flow-driven во всех местах.
- Проверка/управление моделями пока без полноценного фонового менеджера очередей и retry-политик.

## Phase 2 Roadmap

- Нативный аудио-вход Gemma 4 и расширенная мультиязычная диаризация.
- Полный flow-based runtime switch ASR/LLM без перезапуска сессии.
- Более robust planner/executor (мультишаг, rollback, richer tool-calling telemetry).
- Расширенный download manager (work manager, pause/resume UI, checksum policy).
- E2E-инструментальные тесты на реальных Accessibility сценариях.
