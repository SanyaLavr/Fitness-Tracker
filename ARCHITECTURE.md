# Архитектура Фитнесс Трекер

Документ описывает фактическую архитектуру проекта по текущему коду репозитория (`app` + `mindmuscle-backend`).

## 1. Обзор проекта

`Фитнесс Трекер` — Android-приложение для фитнес-трекинга с AI-коучем:
- привычки;
- тренировки и история подходов;
- питание и макроэлементы;
- профиль и цели;
- аналитика прогресса;
- AI-чат и генерация рекомендаций.

Платформа:
- Android (мобильный клиент);
- backend-модуль Spring Boot для AI API.

## 2. Технологический стек

### Android (`app`)
- Язык: `Kotlin`
- UI: `Jetpack Compose` (`material3`)
- Навигация: `navigation-compose`
- DI: `Hilt`
- Хранение: `Room` + `SharedPreferences` (сессия)
- Сеть: `Retrofit` + `OkHttp` + `Gson`
- Изображения: `Coil`
- State: `ViewModel` + `StateFlow` + Compose state

### Backend (`mindmuscle-backend`)
- Язык: `Kotlin`
- Framework: `Spring Boot`
- HTTP client: `WebClient` (WebFlux)
- Интеграции: Cloudflare Workers AI, Gemini (условно)

## 3. Архитектурный паттерн

Используется **MVVM + Clean-like layering**:
- `presentation`: экраны и `ViewModel`;
- `domain`: модели, интерфейсы репозиториев, use case;
- `data`: реализации репозиториев, Room/DAO/entities, Retrofit.

```mermaid
flowchart TD
    UI[Compose Screens] --> VM[ViewModels]
    VM --> UC[Use Cases]
    UC --> RI[Repository Interfaces]
    RI --> RIMPL[Repository Implementations]

    RIMPL --> ROOM[Room DAO + Entities]
    RIMPL --> PREFS[SessionManager / SharedPreferences]
    RIMPL --> NET[Retrofit API]
    RIMPL --> FILES[Internal Files]

    NET --> BE[Spring Boot AI Backend]
```

## 4. Модули и их ответственность

### `app/src/main/java/com/example/mindmuscle`
- `navigation/NavGraph.kt`: root-граф + tab-граф.
- `di/*`: DI-модули (`DatabaseModule`, `RepositoryModule`, `AppModule`).
- `domain/*`: контракты и бизнес-логика (`usecase`, `model`, `repository`).
- `data/*`:
  - `local/*`: Room, DAO, entities, mapping, session;
  - `remote/*`: DTO, Retrofit API client;
  - `repository/*`: реализации доступа к данным.
- `presentation/*`: UI экраны и `ViewModel` по фичам.
- `components/*`, `ui/*`: переиспользуемые UI-компоненты/тема.

### `mindmuscle-backend/src/main/kotlin/com/mindmuscle`
- `controller/AiCoachController.kt`: REST endpoints `/api/ai/*`.
- `service/*`: генерация ответов через Cloudflare/Gemini.
- `model/*`: request/response DTO backend API.

## 5. Данные и хранение

Основная БД: `Room` (`AppDatabase`, version `3`).

Таблицы:
- `users`
- `habits`
- `habit_completions`
- `workout_sessions`
- `workout_exercises`
- `set_entries`
- `food_entries`
- `macro_targets`
- `chat_messages`
- `progress_photos`
- `weight_log`

Миграции:
- `MIGRATION_1_2`: добавление `chat_messages`.
- `MIGRATION_2_3`: `progress_photos` и `weight_log`.

Дополнительно:
- `SessionManager` хранит сессию в `SharedPreferences`.
- `LegacyPrefsMigrator` переносит legacy данные в Room.
- Фото прогресса в `filesDir/progress_photos`.

## 6. State Management

Глобально/долго живущее состояние:
- `SessionManager.currentUserIdFlow`
- `Flow` из Room DAO (через репозитории)

Экранное состояние:
- в `ViewModel` через `StateFlow`/Compose state.

Обновление:
UI -> ViewModel -> UseCase/Repository -> DAO/API -> Flow -> UI.

## 7. Навигация

Root routes:
- `splash`
- `onboarding`
- `login`
- `forgot_password`
- `survey`
- `main`

Main tab routes:
- `habits`
- `report`
- `workout`
- `coach`
- `nutrition`
- `profile`

Внутренние маршруты:
- `active_workout?repeatId={repeatId}`
- `workout_detail/{workoutId}`
- `edit_profile`

```mermaid
flowchart TD
    Splash[splash] -->|not logged in| Onboarding[onboarding]
    Splash -->|guest or survey completed| Main[main]
    Splash -->|logged in, survey not completed| Survey[survey]

    Onboarding --> Login[login]
    Login --> Forgot[forgot_password]
    Login -->|success| Main
    Login -->|survey needed| Survey
    Survey --> Main

    Main --> Habits[habits]
    Main --> Report[report]
    Main --> Workout[workout]
    Main --> Coach[coach]
    Main --> Nutrition[nutrition]
    Main --> Profile[profile]

    Workout --> Active[active_workout]
    Workout --> Detail[workout_detail/{workoutId}]
    Profile --> Edit[edit_profile]
```

## 8. API и внешние сервисы

Android -> backend:
- Base URL: `BuildConfig.AI_BASE_URL` (из `app/build.gradle.kts`)
- `POST /api/ai/chat`
- `POST /api/ai/generate/workout`
- `POST /api/ai/generate/nutrition`

Backend:
- `POST /api/ai/chat`
- `POST /api/ai/generate/workout`
- `POST /api/ai/generate/nutrition`
- `GET /api/ai/health`

Интеграции:
- Cloudflare Workers AI (`CF_ACCOUNT_ID`, `CF_API_TOKEN`, `CF_AI_MODEL`)
- Gemini (`gemini.api-key`, `gemini.api-url`) — условная активация

## 9. Ключевые сценарии

### Инициализация
1. `MindMuscleApplication` запускает миграцию и обновляет auth cache.
2. `MainActivity` поднимает Compose root.
3. `SplashScreen` выбирает маршрут по auth/survey статусу.

### Аутентификация
1. `AuthViewModel` вызывает `SignInUseCase`/`SignUpUseCase`.
2. `AuthRepositoryImpl` работает с `UserDao`, `SessionManager`.
3. После логина определяется post-login маршрут (`Main` или `Survey`).

### Тренировка
1. `WorkoutHistoryScreen` показывает историю.
2. `ActiveWorkoutScreen` собирает упражнение/подходы.
3. `ActiveWorkoutViewModel.completeWorkout()` сохраняет сессию в Room.
4. История обновляется через Flow.

## 10. Конфигурация

Ключевые файлы:
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `gradle/libs.versions.toml`
- `mindmuscle-backend/src/main/resources/application.yml`

Build variants:
- Android: `debug`, `release`
- flavors: не обнаружены

---

Если архитектура будет меняться (новые модули/feature flags/внешняя auth), документ стоит обновлять вместе с релизами.
