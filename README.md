# Notebook — Кроссплатформенное приложение для заметок

**Notebook** — это современное кроссплатформенное приложение для создания и управления заметками, разработанное на **Kotlin Multiplatform (KMP)** и **Compose Multiplatform** для **Android** и **iOS**. 

Приложение использует единую бизнес-логику, единый интерфейс на Compose и локальное хранилище данных на базе **SQLDelight**.

---

## Скриншоты

|              Главный экран               |            Редактор заметок            |        Поиск заметок        |
|:----------------------------------------:|:--------------------------------------:|:---------------------------:|
| ![Главный экран](readme/Main_Screen.png) | ![Редактор заметок](readme/Editor.png) | ![Поиск](readme/Search.png) |

---

## Основные возможности

* **Создание и редактирование заметок (Rich Text Editor):**
  * Полноценное форматирование текста: жирный шрифт (**Bold**), курсив (*Italic*), маркированные (•) и нумерованные (1.) списки.
  * Автоматическое сохранение заметок при вводе (Debounce Auto-Save) без необходимости нажимать кнопку «Сохранить».
  * Автоматическое удаление пустых заметок при выходе или очистке содержимого.
  * Заметка хранится в html-формате

* **Поиск:**
  * Поиск по заголовку и содержимому заметок.
  * Оптимизированный ввод с задержкой 300 мс (`debounce`) для плавного работы UI.

* **Кроссплатформенность и офлайн-режим:**
  * Полностью локальное хранилище базы данных SQLite.
  * Единая база кода для Android и iOS.

---

## Технологический стек и библиотеки

### Ядро и Фреймворки
* **[Kotlin Multiplatform (KMP)](https://kotlinlang.org/docs/multiplatform.html)** — общая бизнес-логика для Android и iOS.
* **[Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)** — единый UI фреймворк для всех платформ.

### Архитектура и ДИ
* **[Koin](https://insert-koin.io/)** (`koin-core`, `koin-android`, `koin-compose`, `koin-compose-viewmodel`) — внедрение зависимостей (Dependency Injection).
* **[Jetpack Navigation 3](https://developer.android.com/guide/navigation)** (`navigation3-ui`) — современная декларативная навигация между экранами.
* **MVVM / Clean Architecture** — разделение на слои `Domain`, `Data` и `UI`.

### База данных и реактивность
* **[SQLDelight](https://cashapp.github.io/sqldelight/)** (`sqldelight-android`, `sqldelight-native`) — локальная база данных SQLite с автогенерацией оперирующих типов на Kotlin.
* **[Kotlinx Coroutines & Flow](https://github.com/Kotlin/kotlinx.coroutines)** — асинхронность и реактивные потоки данных (`StateFlow`, `snapshotFlow`).
* **[Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization)** — сериализация данных и типов навигации.

### Компоненты UI
* **[RichEditor Compose](https://github.com/moh-rejeb/richeditor-compose)** — редактор форматированного текста.
* **Material 3** — компоненты интерфейса

### Тестирование и CI/CD
* **[Kotlinx Coroutines Test](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)** & **Kotlin Test** — Unit-тесты для ViewModel и доменной логики.
* **GitHub Actions** (`android.yml`, `ios.yml`) — автоматический запуск Unit-тестов и сборки проектов для Android и iOS при каждом Pull Request.

---

## Запуск проекта

### Требования
* **Android Studio** (Ladybug / Jellyfish или новее) с установленным плагином *Kotlin Multiplatform*.
* **Xcode** 15+ (для запуска и сборки iOS версии на macOS).
* **JDK 17+**.

### Сборка и запуск приложения

* **Android:**
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
  Или выберите конфигурацию `androidApp` и нажмите запустите в Android Studio.
* **iOS:**
  Не тестировал. Не имею Apple
---

## Unit-тесты

В проекте покрыта Unit-тестами бизнес-логика (`Note`), ViewModel (`MainScreenViewModel`, `SearchViewModel`, `NoteEditorViewModel`) и создан `FakeNoteRepository`.
* **Все тесты модуля `shared`:**
  ```bash
  ./gradlew :shared:allTests
  ```
* **Android Host Unit-тесты (быстрый запуск на JVM):**
  ```bash
  ./gradlew :shared:testAndroidHostTest
  ```
* **iOS Simulator Unit-тесты (на macOS):**
  ```bash
  ./gradlew :shared:iosSimulatorArm64Test
  ```
