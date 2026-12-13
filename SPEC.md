# SPEC — FreeJam Расписание (fj_raspisanie)

Офлайн-просмотрщик школьного расписания (экспорт aSc Timetables XML) в фирменном стиле FreeJam. Пакет `com.freejam.raspisanie`, версия 1.0.0 (versionCode 1).

## Источник данных
- URL: `https://rsp.vkust.ru/schedule.xml` (aSc-экспорт, кодировка windows-1251)
- Встроенная копия `app/src/main/assets/schedule.xml` — fallback при первом запуске/нет сети
- Скачанная копия кешируется в `filesDir/schedule.xml`
- Обновление: тихое при старте + кнопка «Обновить» (force); сверка по SHA-1 (первые 10 hex-символов)
- Без Room/БД: всё парсится в память при каждом запуске

## Возможности
- Режимы: **КЛАСС / УЧИТЕЛЬ / КАБ.**; виды: **ДЕНЬ** (таймлайн, 3D-призмный HorizontalPager) и **СЕТКА** (недельная шахматка с HUD-уголками)
- Фильтры: тип занятий (уроки/внеурочные/элективные), подгруппа класса, персональный маршрут ученика (потоки ВД/ЭК из `studentsubject`)
- Поиск: классы, ученики, учителя, кабинеты, предметы (+ в каком классе когда идёт предмет)
- Live-капсула: «Урок N / Перемена / Уроки окончены / Выходной», прогресс-бар урока, тик каждые 20 с
- Листинг звонков, тема (тёмная/светлая/системная), «не гасить экран»
- Нормализация названий предметов (`EXACT_SUBJECTS`, `BASE_SUBJECTS`, уровень «(б)/(у)»), категории math/it/sci/hum/lang/sport → цвет карточки и водяной знак-мотив (`ui/art/Motifs.kt`)

## Архитектура (по слоям)
| Слой | Файлы | Суть |
|---|---|---|
| data | `AscXmlParser.kt` |PullParser по XML: periods, subjects, teachers, classrooms, groups, classes, students, studentsubject, lessons + cards → сетка `grid[classId][day][period]`; детект cp1251; SHA-1; парсинг имени класса (параллель, профиль, деление /N)|
| data | `Models.kt` |`RawSchedule` и все сущности; уроки хранятся индексами|
| data | `ScheduleRepository.kt` |`loadLocal()` (кеш → assets), `fetchFromRemote()` → `FetchResult.Updated/Unchanged/Error`|
| domain | `ScheduleIndex.kt` |индексы слотов по классу/учителю/кабинету, вхождения предмета; фильтрация (`passes`, `visibleAt`), `usedPeriods/dayPeriods`, `groupOptions/groupChips`, `nowInfo`, `lessonAt`|
| ui | `MainActivity.kt` |одна Activity, портрет на <600dp, edge-to-edge|
| ui | `ScheduleViewModel.kt` |`UiState` в StateFlow; SharedPreferences `fj_raspisanie`; тихое обновление в init; дефолтный класс «11 т-2 /1»|
| ui | `Screen.kt` |каркас: TopHeaderBar (FJ-бейдж, режимы, ДЕНЬ/СЕТКА), LiveStatusBanner, EntityControlBar, DaySelectorBar (непрерывная капсула), BottomFooterBar; все шторки через `ModalBottomSheet` + `SheetFrame`|
| ui | `Components.kt` |Live-капсула, DaySelectorBar, SwipeableDayPager (3D), DayTimeline, TimelineLessonCard, WeekBoard, LessonCard, бейджи, EmptyState|
| ui | `Sheets.kt` |PickerSheet, FiltersSheet, SearchSheet, SettingsSheet, BellsSheet, DetailsSheet, SubjectSheet|
| ui | `Background.kt` |графитовый фон с микро-сеткой и угловыми отблесками; `neonOutline`, `neonBottomBar`, `hudCorners`|
| ui/theme | `Theme.kt` |палитра `RaspPalette` (dark/light), `LocalRasp`, Neon-градиент, Inter + Space Grotesk (variable), `categoryColor/dayAccent`|

## Бренд и оформление
- Палитра FreeJam: `BRAND_COLORS.md` (фон `#0F1115`, карточки `#181B22`/`#212530`, линии `#2D323E`; неон `#3B82F6 → #8B5CF6 → #F472B6` только как акцент; ошибки `#FF6B6B`)
- Тёмная тема по умолчанию; радиусы 10–14 dp; SpaceGrotesk для цифр/заголовков, Inter для текста
- В настройках не светить технические данные (URL источника и пр.)

## Сборка и подпись
- Стек: Gradle wrapper 9.6.0, AGP 9.4.1 (встроенный Kotlin), Kotlin/Compose plugin 2.4.21, compileSdk/targetSdk 37, minSdk 26, JVM 17, Compose BOM 2026.09.00, без Hilt/Navigation (одна Activity + bottom-sheets)
- Release подписывается ключом FreeJam: `C:/artik/keys/freejam-release.jks`, alias `freejam` (в build.gradle.kts хардкодом; APK ставится поверх прошлых релизов FreeJam)
- Debug имеет суффикс `.debug` — сосуществует с release
- **Две редакции (product flavors, с 13.12.2026):** `admin` — пакет `com.freejam.raspisanie`, ярлык «Расписание Админ», крупные кнопки ПОИСК/ФИЛЬТРЫ/ОБНОВИТЬ внизу экрана; `public` — пакет `com.freejam.raspisanie.public`, ярлык «Расписание», без кнопок действий (тихое автообновление при старте сохранено). Управляется флагом `BuildConfig.ADMIN_ACTIONS`
- Готовые APK в корне проекта: `FreeJam-Raspisanie-Admin.apk`, `FreeJam-Raspisanie-Public.apk` (+ старый `FreeJam-Raspisanie.apk` 1.0.0)

## Устройство для проверки
Xiaomi Redmi Note 11 Pro (2207117BPG, rosemary), Android 13 (API 33), 1080×2400 @ 440dpi. Подключение: Wi-Fi ADB `192.168.1.241:44277` (порт меняется при перетумблере «Отладка по Wi-Fi»). MIUI: возможен молчаливый отказ `adb install` на новый ключ — тогда push в `/sdcard/Download/` и ручная установка.
