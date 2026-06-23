# FindSMTH

Android-приложение: сфотографируй предмет — получи коллекционную карточку в стиле Pokemon GO с помощью Google Gemini AI.

## Возможности MVP

- Камера для съёмки предметов (CameraX)
- AI-анализ фото через Gemini API (бесплатный tier)
- Коллекционные карточки с редкостью, CP, атакой и защитой
- Локальная коллекция (Room)
- Русский и English интерфейс

## Требования

- Android Studio Ladybug или новее
- JDK 17
- Android SDK 35
- Устройство/эмулятор с API 26+
- Бесплатный Gemini API key: [aistudio.google.com](https://aistudio.google.com)

## Как получить API key

1. Откройте [Google AI Studio](https://aistudio.google.com)
2. Войдите в Google-аккаунт
3. Перейдите в **Get API key** → **Create API key**
4. Скопируйте ключ
5. В приложении: **Настройки** → вставьте ключ → **Сохранить**

## Сборка и запуск

1. Откройте папку `FindSMTH` в Android Studio
2. Дождитесь синхронизации Gradle
3. Подключите устройство или запустите эмулятор с камерой
4. Run ▶ `app`

Из командной строки (нужен Android SDK и `gradlew`):

```bash
./gradlew assembleDebug
```

## Использование

1. При первом запуске добавьте Gemini API key в настройках
2. Нажмите кнопку камеры на главном экране
3. Сфотографируйте предмет
4. Дождитесь генерации карточки (~3–10 сек)
5. Карточка сохранится в коллекцию автоматически

## Сервер (для публикации)

Бэкенд в папке `server/` — аккаунты, синхронизация коллекции, общая лента, фото, дуэли.

**Бесплатный деплой:** [Render.com](https://render.com) — см. `server/README.md` и `render.yaml`.

После деплоя добавьте в `local.properties`:

```properties
API_BASE_URL=https://ваш-сервер.onrender.com
```

Пересоберите APK. В **Настройках** → **Аккаунт FindSMTH** → регистрация → синхронизация.

## Стек

- Kotlin + Jetpack Compose
- CameraX, Room, Retrofit, Coil, DataStore
- Gemini 2.0 Flash API

## Структура

```
app/src/main/java/com/findsmth/
├── data/          # Room, Gemini API, репозитории
├── domain/        # Модели
├── ui/            # Экраны и навигация
└── util/          # Утилиты для изображений
```
