# Автоматизированные тесты для веб и мобильного приложения Wikipedia

## Описание проекта

Проект содержит автоматизированные тесты для:

- **Веб-сайта** en.wikipedia.org (9 тестов)
- **Мобильного приложения** Wikipedia (8 тестов)

## Технологии

- Java 11
- Selenium WebDriver
- Appium
- TestNG
- Maven

## Требования

1. Установить **Java 11+**
2. Установить **Maven**
3. Установить **Chrome** браузер

**Для мобильных тестов:**
1. Установить **Node.js** и **npm**
2. Установить **Appium**: `npm install -g appium`
3. Установить драйвер UiAutomator2: `appium driver install uiautomator2`
4. Установить **Android Studio**
5. Создать эмулятор Android (API 28+)
6. Установить приложение Wikipedia на эмулятор

## Запуск всех тестов

```bash
mvn clean test
```

![Все тесты](photo_2025-12-21_18-49-10.jpg)

**Результат:**
- Веб-тесты: 9/9 ✅
- Мобильные тесты: 8/8 ✅
- **Всего: 17 тестов пройдено успешно**

---

## 1. Веб-тесты (сайт en.wikipedia.org)

### Запуск только веб-тестов

```bash
mvn test -Dtest=WikipediaWebTests
```

### Список тестов:

1. `testMainPageLoadsSuccessfully` - Проверка загрузки главной страницы
2. `testSearchFunctionalityReturnsResults` - Проверка функциональности поиска
3. `testSearchWithMultipleQueries` - Параметризованный тест поиска (4 запроса)
4. `testRandomArticleNavigation` - Навигация к случайной статье
5. `testArticleStructureAndElements` - Проверка структуры статьи
6. `testSearchInputInteractivityAndSuggestions` - Интерактивность поиска
7. `testFeaturedArticleSectionOnMainPage` - Раздел избранной статьи
8. `testPageFooterAndNavigationElements` - Footer и навигация
9. `testArticleReferencesVerification` - Проверка ссылок в статье

**Дополнительные опции:**

```bash
# Запуск в Firefox
mvn test -Dtest=WikipediaWebTests -Dbrowser=firefox

# Запуск в headless режиме
mvn test -Dtest=WikipediaWebTests -Dheadless=true
```

---

## 2. Мобильные тесты (приложение Wikipedia)

### Подготовка

Приложение включено в проект: `app-alpha-universal-release.apk`

### Шаг 1: Запуск Android эмулятора

```bash
# Просмотр доступных эмуляторов
emulator -list-avds

# Запуск эмулятора
emulator -avd Pixel_5
```

![Эмулятор запущен](photo_2025-12-21_18-36-27.jpg)

Проверьте подключение:
```bash
adb devices
```

Должно отобразиться:
```
List of devices attached
emulator-5554   device
```

### Шаг 2: Установка приложения на эмулятор

```bash
adb -s emulator-5554 install app-alpha-universal-release.apk
```

![Приложение установлено](photo_2025-12-21_18-36-04.jpg)

### Шаг 3: Запуск Appium сервера

**Откройте новый терминал** и запустите:

```bash
appium -p 4723
```

![Appium запущен](photo_2025-12-21_18-48-37.jpg)

Сервер должен запуститься на `http://127.0.0.1:4723`

### Шаг 4: Запуск тестов

**Откройте еще один терминал** и выполните:

#### Windows (PowerShell)

```powershell
$env:ANDROID_HOME="C:\Users\YourUser\AppData\Local\Android\Sdk"
$env:ANDROID_SDK_ROOT="C:\Users\YourUser\AppData\Local\Android\Sdk"
mvn test -Dtest=WikipediaMobileAppTests
```

#### macOS/Linux

```bash
export ANDROID_HOME=$HOME/Library/Android/sdk
export ANDROID_SDK_ROOT=$HOME/Library/Android/sdk
mvn test -Dtest=WikipediaMobileAppTests
```

### Список тестов:

1. `testMainScreenDisplayed` - Проверка главного экрана
2. `testSearchForSelenium` - Поиск "Selenium"
3. `testSearchForJava` - Поиск "Java"
4. `testSearchForAppium` - Поиск "Appium"
5. `testSearchForSoftwareTesting` - Поиск "Software testing"
6. `testMultipleSearchQueries` - Множественные поисковые запросы
7. `testSearchTabButtonDisplayed` - Проверка кнопки поиска
8. `testDifferentSearchKeywords` - Разные ключевые слова

---

## Структура проекта

```
wikipedia-testing-framework/
├── src/test/
│   ├── java/ru/n1str/
│   │   ├── config/              # Конфигурация
│   │   ├── pages/               # Page Objects
│   │   │   ├── web/             # Веб Page Objects
│   │   │   └── mobile/          # Мобильные Page Objects
│   │   ├── tests/               # Тесты
│   │   │   ├── web/             # Веб-тесты
│   │   │   └── mobile/          # Мобильные тесты
│   │   └── utils/               # Утилиты
│   └── resources/
│       ├── config.properties    # Конфигурация
│       ├── logback.xml          # Настройка логирования
│       └── testng.xml           # TestNG конфигурация
├── app-alpha-universal-release.apk
├── pom.xml
└── README.md
```

## Конфигурация

Основные настройки в `src/test/resources/config.properties`:

```properties
# Web
web.base.url=https://en.wikipedia.org
web.browser=chrome
web.implicit.wait=10

# Mobile
appium.server.url=http://127.0.0.1:4723
mobile.app.package=org.wikipedia.alpha
mobile.app.activity=org.wikipedia.main.MainActivity
```

## Отчеты

После запуска тестов:

- **Логи**: `target/logs/test-execution.log`
- **Скриншоты** (при ошибках): `target/screenshots/`
- **HTML отчет**: `target/surefire-reports/index.html`

---

**Автор**: n1str  
**Версия**: 1.0.0  
