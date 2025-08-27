# 🏢 AkvaHolding Mobile

<div align="center">
  <img src="app/src/main/res/drawable/logoakva.png" alt="AkvaHolding Logo" width="200"/>
  
  [![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
  [![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
  [![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg)](https://android-arsenal.com/api?level=21)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
</div>

## 📱 О приложении

**AkvaHolding Mobile** - это современное мобильное приложение для управляющей компании "АкваХолдинг". Приложение предоставляет жильцам удобный доступ к информации о доме, новостям, тарифам и другим важным услугам.

## ✨ Основные функции

- 🏠 **Информация о компании** - подробная информация об управляющей компании
- 📰 **Новости** - актуальные новости и объявления для жильцов
- 💰 **Информация о платежах** - тарифы и информация о коммунальных услугах
- ❓ **Вопросы и ответы** - часто задаваемые вопросы и ответы
- 📞 **Контакты** - контактная информация и способы связи
- 🅿️ **Парковка** - информация о парковочных местах

## 🛠️ Технологии

- **Язык программирования:** Kotlin
- **Минимальная версия Android:** API 21 (Android 5.0)
- **Архитектура:** Activity-based
- **UI:** XML layouts с Material Design элементами

## 📋 Структура проекта

```
app/
├── src/main/
│   ├── java/com/akva/akvaholdingmobile/
│   │   ├── MainActivity.kt              # Главная активность
│   │   ├── SecondActivity.kt            # Вторая активность
│   │   ├── AboutCompanyActivity.kt      # О компании
│   │   ├── InformationActivity.kt       # Информация
│   │   ├── PaymentInfoActivity.kt       # Информация о платежах
│   │   ├── QuestionsActivity.kt         # Вопросы и ответы
│   │   ├── News.kt                      # Новости
│   │   └── EmailHelper.kt               # Помощник для email
│   ├── res/
│   │   ├── layout/                      # XML макеты
│   │   ├── drawable/                    # Изображения и иконки
│   │   ├── values/                      # Строки, цвета, стили
│   │   └── mipmap/                      # Иконки приложения
│   └── AndroidManifest.xml
```

## 🚀 Установка и запуск

### Предварительные требования

- Android Studio Arctic Fox или новее
- JDK 8 или выше
- Android SDK API 21+

### Шаги установки

1. **Клонируйте репозиторий:**
   ```bash
   git clone https://github.com/Uz11ps/AkvaholdingMobileback.git
   cd AkvaholdingMobileback
   ```

2. **Откройте проект в Android Studio:**
   - Запустите Android Studio
   - Выберите "Open an existing project"
   - Найдите и выберите папку проекта

3. **Синхронизируйте проект:**
   - Android Studio автоматически предложит синхронизировать Gradle
   - Дождитесь завершения синхронизации

4. **Запустите приложение:**
   - Подключите Android устройство или запустите эмулятор
   - Нажмите кнопку "Run" (▶️) в Android Studio

## 📱 Скриншоты

<div align="center">
  <img src="screenshots/main_screen.png" alt="Главный экран" width="200"/>
  <img src="screenshots/news_screen.png" alt="Экран новостей" width="200"/>
  <img src="screenshots/payment_screen.png" alt="Экран платежей" width="200"/>
</div>

## 🔧 Сборка релиза

Для создания релизной версии приложения:

```bash
./gradlew assembleRelease
```

Готовый APK файл будет находиться в `app/build/outputs/apk/release/`

## 📄 Лицензия

Этот проект распространяется под лицензией MIT. Подробности в файле [LICENSE](LICENSE).

## 👥 Команда разработки

- **Разработчик:** [Uz11ps](https://github.com/Uz11ps)

## 📞 Контакты

Если у вас есть вопросы или предложения по улучшению приложения, пожалуйста, создайте [Issue](https://github.com/Uz11ps/AkvaholdingMobileback/issues) или свяжитесь с нами.

---

<div align="center">
  Сделано с ❤️ для жильцов АкваХолдинг
</div>
