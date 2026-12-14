# Study App

> Кросплатформний застосунок для студентів, який об’єднує розклад занять, нотатки, таймер Pomodoro та ШІ-асистента в одному інтерфейсі.

---

##  Автор

- **ПІБ**: Бардин Олена Володимирівна
- **Група**: ФЕІ-36с
- **Керівник**: Демків Лідія Степанівна, кандидат фізико-математичних наук, доцент кафедри системного проектування
- **Дата виконання**: [14.09.2026]

---

##  Загальна інформація

- **Тип проєкту**: Кросплатформний застосунок (Android + Windows)
- **Мова програмування**: Kotlin
- **Фреймворки / Бібліотеки**: Kotlin Multiplatform, Compose Multiplatform, Ktor Client, kotlinx.serialization, KStore
- **Середовище розробки**: IntelliJ IDEA
- **Система збірки**: Gradle (Kotlin DSL)

---

##  Опис функціоналу

-  Завантаження розкладу з сайту деканату за назвою групи
-  Редагування розкладу: додавання, зміна та видалення пар
-  Створення нотаток та їх автоматичне тегування назвою поточного предмета за часом пари
-  Таймер Pomodoro
-  Чат із ШІ-асистентом на базі Google Gemini API
---

##  Опис основних класів / файлів

| Клас / Файл | Призначення |
|-------------|-------------|
| `MainScreen.kt` | Головний екран із навігацією та станом усіх вкладок |
| `ScheduleScreen.kt` | Екран розкладу, мережевий запит і діалоги редагування |
| `ScheduleParser.kt` | Моделі `Lesson`, `DaySchedule` і парсер HTML |
| `ScheduleStorage.kt` | Інтерфейс `FileStorage` і клас `ScheduleStorage` для JSON |
| `NotesScreen.kt` | Екран нотаток із відображенням тегів |
| `Note.kt` | Модель нотатки та функція `findCurrentSubject` |
| `PomodoroScreen.kt` | Екран таймера Pomodoro |
| `GeminiApi.kt` | Клас для запитів до Google Gemini API |
| `AiChatScreen.kt` | Екран чату з ШІ-асистентом |
| `AndroidFileStorage.kt` | Реалізація `FileStorage` для Android (`context.filesDir`) |
| `DesktopFileStorage.kt` | Реалізація `FileStorage` для десктопу (`java.io.File`) |

---

##  Як запустити проєкт "з нуля"

### 1. Встановлення інструментів

- JDK 17 або новіший (Eclipse Temurin, Corretto тощо)
- IntelliJ IDEA
- Android SDK (для збірки Android-версії)

## 2. Клонування репозиторію

```bash
git clone https://github.com/OlenaBardyn/CourseWork2026_StudyApp.git
cd CourseWork2026_StudyApp
```

## 3. Налаштування `JAVA_HOME`

**Windows:**

```cmd
set JAVA_HOME=C:\Path\To\JDK
set PATH=%JAVA_HOME%\bin;%PATH%
```

## 4. Запуск десктопної версії

```cmd
gradlew :desktopApp:run
```

## 5. Збірка `.exe` для Windows

```cmd
gradlew :desktopApp:packageExe
```

Готовий файл з'явиться у:

```text
desktopApp\build\compose\binaries\main\exe\
```

## 6. Збірка `.apk` для Android

```cmd
gradlew :androidApp:assembleDebug
```

Готовий файл з'явиться у:

```text
androidApp\build\outputs\apk\debug\app-debug.apk
```

---


## ️Інструкція для користувача

1. **Вкладка «Розклад»** — введіть назву групи та натисніть «Отримати розклад». Після завантаження можна редагувати пари (олівець), видаляти (кошик) або додавати нові (плюс).
2. **Вкладка «Помодоро»** — натисніть «Старт», щоб почати відлік. Тривалість фокусу та перерви можна змінити.
3. **Вкладка «ШІ Чат»** — введіть запитання та натисніть «Надіслати». 
4. **Вкладка «Нотатки»** — введіть текст і натисніть «Додати». Якщо зараз іде пара, нотатка автоматично отримає тег із назвою предмета.

---

## Проблеми і рішення

| **Проблема** | **Рішення** |
| :--- | :--- |
| Помилка 503 від Gemini | Тимчасова перевантаженість сервера; спробувати пізніше або іншу модель. |
| `JAVA_HOME is not set` | Прописати `JAVA_HOME` у змінних середовища Windows. |


---

## 🧾 Використані джерела / література

1. Kotlin Multiplatform. Android Developers. URL: https://developer.android.com/kotlin/multiplatform 
2. Get started with Kotlin Multiplatform. Kotlin Documentation. URL: https://kotlinlang.org/docs/multiplatform/get-started.html 
3. Discover the project structure. Kotlin Documentation. URL: https://kotlinlang.org/docs/multiplatform/multiplatform-discover-project.html 
4. Лукаш Д. І., Ольховська О. В. Розробка мобільних додатків: сучасні інструменти та технології. Ministry of Education and Science of Ukraine VN Karazin Kharkiv National University. С. 167.
5. Punia A. et al. Evaluating Kotlin Multiplatform: Superior cross-platform development. Proceedings of the International Conference on Innovative Computing & Communication (ICICC 2024). 2024.
6. Jemerov D., Isakova S. Kotlin in Action. Simon and Schuster, 2017. 450 с.
7. Google Gemini API. Google AI for Developers. URL: https://ai.google.dev/gemini-api/docs 