# Immersive Engineering (форк gamerforEA)

Форк мода **Immersive Engineering 0.7.7** для Minecraft 1.7.10 (Forge), содержащий
патчи автора **gamerforEA** поверх оригинального мода BluSunrize.

## Релизы

Выпускаются **два релиза** мода:

| Релиз | Вариант | EventHelper |
|---|---|---|
| **клиентский** (`v2-client`) | для игроков | **не требуется** — не зависит от EventHelper |
| **серверный** (`v2-server`) | для серверов | **требуется** — gamerforEA-фиксы серверной части работают только с EventHelper |

Архитектура: мод общается с EventHelper **только через рефлексию**
(`com.gamerforea.immersiveengineering.EventHelperBridge` и
`com.gamerforea.immersiveengineering.FakePlayerContainerShim`). Поэтому один исходный
код собирает оба варианта:

- **Клиентский jar** (`ImmersiveEngineering-0.7.7.jar`) — при отсутствии EventHelper
  защитные проверки (`cantBreak`/`cantDamage`) отключаются (возвращают `false`),
  игра работает без EventHelper.
- **Серверный jar** (`ImmersiveEngineering-0.7.7-server.jar`) — содержит тот же код,
  но `mcmod.info` объявляет зависимость `EventHelper:required:true`. При наличии
  EventHelper в `mods/` на сервере все gamerforEA-фиксы активны в полном объёме.

EventHelper **не упаковывается** в jar ни в одном из вариантов — он должен
лежать в `mods/` только на сервере (серверный вариант).

## Содержание

Репозиторий — полноценное исходное дерево мода. Все исходники находятся в
`src/main/java` (485 классов: 481 класс оригинала + 4 класса форка + bridge-классы).
Ресурсы (текстуры, модели, языки, звуки, `mcmod.info`) — в `src/main/resources`.
Серверный вариант `mcmod.info` — в `src/server/mcmod.info`.

## Патчи форка (gamerforEA)

Форк переопределяет 29 классов оригинала и добавляет новые:

| Компонент | Что делает форк |
|---|---|
| `com.gamerforea.immersiveengineering.EventConfig` | Конфигурация: `logDimensionConnectionsRemoving`, `preventDimensionConnectionsRemoving` — контроль поведения проводов при отсутствующих измерениях. |
| `com.gamerforea.immersiveengineering.NetworkMessageHandler` | Защищённая обработка сетевых сообщений клиент→сервер: проверка измерения, расстояния до блока (≤64), держанного предмета и контейнера TileEntity. |
| `com.gamerforea.immersiveengineering.ExplosionByPlayer` | Взрывы, привязанные к игроку, с учётом `EventHelperBridge.cantDamage` (рейлган и т.п.). |
| `com.gamerforea.immersiveengineering.ModUtils` | FakePlayer для действий мода (от имени `[ImmersiveEngineering]`). |
| `EventHelperBridge` | Рефлексивный мост к EventHelper. Без EventHelper — проверки выключены; с EventHelper — делегирует ему. Клиентский вариант не содержит compile-зависимости от EventHelper. |
| `FakePlayerContainerShim` | Замена `FakePlayerContainerEntity` EventHelper. С EventHelper делегирует; без него — безопасный неоперирующий эквивалент. |
| `ImmersiveNetHandler` | Синглетон `INSTANCE` с `init()`, `ConcurrentHashMap`, безопасная инициализация при чтении/записи сохранённости. |
| `IESaveData` | Неудаление/логирование соединений проводов для отсутствующих измерений по конфигу. |
| `MessageTileSync`, `MessageRequestBlockUpdate` | Перенесение обработки в `NetworkMessageHandler` с проверками. |
| `ThermoelectricHandler` | Обновлённый API `OreDictionary` (`getOrDefault`). |

## Зависимости

| Зависимость | Роль |
|---|---|
| `lib/EventHelper-1.7-dev.jar` | библиотека форка (FastUtils, FakePlayerContainer, EventUtils) — **только для серверного релиза** |
| `lib/AquaTweaks-1.7.10-1.0-dev.jar` | баланс/микро-настройки |
| `lib/industrialcraft-2-2.2.827-experimental-dev.jar` | IC2 (энергия и провода) |

Compat-модули включают GregTech, ComputerCraft, OpenComputers, MineTweaker,
Railcraft, Alchemical Wizardry, Et Futurum.

## Сборка

Требуется Java 8 и Gradle (обёртка в репозитории). Инструкция:

```bash
# Клиентский релиз (без EventHelper) — default jar
./gradlew build

# Серверный релиз (зависит от EventHelper, требует его в mods/)
./gradlew serverJar
```

Артефакты:

- `build/libs/ImmersiveEngineering-0.7.7.jar` — клиентский вариант
- `build/libs/ImmersiveEngineering-0.7.7-server.jar` — серверный вариант

Поскольку toolchain основан на ForgeGradle 1.2 / Minecraft 1.7.10 (EOL), сборку
со стороны Maven Central и Forge-maven-репозитория следует выполнять в
соответствующем классическом окружении.

## Структура

```
build.gradle            ForgeGradle-сборка (jar = клиент, serverJar = сервер)
src/main/java           исходники (blusunrize.immersiveengineering + com.gamerforea.immersiveengineering)
src/main/resources      ассеты мода + клиентский mcmod.info
src/server/mcmod.info   серверсный mcmod.info с зависимостью от EventHelper
lib/                    зависимые jar-файлы
ANALYSIS.md             подробный анализ репозитория
```
