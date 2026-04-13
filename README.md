# Фитнесс Трекер

Мобильное Android-приложение для фитнес-трекинга и персональных AI-рекомендаций по тренировкам и питанию.

## Возможности

- учет привычек и ежедневной дисциплины;
- ведение тренировок (подходы, вес, повторения, история);
- трекинг питания и макроэлементов;
- профиль пользователя и цели;
- отчеты по прогрессу;
- AI-чат и генерация плана тренировок/питания.

## Технологии

- Kotlin + Jetpack Compose
- Navigation Compose
- Hilt (DI)
- Room (SQLite)
- Retrofit + OkHttp + Gson
- Coil
- Spring Boot backend (отдельный модуль `mindmuscle-backend`)

## Структура репозитория

```text
.
├── app/                   # Android приложение
├── mindmuscle-backend/    # Backend API для AI функционала
├── gradle/                # Gradle wrapper и version catalog
├── build.gradle.kts       # Root build config
└── settings.gradle.kts
```

Подробная архитектура: [`ARCHITECTURE.md`](./ARCHITECTURE.md)

## Быстрый старт (Android)

### Требования
- Android Studio (актуальная версия)
- Android SDK (minSdk 26+, compileSdk 36 по проекту)
- JDK 11 для Android-модуля

### Запуск
1. Открыть проект в Android Studio.
2. Синхронизировать Gradle.
3. Запустить конфигурацию `app` на эмуляторе/устройстве.

> В проекте задан `AI_BASE_URL` через `BuildConfig` в `app/build.gradle.kts`.
> При локальной разработке укажите доступный backend URL.

## Быстрый старт (Backend)

### Требования
- JDK 17

### Запуск
1. Перейти в модуль `mindmuscle-backend`.
2. Запустить Spring Boot приложение (`MindMuscleBackendApplication`).
3. Проверить health endpoint: `GET /api/ai/health`.

### Переменные окружения (Cloudflare AI)
- `CF_ACCOUNT_ID`
- `CF_API_TOKEN`
- `CF_AI_MODEL` (опционально, есть default)

## API (используемое в приложении)

- `POST /api/ai/chat`
- `POST /api/ai/generate/workout`
- `POST /api/ai/generate/nutrition`
- `GET /api/ai/health`

## Важные примечания

- Основные пользовательские данные хранятся локально в Room.
- Сессия хранится в SharedPreferences (`SessionManager`).
- В `MindMuscleApplication` выполняется миграция legacy данных в Room.

## Документация

- Архитектура и детальный разбор: [`ARCHITECTURE.md`](./ARCHITECTURE.md)
