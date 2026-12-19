# UI-автотесты Books to Scrape и Wikipedia

Учебный проект на Java 17 и Maven. Selenium WebDriver управляет Chrome, Appium Java Client и UiAutomator2 управляют Android, TestNG запускает сценарии и формирует отчеты. Selenium Manager подбирает драйвер Chrome.

## Сценарии

| Набор | Проверка | Ожидаемый результат |
|---|---|---|
| Веб | Открытие каталога | Заголовок All products и 20 карточек на странице |
| Веб | Переход в раздел Travel | Заголовок Travel, 11 книг и первая карточка It's Only the Himalayas |
| Веб | Открытие первой книги | Название соответствует выбранной карточке, отображаются цена £51.77 и наличие |
| Веб | Переход на вторую страницу | Индикатор меняется с Page 1 на Page 2, набор карточек обновляется |
| Android | Поиск по неполному имени | По Ada Love появляется результат Ada Lovelace |
| Android | Открытие статьи | Результат Mount Everest открывает статью с заголовком Mount Everest |
| Android | Очистка и новый поиск | После очистки исчезает Albert Einstein, новый запрос возвращает Marie Curie |

Page Object находится в пакетах `pages.web` и `pages.mobile`. Подготовка окружения, действия сценария и проверки находятся в тестах. Для элементов и переходов используются явные ожидания.

## Подготовка на Windows

- Установите JDK 17, Maven 3.9 и Chrome. Для первой загрузки зависимостей Maven, драйвера браузера и открытия тестируемых сервисов нужен Интернет.
- Откройте каталог с `pom.xml` в IntelliJ IDEA как Maven-проект. Команды ниже выполняйте из этого же каталога.
- Если Maven доступен только в IntelliJ IDEA, откройте окно **Maven**, выберите профиль **web** или **mobile** и запустите **Lifecycle → test**. Для запуска из PowerShell проверьте `mvn -version`.

## Веб-тесты

Сайт для проверки – [Books to Scrape](https://books.toscrape.com/).

```powershell
mvn -Pweb test
```

Запуск без окна Chrome:

```powershell
mvn -Pweb '-Dweb.headless=true' test
```

Без профиля `mvn test` также запускает веб-тесты. При необходимости адрес можно переопределить свойством `web.url`.

## Тесты Wikipedia для Android

1. В Android Studio через SDK Manager установите **Android SDK Platform-Tools**. В Device Manager запустите эмулятор и дождитесь рабочего стола. Подойдет, например, Medium Phone с Android 17 (API 37). Можно подключить реальный Android-телефон по ADB.
2. Установите [официальный APK Wikipedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk). На эмуляторе APK можно перетащить в окно устройства. Один раз откройте Wikipedia, завершите стартовые экраны и выберите **English** основным языком Wikipedia. Сценарии используют английский поиск и английские названия статей.
3. Установите Node.js с npm, например Node.js 24 LTS. В отдельном окне PowerShell выполните команды ниже. При нестандартной установке укажите фактические пути к JDK и SDK.

   ```powershell
   $env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
   $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
   & "$env:ANDROID_HOME\platform-tools\adb.exe" devices -l
   & "$env:ANDROID_HOME\platform-tools\adb.exe" shell pm list packages org.wikipedia

   npm.cmd install --global appium@3
   $appium = Join-Path $env:APPDATA 'npm\appium.cmd'
   $env:APPIUM_HOME = 'D:\appium-home'
   New-Item -ItemType Directory -Force -Path $env:APPIUM_HOME | Out-Null
   & $appium driver install uiautomator2
   & $appium driver doctor uiautomator2
   & $appium --address 127.0.0.1 --port 4723
   ```

4. Оставьте сервер запущенным. Во втором окне PowerShell откройте каталог проекта и запустите мобильные тесты.

   ```powershell
   Invoke-RestMethod http://127.0.0.1:4723/status
   mvn -Pmobile test
   ```

При нескольких устройствах передайте свойство `android.udid` со значением из `adb devices -l`. Например:

```powershell
mvn -Pmobile '-Dandroid.udid=emulator-5554' test
```

Если Appium запущен на другом порту, передайте свойство `appium.url`, например `'-Dappium.url=http://127.0.0.1:4725'`.

## Отчеты

| Запуск | Каталог отчетов | Файлы |
|---|---|---|
| Веб | `target/surefire-reports/web/` | `emailable-report.html`, `TEST-*.xml` |
| Android | `target/surefire-reports/mobile/` | `emailable-report.html`, `TEST-*.xml` |

При падении Android-сценария структура экрана сохраняется в `target/mobile-ui/` до закрытия приложения.

## Результаты контрольного запуска

| Набор | Окружение | Запущено | Сбоев | Ошибок | Пропущено |
|---|---|---:|---:|---:|---:|
| Веб | Windows 11, Chrome 159 | 4 | 0 | 0 | 0 |
| Android | Medium Phone, Android 17 (API 37), Appium 3.9.1, UiAutomator2 8.7.3 | 3 | 0 | 0 | 0 |
