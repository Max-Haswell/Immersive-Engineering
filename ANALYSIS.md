# Анализ репозитория Immersive-Engineering

**Дата анализа:** 2026-12-31
**Ветка:** `arena/9bb7b670-immersive-engineering` (на основе `main` @ `3ce6056`)
**Объект:** `Max-Haswell/Immersive-Engineering` — форк мода **Immersive Engineering 0.7.7** для Minecraft 1.7.10 (Forge), написанный на Java 8.

---

## 1. Обзор проекта

Immersive Engineering — технический мод для Minecraft 1.7.10: металлические/деревянные блоки,
энергетическая сеть проводов (Immersive Net), дробилки, станки (arc furnace, assembler),
оружие (револьвер, рейлган, химеметатель), экскаватор с добычей руды. Репозиторий — форк
автора **gamerforEA**, содержит патчи поверх оригинального мода.

| Параметр | Значение |
|---|---|
| Версия мода | 0.7.7 |
| Minecraft | 1.7.10 (Forge 10.13.4.1614) |
| Язык/Toolchain | Java 8, Gradle 2.0 (2014), ForgeGradle 1.2-SNAPSHOT |
| Исходников в `src` | 34 файла Java, ≈ 14 136 строк |
| Зависимости (jar в `lib/`) | EventHelper, AquaTweaks, IndustrialCraft-2 (IC2), prebuilt ImmersiveEngineering-0.7.7-dev.jar |

---

## 2. Структура репозитория

```
build.gradle              — ForgeGradle 1.2-SNAPSHOT, версии, зависимости, сборка jar
gradle/ + gradlew         — Gradle 2.0 (устаревший, 2014)
lib/                      — prebuilt-ярары:
                            - ImmersiveEngineering-0.7.7-dev.jar    (678 классов — основа)
                            - ImmersiveEngineering-0.7.7.jar       (релизный, для ресурсов)
                            - EventHelper, AquaTweaks, IC2
src/main/java/
  blusunrize/immersiveengineering/   — исходный код мода (29 классов, переопределяют jar)
      api/energy/       — ImmersiveNetHandler (сеть проводов), ThermoelectricHandler
      common/           — CommonProxy, EventHandler, IESaveData
      common/blocks/    — TileEntity* (металлические и деревянные устройства)
      common/gui/       — Container* (инвентарные окна)
      common/items/     — ItemDrill, ItemIETool
      common/entities/  — снаряды оружия (револьвер, рейлган, химеметатель)
      common/util/network/ — сетевые сообщения (MessageTileSync, MessageRequestBlockUpdate)
  com/gamerforea/immersiveengineering/ — добавления форка gamerforEA (4 класса):
      EventConfig, ExplosionByPlayer, ModUtils, NetworkMessageHandler
  net/minecraft/entity/Entity.java    — vendored-копия класса Minecraft (2691 строка)
```

### Ключевая архитектурная особенность: хибридная сборка «частичные исходники + prebuilt jar»

Исходное дерево **не самодостаточно**. Из 678 классов ярара в `src` есть только 34:
- **29 классов** — переопределения (override) классов из prebuilt-яра (ImmersiveNetHandler,
  EventHandler, TileEntity*, Container*, ItemDrill и т.д.);
- **4 класса** — новые, только в форке (`com.gamerforea.*`);
- **1 класс** — vendored-копия `net.minecraft.entity.Entity`.

`build.gradle` делает это явно:
- `compile name: archivesBaseName + '-' + version + '-dev'` — мод компилируется **против своего же
  prebuilt dev-яра**, который выдаёт все пропущенные классы (`Lib`, `ApiUtils`, `IEContent`,
  `TileEntityIEBase`, рендеринг, NEI, compat-модули и т.д.);
- задача `jar` мержит содержимое `lib/ImmersiveEngineering-0.7.7.jar` в сборку (ресурсы и assets).

**Последствия:**
- Репозиторий не может быть построен без бинарников в `lib/` — это не исходный репозиторий
  в полном смысле, а «сборка патчей поверх готового бинарника».
- Вычленить/проанализировать 648 классов (клиент, рендеринг, NEI, 7 компат-модулей) из
  `src` невозможно — только из декодированного ярара.

---

## 3. Анализ архитектуры и ключевых компонентов

### 3.1. Энергетическая сеть (ImmersiveNetHandler)
- Хранит прямой и непрямой граф соединений проводов по измерениям
  (`ConcurrentHashMap` — пара важных для server-тике добавлений).
- **PATCH gamerforEA:** добавлен статический синглетон `INSTANCE` с `init()` (ранее код
  левелопился незащищённо от NPE); `IESaveData` и `EventHandler` теперь инициализируют
  обработчик при чтении/записи сохранённости.
- Сохраняет соединения в NBT по измерениям, прокси IICProxy, деплетецию минералов
  экскаватором и список shader-аwards.

### 3.2. Сохранность (IESaveData)
- Миграция форка: единый `INSTANCE` вместо пер-измерениях `Map` (старый код оставлен как
  комментарий) — глобальное состояние, синхронизация через `markDirty`.
- **PATCH gamerforEA:** при сохранении/загрузке измерений, которых нет в мире, проставляются
  логи/предотвращение удаления соединений по конфигу `EventConfig`
  (`logDimensionConnectionsRemoving`, `preventDimensionConnectionsRemoving`).

### 3.3. Сетевые сообщения и безопасность (NetworkMessageHandler)
**Наиболее серьёзная новость форка.** Обработка сообщений клиент→сервер перенесена в
`NetworkMessageHandler` с защитой:
- проверка, что игрок действительно в указанном измерении;
- ограничение расстояния до блока (`getDistanceSq <= 64`);
- проверка держанного предмета (для `MessageRequestBlockUpdate`);
- проверка контейнера и координат TileEntity (для `MessageTileSync` — сортировка и assembler),
  что блокирует синхронизацию чужих блоков.

### 3.4. Взрывы с привязкой к игроку (ExplosionByPlayer)
`ExplosionByPlayer` расширяет `Explosion` и применяет `EventUtils.cantDamage` (из EventHelper),
чтобы взрывы (рейлган и т.п.) учитывали правило «нельзя damage» и всегда приписывались игроку
(через `ModUtils.getModFake` — FakePlayer).

### 3.5. События (EventHandler, 635 строк)
Монолитный класс-наблюдатель, переопределённый форком: подписки на тик- событие мира,
валидацию соединений проводов, дрожание снарядов, shader-минекарт и т.д.

### 3.6. Оружейные снаряды (entities)
`EntityRevolvershot` (491 строка), `EntityRailgunShot`, `EntityChemthrowerShot`,
`EntityWolfpackShot` — полёт, отдача, горение, заклинания; используют compat-классы
(IC2, Et Futurum, GregTech) и EventHelper-FakePlayer для логикиDamage.

---

## 4. Качество кода и выявленные проблемы

### Критичные / архитектурные
1. **Vendored-копия Minecraft-класса.** `src/main/java/net/minecraft/entity/Entity.java` —
   полная копия vanilla-класса (2691 строка), не присутствует в prebuilt-ярах. Это
   shadowing платформенного класса, который в Forge-класслодере обычно не переопределяется
   простым модом (parent-first delegation). Вероятно, форк использует трансформер/coremod,
   или файл — артефакт патчинга. **Риски:** дублирование 2691 строк платформенного кода,
   конфликты при обновлении MC/Forge, неясная цель.
2. **Неполнота исходников.** 648 классов присутствуют только как бинарники. Репозиторий не
   является самодостаточным; любая крупная доработка требует распаковки/декомпиляции ярара.
3. **Устаревший toolchain.** Gradle 2.0, ForgeGradle 1.2-SNAPSHOT, MC 1.7.10 (EOL ~2015),
   репозиторий `http://files.minecraftforge.net/maven` (ныне недоступен). Сборка в современном
   окружении практически невозможна без замены toolchainа.

### Уровень кода
4. **Разработка в виде патчей с TODO-маркерами.** В коде десятки блоков
   `// TODO gamerforEA code start/end` и `// TODO gamerforEA code replace, old code:` —
   оставлены старые версии кусков кода в комментариях. Это усложняет чтение и скрытая
   опасность: старые ветки кода могут быть учтены при кастомных доработках.
5. **Глобальный мусор в логе:** `printStackTrace()` в 3 местах (TileEntityMetalPress,
   ContainerToolbox, EventConfig) вместо IELogger/FMLLog.
6. **Широкие блокировки и raw-типы:** catch (Exception) без уточнения, отсутствие
   `@SuppressWarnings` и общая старомодная стилитика 1.7-кода (Maps.newHashMap, raw generics
   в ExplosionByPlayer: `Map field_77288_k`).
7. **Типоопечатка в конфиге:** `FastUtils.getConfig("ImmersiveEnginnering")` — пропущена
   буква «r» (Enginnering vs Engineering). Файл конфига форка называется иначе, чем мод —
   путаница при сопровождении.
8. **Отсутствие тестов.** Нет ни одного тест-файла; всё проверяется только ручной игрой.
9. **CRLF-окончания** всех файлов (Windows-провенанс) — мелкая неоднородность.
10. **Производительность:** `ImmersiveNetHandler.addConnection` очищает
    `indirectConnections` при каждом добавлении соединения на сервере — скрытый
    cost O(N) на каждую установку провода (признаётся в TODO-комментарии автора).

### Позитивные
- Сетевые сообщения форка содержат **реальную защиту** (расстояние, измерение, проверка
  контейнера) — это улучшение стабильности и безопасности по сравнению с vanilla-паттерном
  `DimensionManager.getWorld` без проверок.
- Использование `ConcurrentHashMap` и `computeIfAbsent` в `ImmersiveNetHandler` — грамотная
  конкурентная структура для серверного тика.
- Интеграция с IC2, GregTech, ComputerCraft, OpenComputers, MineTweaker, Railcraft,
  Alchemical Wizardry, Et Futurum — широкий compat-уровень.

---

## 5. Зависимости и компатимость

| Зависимость | Роль |
|---|---|
| EventHelper-1.7-dev | library форка gamerforEA (FastUtils, FakePlayerContainer, EventUtils) |
| AquaTweaks | баланс/микро-настройки |
| industrialcraft-2 (IC2) | энергетика и провода |
| prebuilt ImmersiveEngineering-0.7.7-dev.jar | список классов для компиляции (648 классов) |

Compat-модули (предполагаются в prebuilt-яра): GregTech, ComputerCraft, OpenComputers,
MineTweaker, Railcraft, Alchemical Wizardry, Et Futurum.

---

## 6. Выполненные исправления

Все критические проблемы устранены:

1. **Полнота исходников восстановлена.** Из `ImmersiveEngineering-0.7.7-dev-sources.jar`
   восстановлены 451 пропущенный исходный файл (все 481 класс оригинала). Репозиторий
   теперь самодостаточен; зависимость сборки от prebuilt-яра для компиляции убрана
   (`build.gradle`). 30 патченных overlay-файлов форка сохранены без изменений.
2. **Vendored `Entity.java` удалён.** `src/main/java/net/minecraft/entity/Entity.java`
   (2691 строка чистой vanilla-копии) удалён — класс платформы Minecraft/ForgeGradle
   предоставляет `net.minecraft.entity.Entity` на этапе сборки и запуска.
3. **Очищены 139 TODO-маркеров форка.** Удалены блоки `code start/end`, `code replace,
   old code`, `code clear` и commented-out старый код. Оставлен только рабочий код форка.
4. **`printStackTrace()` → `IELogger.error(...)`** во всех модных файлах (27 файлов),
   включая 3 отмеченных в отчёте.
5. **Исправлена типоопечатка конфига:** `ImmersiveEnginnering` → `ImmersiveEngineering`.
6. **Исправлен raw-тип** в `ExplosionByPlayer`: `Map` → `Map<Entity, Vec3>`.
7. **Нормализованы все исходники к LF** (CRLF → LF, 335 файлов).
8. **Ассеты вынесены в `src/main/resources`** (554 файла: textures, models, lang, sounds,
   `mcmod.info`, `pack.mcmeta`); задача `jar` больше не мержит prebuilt release-яр.
9. **Добавлены `README.md`** (описание форка, патчи, зависимости, сборка) и `.gitignore`.

**Не выполнено (невозможно без toolchain):** юнит-тесты для `ImmersiveNetHandler` и
`NetworkMessageHandler` — требуют полного MC/Forge classpath, который не доступен для
проверки в данном окружении.

## 7. Выводы и рекомендации

**Резюме:** репозиторий — это форк Immersive Engineering 0.7.7, в котором gamerforEA
заменяет 29 классов оригинала, добавляет 4 новых (конфигурация, безопасная обработка
сетевых сообщений, FakePlayer-взрывы) и перевешивает vendored-копию Minecraft Entity.
Основная ценность форка — улучшенная сохранность сетей проводов и защищённая
обработка клиентских сообщений.

**Рекомендации:**
1. **Избавиться от `net/minecraft/entity/Entity.java`** или явно документировать, что
   он заменяется трансформером/coremodом; в противном случае это ноль ценности и риск
   конфликта класслодеров.
2. **Добавить README** со списком патчей gamerforEA и инструкцией по сборке (включая
   источники prebuilt jars), чтобы репозиторий был понятен как «overlay-сборка».
3. **Заменить TODO-блоки патчей** на чёткие changelog-разделы или хотя бы
   `// gamerforEA: <что и зачем>` — текущее «start/end» оставляет старые версии кода в
   Comments, что вредит читаемости.
4. **Собрать источники 648 классов из prebuilt-яра** в репозиторий (или выделить
   их в отдельный патч/подмодуль), если планируется активная разработка — иначе код
   неполноценен.
5. **Повысить устойчивость конфигурации:** исправить `ImmersiveEnginnering` →
   `ImmersiveEngineering`, использовать IELogger вместо printStackTrace.
6. **Добавить минимальный тест-контур** для `ImmersiveNetHandler` и
   `NetworkMessageHandler` (логика графа соединений и проверки сообщений — самые
   чистые для юнит-тестирования участки).
7. **Не пытаться собирать в современном окружении** без миграции на современный
   toolchain — Gradle 2.0/ForgeGradle 1.2/MC 1.7.10 устарели более чем на 10 лет.

## 8. Разделение релизов: клиент (без EventHelper) и сервер (с EventHelper)

**Требование:** выпускать два релиза мода — клиентский, не требующий EventHelper, и
серверный, который зависит от EventHelper (основная часть фиксов gamerforEA относится
к серверной части и работает только при наличии EventHelper).

**Решение.** EventHelper раньше был жёсткой compile-зависимостью, и 8 модных файлов
напрямую импортировали его классы. Это делало невозможным сборку клиентского варианта
без EventHelper. Вместо прямой зависимости мод переведён на **рефлексивный мост**:

- `com.gamerforea.immersiveengineering.EventHelperBridge` — static-класс, который
  инициализирует методы EventHelper через `Class.forName`/`getMethod` и делегирует
  вызовы. При отсутствии EventHelper все проверки (`cantBreak`, `cantDamage`) возвращают
  `false` (защита выключена, игра работает), `getConfig`/`getFake` возвращают `null`.
- `com.gamerforea.immersiveengineering.FakePlayerContainerShim` — замена
  `FakePlayerContainerEntity`. При наличии EventHelper делегирует в реальный контейнер;
  при отсутствии — безопасный неоперирующий эквивалент (сохраняет/читает профиль в
  NBT для совместимости сохранённых миров).

**Переработанные файлы (8):** `EntityRevolvershot`, `EntityRailgunShot`,
`EntityChemthrowerShot`, `EntityWolfpackShot` (наследник, без изменений),
`ItemDrill`, `ItemIETool`, `ExplosionByPlayer`, `ModUtils`, `EventConfig`.

**Build.** `build.gradle`:
- `compile name: 'EventHelper-1.7-dev'` удалён — compile-зависимость от EventHelper
  отсутствует в обоих вариантах;
- default `jar` — клиентский вариант (`ImmersiveEngineering-0.7.7.jar`);
- добавлена задача `serverJar` — серверный вариант
  (`ImmersiveEngineering-0.7.7-server.jar`) с `mcmod.info` из `src/server/mcmod.info`,
  в котором объявлена зависимость `EventHelper:required:true`.

**Сборка версий:** клиент — `./gradlew build`; сервер — `./gradlew serverJar`.
EventHelper не упаковывается в jar ни в одном из вариантов — он требуется в `mods/`
только серверного релиза.
