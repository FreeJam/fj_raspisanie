# AGENTS — правила работы над fj_raspisanie

Правила для любого агента (включая меня), который трогает этот проект.

1. **Скилл обязателен.** Перед сборкой/деплоем/правками загрузить скилл `android-compose-apps` (Hermes) — там окружение, ловушки Gradle/ADB/MIUI и процесс проверки на устройстве.
2. **Окружение (экспортировать в каждой сессии):**
   - `export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"` (только C:/-формат, не /c/)
   - `export ANDROID_HOME="C:/Users/E8E5~1/AppData/Local/Android/Sdk"`; `ADB=".../platform-tools/adb.exe"`
   - `export GRADLE_USER_HOME="C:/gradle-home"` (ASCII-junction из-за кириллического профиля — иначе унит-тесты падают)
   - Сборка: `./gradlew.bat assembleDebug` / `assembleRelease` (первую сборку не делать `--offline`)
3. **Проверка только на реальном телефоне.** «Собралось» ≠ «готово»: install -r → am start → screencap → скриншот Артуру. Устройство сейчас: Wi-Fi ADB `192.168.1.241:44277` (Redmi Note 11 Pro, Android 13). После `adb kill-server` переподключать `adb connect <ip:port>` заново. Чёрный скриншот = экран спит (`KEYCODE_WAKEUP`, `svc power stayon true`), не баг приложения.
4. **MIUI-ловушка:** `adb install` релиза с непривычным ключом может молча отказать — тогда push в `/sdcard/Download/` и ручная установка пользователем.
5. **Release подпись FreeJam:** `C:/artik/keys/freejam-release.jks`, alias `freejam` — ставить релиз поверх debug-сборки нельзя (INSTALL_FAILED_UPDATE_INCOMPATIBLE). Debug несёт суффикс `.debug`.
6. **Бренд:** тёмная тема по умолчанию, палитра из `BRAND_COLORS.md`, неон — только акцент; чистый красный запрещён, ошибки `#FF6B6B`. В пользовательских настройках не показывать исходные URL/хеши/диагностику.
7. **Визуальные правки — сначала HTML-макет** (один файл с телефонными рамками и реальными строками), вердикт Артура, потом Compose.
8. **Документы проекта обязательны и актуальны:** SPEC.md (что это), PLAN.md (что делаем/бэклог), PROGRESS.md (что сделано, лог), AGENTS.md (эти правила). Обновлять в конце каждой итерации.
9. **Данные:** источник один — aSc XML `https://rsp.vkust.ru/schedule.xml` (cp1251). Названия предметов нормализуются в `AscXmlParser` (`EXACT_SUBJECTS`/`BASE_SUBJECTS`) — новые сокращения добавлять туда, а не хардкодом в UI.
10. **Состояние при обрыве лимита:** фиксировать в PROGRESS.md и PLAN.md, чтобы продолжить с того же места.
11. **Две редакции (product flavors):** `admin` — пакет `com.freejam.raspisanie`, ярлык «Расписание Админ», крупные кнопки ПОИСК/ФИЛЬТРЫ/ОБНОВИТЬ внизу; `public` — пакет `com.freejam.raspisanie.public`, ярлык «Расписание», кнопок нет (флаг `BuildConfig.ADMIN_ACTIONS`). Сборка: `gradlew.bat assembleAdminRelease assemblePublicRelease`; APK в `app/build/outputs/apk/<flavor>/release/`, копии в корне `FreeJam-Raspisanie-Admin.apk` / `FreeJam-Raspisanie-Public.apk`. MIUI молча режет `adb install` НОВОГО пакета — пушить в `/sdcard/Download/` и ставить тапом.
