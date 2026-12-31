# Immersive Engineering (форк gamerforEA)

Форк мода **Immersive Engineering 0.7.7** для Minecraft 1.7.10 (Forge), содержащий
патчи автора **gamerforEA** поверх оригинального мода BluSunrize.

## Содержание

Репозиторий — полноценное исходное дерево мода. Все исходники находятся в
`src/main/java` (481 класс оригинала + 4 класса форка). Ресурсы (текстуры, модели,
языки, звуки, `mcmod.info`) — в `src/main/resources`.

## Патчи форка (gamerforEA)

Форк переопределяет 29 классов оригинала и добавляет 4 новых:

| Компонент | Что делает форк |
|---|---|
| `com.gamerforea.immersiveengineering.EventConfig` | Конфигурация: `logDimensionConnectionsRemoving`, `preventDimensionConnectionsRemoving` — контроль поведения проводов при отсутствующих измерениях. |
| `com.gamerforea.immersiveengineering.NetworkMessageHandler` | Защищённая обработка сетевых сообщений клиент→сервер: проверка измерения, расстояния до блока (≤64), держанного предмета и контейнера TileEntity. |
| `com.gamerforea.immersiveengineering.ExplosionByPlayer` | Взрывы, привязанные к игроку, с учётом `EventUtils.cantDamage` (рейлган и т.п.). |
| `com.gamerforea.immersiveengineering.ModUtils` | FakePlayer для действий мода (от имени `[ImmersiveEngineering]`). |
| `ImmersiveNetHandler` | Синглетон `INSTANCE` с `init()`, `ConcurrentHashMap`, безопасная инициализация при чтении/записи сохранённости. |
| `IESaveData` | Неудаление/логирование соединений проводов для отсутствующих измерений по конфигу. |
| `MessageTileSync`, `MessageRequestBlockUpdate` | Перенесение обработки в `NetworkMessageHandler` с проверками. |
| `ThermoelectricHandler` | Обновлённый API `OreDictionary` (`getOrDefault`). |

## Зависимости

| Зависимость | Роль |
|---|---|
| `lib/EventHelper-1.7-dev.jar` | библиотека форка (FastUtils, FakePlayerContainer, EventUtils) |
| `lib/AquaTweaks-1.7.10-1.0-dev.jar` | баланс/микро-настройки |
| `lib/industrialcraft-2-2.2.827-experimental-dev.jar` | IC2 (энергия и провода) |

Compat-модули включают GregTech, ComputerCraft, OpenComputers, MineTweaker,
Railcraft, Alchemical Wizardry, Et Futurum.

## Сборка

Требуется Java 8 и Gradle 2.0 (обёртка в репозитории). Инструкция:

```bash
./gradlew build
```

Поскольку toolchain основан на ForgeGradle 1.2 / Minecraft 1.7.10 (EOL), сборку
со стороны Maven Central и Forge-maven-репозитория следует выполнять в
соответствующем классическом окружении.

## Структура

```
build.gradle            ForgeGradle-сборка
src/main/java           исходники (blusunrize.immersiveengineering + com.gamerforea.immersiveengineering)
src/main/resources      ассеты мода
lib/                    зависимые jar-файлы
ANALYSIS.md             подробный анализ репозитория
```
