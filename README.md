![Logo](https://raw.githubusercontent.com/BluSunrize/ImmersiveEngineering/1.7.10/src/main/resources/assets/immersiveengineering/logo.png)
==============

A retro-futuristic tech mod! Wires, transformers, capacitors!

# Immersive Engineering для Minecraft 1.7.10 — отличия от 0.7.7

Это доработка версии 0.7.7 с частичным переносом возможностей Immersive Engineering 1.12.2. База сравнения — [оригинальная версия 0.7.7, коммит `c45a3a2`](https://github.com/Max-Haswell/Immersive-Engineering/commit/c45a3a2577a4751afdc78e3109f2358b10b0f397). Ниже указано **текущее** состояние, а не обещание полной идентичности оригиналу 1.12.2. Подробный перечень исходного кода: [сравнение с 0.7.7](https://github.com/Max-Haswell/Immersive-Engineering/compare/c45a3a2577a4751afdc78e3109f2358b10b0f397...arena/7b85b4be-immersive-engineering).

## Установка и совместимость

- Требуются Minecraft 1.7.10 и совместимый Forge; сборка использует Forge 10.13.4.1614. В [релизе](https://github.com/Max-Haswell/Immersive-Engineering/releases) выберите **один** JAR: `client` для клиента или `server` для сервера; удалите предыдущий JAR IE.
- Серверному варианту необходим отдельно установленный [EventHelper](https://github.com/Max-Haswell/EventHelper/releases); клиентский вариант не требует его. Проверки доступа зависят от действительной настройки EventHelper и подключённых плагинов защиты — одна установка не подтверждает защиту приватов.
- Перед обновлением сделайте резервную копию мира. Автотесты и CI не заменяют испытаний в реальной игре, с другими модами и на сервере HaswellCore.

## Добавлено и изменено относительно 0.7.7

| Раздел | Текущее состояние и отличия |
|---|---|
| Предметы и экипировка | Добавлены стальные инструменты, меч и броня, костюм Фарадея, аккумуляторный рюкзак, наушники для приглушения звуков механизмов и переносной набор обслуживания. Рюкзак заряжает RF-предметы; при нештатных действиях стороннего предмета зарезервированный RF может потеряться. [Рюкзак](POWERPACK-1.7.10.md). |
| Инженерный щит | Направленная защита в основной руке, шейдеры, модули вспышки и электрошока и магнитное переключение. В 1.7.10 нет второй руки; эффект модулей не действует на игроков. Положение и прозрачность требуют проверки в игре. [Подробнее](SHIELD-1.7.10.md). |
| Люминесцентная трубка | Предмет, размещение, изменение наклона и RGB через верстак/набор обслуживания; реакция на импульс Tesla визуальная, блоки мира она не освещает. [Подробнее](FLUORESCENT-TUBE-1.7.10.md). |
| Садовый клош | Трёхблочная модель, интерфейс с инверсией сигнала редстоуна, культуры, расход RF и жидкости, удобрения с контейнерными остатками и выгрузка. Для тростника и кактуса поддерживается песок из Ore Dictionary; обычные культуры требуют землю с метаданными 0. Поддерживаются дополнительные культуры/API, включая почвы и твёрдые удобрения Ore Dictionary, и отдельные интеграции Et Futurum Requiem, HarvestCraft (включая посадку продуктами и три водные культуры), Actually Additions, Magical Crops 4 beta, Extra Utilities 1.2.13 (Ender Lily), Natura (ячмень, хлопок и восемь кустов), Biomes O’ Plenty (репа), IC2, Forestry, MineFactory Reloaded и Thermal Expansion; добавлен просмотр NEI с поиском по жидкостям и ограниченным подбором метаданных для wildcard-рецептов, добавление и обратимое удаление дополнительных рецептов и удобрений через MineTweaker 3 и конфигурация расхода RF, жидкости, продолжительности порции, скорости роста и базовых множителей удобрений; пользовательские культуры могут дополнительно замедляться с дробным сохранением прогресса и игнорировать ускорение удобрений. Отображение и логика стеблей учитывают приоритет выбранного рецепта; это частичный перенос: баланс, плавное отображение роста, частицы и интеграции требуют игровых испытаний. [Подробнее](GARDEN-CLOCHE-1.7.10.md). |
| Смеситель | Экспериментальный мультиблок с GUI, рецептурным API, многожидкостным резервуаром, RF, инверсией редстоуна, формированием и демонтажем; просмотр NEI смесителя и разливочной машины, включая поиск по ванильным бутылкам зелий и жидкостным контейнерам Forge, и обратимые действия MineTweaker 3. Поддерживаются контейнерные остатки в инвентаре смесителя с ограничениями и проверками состояния; некорректные входные стаки отклоняются до расхода RF; при выборе ингредиентов предпочтение отдаётся варианту без остатка. Встроенные рецепты создают жидкий бетон, неловкое зелье и ряд ванильных зелий из него, включая допустимые продлённые, усиленные, превращённые приготовленным паучьим глазом и взрывные варианты, с розливом в бутылки, ручным переливом выбранной бутылки в смеситель и наполнением из верхнего слоя и отображением названия и цвета типа жидкости. Мешалка визуально вращается при обработке, добавлены поверхности слоёв жидкости и клиентские частицы; проверки игры и защит ещё необходимы. [Подробнее](MIXER-1.7.10.md). |
| Автоматический инженерный верстак | Экспериментальный мультиблок для чертежей с GUI, RF, инверсией редстоуна, формированием, демонтажем, выгрузкой и предварительной анимацией механизмов, отображением чертежа и представителей использованных входных слотов, восстанавливаемых после проверки процесса, и просмотром рецептов чертежей в NEI. Не полный перенос оригинала; контейнерные остатки возвращаются во входные слоты при наличии места; при возможности выбирается полное распределение без контейнеров, некорректные входные стаки отклоняются до расхода RF; внешние устройства могут извлекать с входного порта любые входные предметы. Оплаченный прогресс дополнительно привязан к описанию ингредиентов рецепта и сбрасывается при его изменении, в том числе при заблокированном выходе; повторная загрузка NBT и изменения инвентаря отклоняются во время обработки, передачи продукта и ручной зарядки; GUI повторно проверяет доступ, а слот чертежа при переносе принимает один предмет. Проверка игры и приватных территорий необходима. [Подробнее](AUTO-WORKBENCH-1.7.10.md). |
| Катушка Теслы и оружейная турель | Отдельные **творческие прототипы без рецептов**, не полноценные устройства 1.12.2. Новая Tesla размещается связанной парой в шести направлениях; старые катушки остаются одноблочными. Tesla работает в ограниченном боевом режиме с настраиваемыми расходом поля, расходом и уроном удара; оружейная турель запускает ограниченные снаряды обычных, бронебойных, картечных, зажигательных «Дыхание дракона», самонаводящихся, Wolfpack и серебряных патронов; её GUI позволяет управлять инвентарём, RF, настраиваемой сервером дальностью, редстоуном, списком до 16 целей с поддержкой Unicode и ID сущностей и выгрузкой гильз; перед выстрелом она сопровождает цель в течение пяти тиков; игроки исключены. Нужны испытания в игре и с защитой. [Tesla](FLUORESCENT-TUBE-1.7.10.md), [турель](TURRET-1.7.10.md). |
| Жидкий бетон | Зарегистрирована жидкость для резервуаров и рецепт смесителя. Собственных размещаемого блока, растекания и затвердевания в мире ещё нет; правила затвердевания подготовлены отдельно. [Подробнее](CONCRETE-1.7.10.md). |
| Размещатель жидкости и проходной изолятор | Подготовлены алгоритмы и предварительные проверки; игровые устройства, размещение жидкости, формирование изолятора и перенос проводов **не реализованы**. [Размещатель](FLUID-PLACER-1.7.10.md), [изолятор](FEEDTHROUGH-1.7.10.md). |
| Защита и исправления | Интегрированы изменения серверных проверок доступа и владельца для ряда инструментов, снарядов, мультиблоков и автоматических передач; изменены также обработка RF и топлива, части NEI, локализация, ресурсы и совместимость. Сторонние обработчики могут вызывать побочные эффекты; абсолютная атомарность и безопасность регионов не гарантируются. |
| Сборка и тесты | Разделены клиентский и серверный JAR, добавлены CI, регрессионные тесты и автоматическая публикация. Заметки релизов с 0.7.56 находятся в [архиве](.github/release-notes/); это исторические записи, поэтому промежуточные ограничения могли позже измениться. |

См. [авторство и источники портированных ресурсов](CREDITS-1.7.10.md). Оригинальный журнал до 0.7.7 сохранён в [changelog.md](changelog.md).

## Что осталось сделать

Поверхности жидкости и предварительные частицы смесителя реализованы; соответствующий пункт завершён на уровне кода, но требует проверки в игре.

На текущий момент выделено **10 известных направлений разработки** и **4 группы обязательных проверок** ниже. Это не точное число коммитов или всех отличий от IE 1.12.2: полного аудита версии 1.12.2 ещё нет, а каждое направление может потребовать нескольких изменений. Некоторые возможности 1.7.10 потребуют адаптации, а не буквального переноса.

| # | Оставшееся направление | Состояние |
|---|---|---|
| 1 | Смеситель: рецепты и обработка | Очередь оригинала не перенесена; оплаченный прогресс последовательного процесса привязан к снимку использованных стаков; из зелий добавлено неловкое зелье, ряд базовых переходов, допустимые продлённые, усиленные и взрывные варианты, превращения приготовленным паучьим глазом, дальнейшую обработку взрывных зелий, промежуточные обычные и густое зелья и розлив; остальные переходы ещё не перенесены. Контейнерные остатки и зелья требуют игровых испытаний. |
| 2 | Автоматический верстак | Нет полной очереди оригинала и отображения всех обрабатываемых предметов; предварительное движение представителей входных слотов и анимация механизма требуют игровых испытаний; возврат контейнеров и их извлечение внешним устройством с входного порта требуют игровых проверок; автоматической отправки остатков нет. |
| 3 | Садовый клош | Завершить сопоставление культур, визуализации и параметров роста с 1.12.2; текущая реализация частичная. |
| 4 | Катушка Теслы | Ограниченный творческий прототип: новые катушки размещаются связанной двухблочной парой, старые остаются одноблочными; функциональность и проверки в игре неполны. |
| 5 | Оружейная турель | Вместо полноценной турели сейчас творческий прототип; есть предварительный GUI, ограниченный список целей, выгрузка гильз и экспериментальные снаряды семи типов; остальные типы патронов и полноценная турель ещё не перенесены. |
| 6 | Химическая турель | Не реализована; нужны обработка жидкостей, эффектов, энергия, модель, GUI и защита. |
| 7 | Проходной изолятор | Есть предварительные проверки, но нет формирования, сохранения промежуточного блока и переноса проводов. |
| 8 | Размещатель жидкости | Есть подготовительные алгоритмы, но нет рабочего блока и безопасного размещения/растекания с учётом регионов. |
| 9 | Жидкий бетон | Нет собственного размещаемого блока, сохранения возраста, растекания, затвердевания и эффектов в мире. |
| 10 | Люминесцентная трубка | Нет полноценного динамического освещения мира; часть поведения оригинала не перенесена. |

**Проверки:** (1) реальные клиент и сервер Forge, сохранение и обновление миров; (2) HaswellCore/EventHelper с реально подключёнными приватами; (3) NEI, MineTweaker, RF и жидкости с конкретными версиями других модов; (4) отображение, модели и прозрачность с Angelica и шейдерами. Предупреждение о выборе креозота требует отдельного исследования совместимости; его исправление пока не заявлено. Предметы и поведение, намеренно ограниченные ради защиты игроков и регионов, не считаются автоматически недостающими функциями.

При построении рецептов переработки дуговой печи рецепт с пустым списком Ore Dictionary пропускается целиком, а поток продолжает обработку остальных; запуск потока происходит после инициализации его полей. Исправление не устраняет регистрацию некорректных рецептов другими модами и ещё не проверено в реальной сборке.

## Внесённые изменения

Ниже сохранены основные изменения **v0.8.123**; актуальное состояние описано выше и в заметках релизов; ссылка ведёт на коммит, в котором они внесены. Проверки на заглушках и сборка CI не заменяют проверку в игре.

| # | Описание изменения | Коммит |
|---|---|---|
| 1 | **Серебряный патрон:** творческий оружейный прототип принимает патрон 1.7.10 с метаданными `9` и создаёт снаряд с серебряным источником урона. Совместимость с Witchery ещё не испытана. | [9f8a6d5](https://github.com/Max-Haswell/Immersive-Engineering/commit/9f8a6d51b5f4d2c153a51f01f9c075de5f356da9) |
| 2 | **Настройка урона:** для пяти поддерживаемых типов патронов доступны отдельные значения в конфигурации. Прежний урон сохранён по умолчанию; ноль отключает урон, но не расход ресурсов. | [9f8a6d5](https://github.com/Max-Haswell/Immersive-Engineering/commit/9f8a6d51b5f4d2c153a51f01f9c075de5f356da9) |
| 3 | **Защита приручённых существ:** стандартные `EntityTameable` с `isTamed()` исключены из выбора и попадания, даже если реализуют `IMob`. Это не универсальная проверка всех модовых существ. | [9f8a6d5](https://github.com/Max-Haswell/Immersive-Engineering/commit/9f8a6d51b5f4d2c153a51f01f9c075de5f356da9) |
| 4 | **Регрессии и сборка:** прошли 129 тестов на заглушках, клиентская и серверная сборки CI и публикация. Настоящая игра, модовые существа и приваты не проверены. | [9f8a6d5](https://github.com/Max-Haswell/Immersive-Engineering/commit/9f8a6d51b5f4d2c153a51f01f9c075de5f356da9) |

Предыдущие выпуски и их подробности сохранены в [архиве заметок](.github/release-notes/). Историческая хронология ниже охватывает этапы до v0.8.112; записи описывают состояние на момент изменений и могут быть устаревшими.
<details>
<summary>Хронология изменений после 0.7.7</summary>

| # | Коммит | Описание изменения |
|---|---|---|
| 1 | [610a64b5](https://github.com/Max-Haswell/Immersive-Engineering/commit/610a64b5e1cf84a2968c76076c14382c0d60fd22) | Add files via upload |
| 2 | [4011267c](https://github.com/Max-Haswell/Immersive-Engineering/commit/4011267cb27b7f307dd37386bf1755f479e100b2) | Begin integrating shared 1.7.10 fixes and add build checks |
| 3 | [2310e1fe](https://github.com/Max-Haswell/Immersive-Engineering/commit/2310e1febc90972471c03752b1e0a83d933a13e8) | Expose build diagnostics in check annotations |
| 4 | [985b39e6](https://github.com/Max-Haswell/Immersive-Engineering/commit/985b39e676296c3081a54f54c1f194e5f31c83e2) | Improve Gradle failure diagnostics |
| 5 | [fa0423a2](https://github.com/Max-Haswell/Immersive-Engineering/commit/fa0423a29e79fda9f48a233342ec603169d72920) | Update legacy ForgeGradle for current download endpoints |
| 6 | [26463ee7](https://github.com/Max-Haswell/Immersive-Engineering/commit/26463ee75090fd4f0bb9bc7f79d6d03ed5a08018) | Add GTNH optional API dependencies for 1.7.10 compilation |
| 7 | [1a3f418a](https://github.com/Max-Haswell/Immersive-Engineering/commit/1a3f418ab453ef25053fb413bdf3cd6f9acb0f75) | Add legacy repositories for IC2 and Thaumcraft APIs |
| 8 | [09905467](https://github.com/Max-Haswell/Immersive-Engineering/commit/099054678c3c96e8e8fc4b048515484eceea04e6) | Add legacy ComputerCraft, EE3 and Hydraulicraft compile APIs |
| 9 | [c950171b](https://github.com/Max-Haswell/Immersive-Engineering/commit/c950171b938fedacb3a3b1e24b9a6518eee6977d) | Add remaining machine integration APIs and improve diagnostics |
| 10 | [444dddef](https://github.com/Max-Haswell/Immersive-Engineering/commit/444dddef0db546491658834b04125d57889e408d) | Include AquaTweaks compile API from supplied fixes |
| 11 | [6b976f73](https://github.com/Max-Haswell/Immersive-Engineering/commit/6b976f73cc6d6214f2ba4ce6d541766df7beda05) | Adapt NEI recipe handlers to GTNH generic API |
| 12 | [0830a242](https://github.com/Max-Haswell/Immersive-Engineering/commit/0830a242ce8e1489cbb200637c791b918307af19) | Adapt GregTech energy integration to GTNH API |
| 13 | [ad892f2e](https://github.com/Max-Haswell/Immersive-Engineering/commit/ad892f2ec5c2e369833a9217aff97e6aed87449d) | Publish successful verification build as Actions artifact |
| 14 | [ada85f1b](https://github.com/Max-Haswell/Immersive-Engineering/commit/ada85f1b16ba77c15ad16dfd6684b71d4b7bbe09) | Port supplied fixes and isolate optional EventHelper integration |
| 15 | [f19a8461](https://github.com/Max-Haswell/Immersive-Engineering/commit/f19a84611bb3c083d69ee811aa7e7d9e72c9c410) | Verify client and server distribution metadata in CI |
| 16 | [2311ac1d](https://github.com/Max-Haswell/Immersive-Engineering/commit/2311ac1d0e0b33b92456467a40290b6424b72749) | Merge remote-tracking branch 'origin/1.7.10' into arena/7b85b4be-immersive-engineering Co-authored-by: arena-agent &lt;297053741+arena-agent@users.noreply.github.com&gt; |
| 17 | [720bd778](https://github.com/Max-Haswell/Immersive-Engineering/commit/720bd7783a1c83324c01a11b88cd6e76fb33d27e) | Prepare dual 0.7.8 release builds and remove imported fix archives |
| 18 | [985e47b4](https://github.com/Max-Haswell/Immersive-Engineering/commit/985e47b488e55a046c7285634bf51f2f9b44b9e1) | Format release notes in Russian with version and installation guide |
| 19 | [66d7f41b](https://github.com/Max-Haswell/Immersive-Engineering/commit/66d7f41b72142270348a5977e16c282689c417b4) | Fix EventHelper configuration path and update release workflow |
| 20 | [80f6c6ee](https://github.com/Max-Haswell/Immersive-Engineering/commit/80f6c6ee733266b5a6b07b7a31e0a90da76cfe6b) | Update Russian localization for client and server |
| 21 | [e953385b](https://github.com/Max-Haswell/Immersive-Engineering/commit/e953385b18b5d447e6a876137b64b2b667ebfe97) | Исправлены накопитель и обработка топлива, улучшены диагностика и проверки |
| 22 | [d1ce93a7](https://github.com/Max-Haswell/Immersive-Engineering/commit/d1ce93a7764b80cd59993ad230a0fe90b8d40157) | Добавлены стальные инструменты и меч для Minecraft 1.7.10 |
| 23 | [fe33e7a1](https://github.com/Max-Haswell/Immersive-Engineering/commit/fe33e7a19d1a2a8f9c4551360a704b9cce0041ff) | Добавлен комплект стальной брони для Minecraft 1.7.10 |
| 24 | [3d71a90f](https://github.com/Max-Haswell/Immersive-Engineering/commit/3d71a90f20bf7b93caafe9e933060fadf756507e) | Добавлен аккумуляторный рюкзак для Minecraft 1.7.10 |
| 25 | [75ec3dd1](https://github.com/Max-Haswell/Immersive-Engineering/commit/75ec3dd19efc09ff10fbe1f76fad124175487fcb) | Добавлены наушники для механизмов и защита зарядки стопок |
| 26 | [63c3d599](https://github.com/Max-Haswell/Immersive-Engineering/commit/63c3d599ebf123669ddc397f5b458c0ce53ecf71) | Добавлен костюм Фарадея с защитой от урона flux |
| 27 | [1e6c8a52](https://github.com/Max-Haswell/Immersive-Engineering/commit/1e6c8a52107bab583b917f66006c1e4f18a5fa6a) | Добавлен переносной набор обслуживания инструментов |
| 28 | [3003959d](https://github.com/Max-Haswell/Immersive-Engineering/commit/3003959d7e1fe3e6407edd210caa73e94718f79b) | Добавлен начальный вариант садового клоша |
| 29 | [933b8a4c](https://github.com/Max-Haswell/Immersive-Engineering/commit/933b8a4c8fd4b0f8cedf37e8707ed9fdc9241a05) | Перенесены оригинальные текстуры и модели, исправлена отсутствующая текстура |
| 30 | [6aada5d0](https://github.com/Max-Haswell/Immersive-Engineering/commit/6aada5d0b3a06608d97dd7b29f406b2dd7e5f9de) | Исправлены отсутствующие текстуры особых револьверов |
| 31 | [025c3020](https://github.com/Max-Haswell/Immersive-Engineering/commit/025c3020d5022d0a880a33955e7c95c488fbe11d) | Перенесён оригинальный интерфейс садового клоша |
| 32 | [462a43cd](https://github.com/Max-Haswell/Immersive-Engineering/commit/462a43cd2aada3e979d0803230a65ee7d8afb059) | Добавлены культуры садового клоша для 1.7.10 |
| 33 | [907ad7cf](https://github.com/Max-Haswell/Immersive-Engineering/commit/907ad7cfd5cca0faefd48ea9db9c5351ece9c0c3) | Перенесена оригинальная модель предмета садового клоша |
| 34 | [61c362b4](https://github.com/Max-Haswell/Immersive-Engineering/commit/61c362b40e1407e84f865026aee31047c5b00b8c) | Добавлено трёхблочное размещение садового клоша |
| 35 | [db1ff3f3](https://github.com/Max-Haswell/Immersive-Engineering/commit/db1ff3f3b6fed026cc60cc67a76e4363480d98a4) | Улучшены рост и урожай садового клоша |
| 36 | [4c5583e0](https://github.com/Max-Haswell/Immersive-Engineering/commit/4c5583e04a71d8219793f75d4edb17399bfb3012) | Добавлена защищённая автоматическая выгрузка клоша |
| 37 | [c6d2aaab](https://github.com/Max-Haswell/Immersive-Engineering/commit/c6d2aaabdc919012e0fdb6a52b152e7927cc9b3d) | Добавлена регистрация дополнительных культур садового клоша |
| 38 | [5c728e2c](https://github.com/Max-Haswell/Immersive-Engineering/commit/5c728e2c224389ad822cb33df00d35b479201605) | Начат перенос люминесцентной трубки: оригинальная модель, рецепт и размещение |
| 39 | [906523de](https://github.com/Max-Haswell/Immersive-Engineering/commit/906523de571e38c04e4cfe659bdb748d83f19d0f) | Удалить служебный файл Python из исходников |
| 40 | [c9612ea2](https://github.com/Max-Haswell/Immersive-Engineering/commit/c9612ea287099cd6c4d73720fbbba47deb8aa5fc) | Добавлена регистрация удобрений садового клоша |
| 41 | [13a0f334](https://github.com/Max-Haswell/Immersive-Engineering/commit/13a0f334a9adbdcde948cc4e9dd8155676c59b49) | Добавлена настройка цвета трубки в верстаке и наборе обслуживания |
| 42 | [47ebf9ca](https://github.com/Max-Haswell/Immersive-Engineering/commit/47ebf9caeb12d3ea128d8be1cd127947cdca0738) | Добавлена поддержка удобрений IC2 и Forestry в клоше |
| 43 | [a955604f](https://github.com/Max-Haswell/Immersive-Engineering/commit/a955604f345ef6aec051860f527bad7183ac2a42) | Улучшено отображение кактуса и плодов в садовом клоше |
| 44 | [cc0e63f7](https://github.com/Max-Haswell/Immersive-Engineering/commit/cc0e63f7618955e6e6ab5a69a2764a80312090dd) | Добавлено выращивание свёклы Et Futurum Requiem в клоше |
| 45 | [628a4db8](https://github.com/Max-Haswell/Immersive-Engineering/commit/628a4db8c7b8cee124cfc2f6d13321cb4b86344e) | Добавлен инженерный щит с направленным блокированием |
| 46 | [6e424a6b](https://github.com/Max-Haswell/Immersive-Engineering/commit/6e424a6bee98e56a5fadc0856e35945c4363c33c) | Добавлены модули вспышки и электрошока инженерного щита |
| 47 | [b3067d49](https://github.com/Max-Haswell/Immersive-Engineering/commit/b3067d49275bdedc518e2b2f187269ac3bb53132) | Добавлены оригинальные шейдеры инженерного щита |
| 48 | [9d3ae24b](https://github.com/Max-Haswell/Immersive-Engineering/commit/9d3ae24b455d8b41ddfe790faca1bbb339bb36f5) | Добавлено магнитное переключение щита в основную руку |
| 49 | [93449f61](https://github.com/Max-Haswell/Immersive-Engineering/commit/93449f619848f42f3ff4cf8336f3562f5455e4e0) | Исправлено повторное переключение вручную перемещённого щита |
| 50 | [02b424db](https://github.com/Max-Haswell/Immersive-Engineering/commit/02b424dbf4e64d2f4886482989fd45c61b649e28) | Начат перенос смесителя: API рецептов и распределение ингредиентов |
| 51 | [4bdcf43c](https://github.com/Max-Haswell/Immersive-Engineering/commit/4bdcf43cb6f569f350ed8bcaab5c57220232fc9d) | Смеситель: многожидкостный резервуар, схема и оригинальные ресурсы |
| 52 | [857b726f](https://github.com/Max-Haswell/Immersive-Engineering/commit/857b726f1c07919c07505cafae93fbe016bf68f2) | Смеситель: серверная обработка рецептов и расход энергии |
| 53 | [c7ee6fc7](https://github.com/Max-Haswell/Immersive-Engineering/commit/c7ee6fc7cc4bce6e250c08df45c1920996c09028) | Смеситель: серверный TileEntity, инвентарь и порты |
| 54 | [63724572](https://github.com/Max-Haswell/Immersive-Engineering/commit/63724572b5a0daf1954a5201b223f0ec42db35fa) | Смеситель: контейнер и интерфейс с оригинальной текстурой |
| 55 | [b4b85bad](https://github.com/Max-Haswell/Immersive-Engineering/commit/b4b85bad4598e053cd746255ed56a3a6b44b9f0e) | Смеситель: проверка защищённой конструкции и рендер оригинальной модели |
| 56 | [583c70eb](https://github.com/Max-Haswell/Immersive-Engineering/commit/583c70eb7a00ebd944677d7b3baebd23b3b3fa98) | Смеситель: транзакция формирования конструкции с откатом |
| 57 | [d0943a4d](https://github.com/Max-Haswell/Immersive-Engineering/commit/d0943a4d4018c38f57d02ba9c6e10cc30b7d8640) | Смеситель: защищённый демонтаж с откатом и проверкой содержимого |
| 58 | [9da1c97b](https://github.com/Max-Haswell/Immersive-Engineering/commit/9da1c97b88f0f63cbb349a9002875f3ffa9aa310) | Смеситель: проверка целостности и тесты транзакций в имитации мира |
| 59 | [7fec6fb9](https://github.com/Max-Haswell/Immersive-Engineering/commit/7fec6fb9f4ea5e40459057f5c28120a4470ee2ed) | Исправлены имена клиентской и серверной сборок |
| 60 | [27783f83](https://github.com/Max-Haswell/Immersive-Engineering/commit/27783f83ffb85334bd0dd11c6272fc63e646d017) | Исправлена гонка загрузки текстур револьверов |
| 61 | [ca10109d](https://github.com/Max-Haswell/Immersive-Engineering/commit/ca10109d227d4759731de530d15bb9125a228819) | Исправлен масштаб щита в руке |
| 62 | [2fde475c](https://github.com/Max-Haswell/Immersive-Engineering/commit/2fde475c7ab5874ec48cc73d8a7b2795983ffe14) | Смеситель: поиск рецепта с учётом ёмкости |
| 63 | [06ca151e](https://github.com/Max-Haswell/Immersive-Engineering/commit/06ca151e22d54b3b8da1d6b44d03ce4bea5adbae) | Смеситель: повторная проверка состояния при транзакции |
| 64 | [e12f5af8](https://github.com/Max-Haswell/Immersive-Engineering/commit/e12f5af8cc5a5a8da3d571be7c8fd314d1ca7c72) | Смеситель: сохранение NBT исходных труб |
| 65 | [7c29e73e](https://github.com/Max-Haswell/Immersive-Engineering/commit/7c29e73e3b9bda4a008c62e847379ca7dfae512c) | Смеситель: управляемый возврат энергии перед демонтажем |
| 66 | [f38d5fe8](https://github.com/Max-Haswell/Immersive-Engineering/commit/f38d5fe8b25cb6a8dd9baf0bc81eab5fb61c9cd4) | Смеситель: сохранение процесса и выбор жидкостей |
| 67 | [06cf2bd1](https://github.com/Max-Haswell/Immersive-Engineering/commit/06cf2bd1d68a588044085c5d3196a64463c0dd5c) | Исправлена проверка режима энергии и диагностика CI |
| 68 | [fdabb639](https://github.com/Max-Haswell/Immersive-Engineering/commit/fdabb6391f873084a4dcb2d9649f9b4a7ee04a71) | Исправлена проверка серверного контейнера |
| 69 | [a21c4a51](https://github.com/Max-Haswell/Immersive-Engineering/commit/a21c4a5186927fe31581da38f8a1d65dd718e6d9) | Клош: проверка целостности и подробные описания релизов |
| 70 | [700c1190](https://github.com/Max-Haswell/Immersive-Engineering/commit/700c1190533eb5d2c7d6f46185cf0d1db099027f) | Клош: API жидких удобрений и синхронизация резервуара |
| 71 | [f79d88eb](https://github.com/Max-Haswell/Immersive-Engineering/commit/f79d88ebf76a9666e81a426148740ba11618005f) | Смеситель: возврат RF в выбранный предмет |
| 72 | [38a197f0](https://github.com/Max-Haswell/Immersive-Engineering/commit/38a197f0c0dadf081a6d41bb92061a48bbcff70a) | Смеситель: защищённая активная передача жидкости |
| 73 | [3c29bf72](https://github.com/Max-Haswell/Immersive-Engineering/commit/3c29bf72415134139d2751f77c942dc356baafa7) | Автоматический верстак: схема и план ингредиентов |
| 74 | [afa8303b](https://github.com/Max-Haswell/Immersive-Engineering/commit/afa8303b36fa3244921f84c6d69c9aa9e5ce8913) | Смеситель: безопасный отказ при ошибке приёмника |
| 75 | [c436e061](https://github.com/Max-Haswell/Immersive-Engineering/commit/c436e061aa33c9c03efa4d8f2793217c0965d406) | Автоматический верстак: обработка и сохранение рецепта |
| 76 | [a545cb4b](https://github.com/Max-Haswell/Immersive-Engineering/commit/a545cb4ba6a20c417e3a43741a585d07e8435722) | Автоматический верстак: проверка установленного чертежа |
| 77 | [b81918f1](https://github.com/Max-Haswell/Immersive-Engineering/commit/b81918f10c20a459dac28de5401606e4499d1ac2) | Автоматический верстак: контроллер, RF и инвентарь |
| 78 | [391660e0](https://github.com/Max-Haswell/Immersive-Engineering/commit/391660e01fd76b2a8ec80fee628de1e5e36cec2d) | Автоматический верстак: контейнер и выбор рецепта |
| 79 | [f5603197](https://github.com/Max-Haswell/Immersive-Engineering/commit/f5603197870eea71f9f5a4ea3525d0c72ba9de47) | Автоматический верстак: возврат RF и тест мира |
| 80 | [bf56f249](https://github.com/Max-Haswell/Immersive-Engineering/commit/bf56f249e34e870bf81c187bd1a80126721d8c5a) | Автоматический верстак: повторная проверка доступа |
| 81 | [4c3cf55a](https://github.com/Max-Haswell/Immersive-Engineering/commit/4c3cf55a841108e12bf4fde1b7b9db81e5637c60) | Смеситель: проверка мира и дистанции при транзакциях |
| 82 | [7d11d142](https://github.com/Max-Haswell/Immersive-Engineering/commit/7d11d142c7197f62d9833e94e46c80d0fa971745) | Смеситель: безопасное взаимодействие с частями |
| 83 | [2722ec8a](https://github.com/Max-Haswell/Immersive-Engineering/commit/2722ec8a37cba46c8158d9a2c9d3d19bee5d746c) | Смеситель: выбор точки формирования молотом |
| 84 | [ac9c2212](https://github.com/Max-Haswell/Immersive-Engineering/commit/ac9c2212fa08db16d62b6ceac4e1ea9705c079c8) | Register experimental mixer multiblock |
| 85 | [7b6f4a4c](https://github.com/Max-Haswell/Immersive-Engineering/commit/7b6f4a4ca99bed758e102f05551667ffbc1088bf) | Add auto workbench structure preflight |
| 86 | [f113d9d0](https://github.com/Max-Haswell/Immersive-Engineering/commit/f113d9d0c88dd69aedeedfbb2eeb72861b1008df) | Prepare auto workbench formation transaction |
| 87 | [f306b564](https://github.com/Max-Haswell/Immersive-Engineering/commit/f306b564c7e6c47c467e8e028a85c5d62b125190) | Prepare auto workbench dismantling transaction |
| 88 | [80f39e2d](https://github.com/Max-Haswell/Immersive-Engineering/commit/80f39e2d2a903a4c1ff34d7b9d4777d5689b0975) | Prepare workbench ownership and guarded item transfer |
| 89 | [4ceeafa8](https://github.com/Max-Haswell/Immersive-Engineering/commit/4ceeafa82f639450477014af6fa1a47443851abc) | Connect guarded workbench item output |
| 90 | [8b13c539](https://github.com/Max-Haswell/Immersive-Engineering/commit/8b13c5395cb11a0456e645aaecb3193240b95dbd) | Prepare workbench block and formation adapter |
| 91 | [b8f3971b](https://github.com/Max-Haswell/Immersive-Engineering/commit/b8f3971b29457667c26c400f344bdd771edfed7e) | Prepare legacy auto workbench renderer |
| 92 | [b8b5cd9a](https://github.com/Max-Haswell/Immersive-Engineering/commit/b8b5cd9a1bc4e2520f4adae7ee74ce7e3e992409) | Register experimental auto workbench multiblock |
| 93 | [83a72313](https://github.com/Max-Haswell/Immersive-Engineering/commit/83a723136955cb99c38954312173599b374c464d) | Adjust first-person shield and add machine manual pages |
| 94 | [2f74ba7f](https://github.com/Max-Haswell/Immersive-Engineering/commit/2f74ba7f2e915584c62e8d02b830a802c1ea4214) | Prepare Tesla pulse activation for fluorescent tube |
| 95 | [40d6757c](https://github.com/Max-Haswell/Immersive-Engineering/commit/40d6757cb7e5b2d5d80e502368bb7ff662b5e7ce) | Prepare permission checked Tesla tube field |
| 96 | [248dffa7](https://github.com/Max-Haswell/Immersive-Engineering/commit/248dffa79c6c8e2b2d45d363ec0cec2cdb2b88b0) | Prepare RF-safe Tesla coil placement and recovery |
| 97 | [0d4f68b0](https://github.com/Max-Haswell/Immersive-Engineering/commit/0d4f68b0f4e1337ffc08f0721c85e4f5e563e254) | Avoid stale client RF blocking Tesla coil removal |
| 98 | [e3606882](https://github.com/Max-Haswell/Immersive-Engineering/commit/e36068829d25ea20c7580248f4b2613f55115eb6) | Prepare concrete curing rules for 1.7.10 |
| 99 | [0afcade3](https://github.com/Max-Haswell/Immersive-Engineering/commit/0afcade3990952f58f51e873a4c2f569aeafb264) | Preserve mixer progress resets and verify RF extraction |
| 100 | [16ecc653](https://github.com/Max-Haswell/Immersive-Engineering/commit/16ecc653cc1f4fc53b555a41dde4bfc9106dcb14) | Prevent mixer consuming container-item remainders |
| 101 | [4c9585db](https://github.com/Max-Haswell/Immersive-Engineering/commit/4c9585dbc105bd7526fb80b1ee3d9ada9c76432c) | Check complete fluorescent tube placement volume |
| 102 | [b61984c0](https://github.com/Max-Haswell/Immersive-Engineering/commit/b61984c0f40a2693fbbfe638ed8f64b009e7a2e1) | Expose Tesla coil prototype for creative testing |
| 103 | [7dcba33e](https://github.com/Max-Haswell/Immersive-Engineering/commit/7dcba33eec726bb8a77b8429fdbcdbd21852ef26) | Enable manual RF recovery from Tesla prototype |
| 104 | [6dbc6017](https://github.com/Max-Haswell/Immersive-Engineering/commit/6dbc601787c1427d5143fa43b2f995c88f7c2e4c) | Add mixer liquid concrete tank recipe |
| 105 | [b0b0e2a0](https://github.com/Max-Haswell/Immersive-Engineering/commit/b0b0e2a0c2bfda542a1a599561959895474b2f44) | Render Tesla creative prototype with adapted model |
| 106 | [79e77b2a](https://github.com/Max-Haswell/Immersive-Engineering/commit/79e77b2ae20b34885f1b2f05120e3e2cd66a0d0f) | Add Tesla prototype redstone and range controls |
| 107 | [d34adb1c](https://github.com/Max-Haswell/Immersive-Engineering/commit/d34adb1c604c931b6f44df86a407d03345f97a85) | Reserve cloche harvest before automatic output |
| 108 | [86eedad0](https://github.com/Max-Haswell/Immersive-Engineering/commit/86eedad0067fb4b93b61f63bf7b27ee885657bc5) | Distribute cloche output and add concrete bucket |
| 109 | [493e90bf](https://github.com/Max-Haswell/Immersive-Engineering/commit/493e90bf45f21562a001040146ca7a61c588526d) | Harden bottling containers and cloche inventory |
| 110 | [3c9aab0f](https://github.com/Max-Haswell/Immersive-Engineering/commit/3c9aab0f01f3590d4fe7196afc57b6e5c1cb83af) | Prepare fluid placer search and feedthrough checks |
| 111 | [975a4b91](https://github.com/Max-Haswell/Immersive-Engineering/commit/975a4b91608512a42a7a364967103434cb85d0dc) | Add feedthrough world preflight and fluid reservation policy |
| 112 | [1f4ec2fe](https://github.com/Max-Haswell/Immersive-Engineering/commit/1f4ec2fe04d430cf26424e6bf6d95a2b1d07c020) | Add cocoa crop and protect cloche container access |
| 113 | [c3460de3](https://github.com/Max-Haswell/Immersive-Engineering/commit/c3460de395648b536d84aaa1675a54c2e5b8a68e) | Add opt-in Tesla mob mode and harden RF powerpack |
| 114 | [d582c3ab](https://github.com/Max-Haswell/Immersive-Engineering/commit/d582c3ab07bea8872c862dde0901b7c78d182edd) | Render Tesla arcs and validate RF charging results |
| 115 | [f0d3eefd](https://github.com/Max-Haswell/Immersive-Engineering/commit/f0d3eefdcd02924d590ed01b9561819f4ff4a289) | Guard manual RF recovery against reentrant callbacks |
| 116 | [042e8900](https://github.com/Max-Haswell/Immersive-Engineering/commit/042e89003d75d6ef8f5d273deb55df9915123e29) | Reserve RF before external charging and prepare turret range rules |
| 117 | [7054eaa1](https://github.com/Max-Haswell/Immersive-Engineering/commit/7054eaa1fe2d830e90aeed9a39aea20400ce3436) | Add experimental RF gun turret prototype |
| 118 | [02de01d7](https://github.com/Max-Haswell/Immersive-Engineering/commit/02de01d71fb657503a6f8d7023e359a1ab309802) | Revalidate item output after permission callbacks |
| 119 | [ec3a40f4](https://github.com/Max-Haswell/Immersive-Engineering/commit/ec3a40f494c109d54985f243ca4d79234dd8f0e7) | Add manual turret servicing and fluid target preflight |
| 120 | [9bbfe04d](https://github.com/Max-Haswell/Immersive-Engineering/commit/9bbfe04dd33e89be42231d774e2c8dd81dfc06be) | Use public tile world accessor in fluid preflight |
| 121 | [ddd3529e](https://github.com/Max-Haswell/Immersive-Engineering/commit/ddd3529ef3efd0ab6b1506a46acb4644fc892437) | Render gun turret prototype and harden chemthrower shots |
| 122 | [a4a5fccb](https://github.com/Max-Haswell/Immersive-Engineering/commit/a4a5fccbc3b950c6c7cb7d5f3a1c1b15d740f2fd) | Block turret shots through entities and recheck feedthrough preflight |
| 123 | [b0755793](https://github.com/Max-Haswell/Immersive-Engineering/commit/b0755793ca5e91158ae31de1d0af5cc4d155eb64) | Show brief server-synchronized gun turret tracer |
| 124 | [eb5c431c](https://github.com/Max-Haswell/Immersive-Engineering/commit/eb5c431cb0276177ee78a9fb05ca4918913dec80) | Render shield viewport transparently and raise it toward camera |
| 125 | [90aac31f](https://github.com/Max-Haswell/Immersive-Engineering/commit/90aac31f6a8f6dd4d32df1038742336b9ca0af91) | Render technical multiblock parts with clear previews |
| 126 | [7f8a134e](https://github.com/Max-Haswell/Immersive-Engineering/commit/7f8a134e0d51f5245e3f2363c3f4997343fca29a) | Add optional chorus cultivation to garden cloche |
| 127 | [1e412773](https://github.com/Max-Haswell/Immersive-Engineering/commit/1e412773f4aa879abc88a48304d070095d03cf32) | Support Thermal Expansion fertilizers in garden cloche |
| 128 | [8d43cb1b](https://github.com/Max-Haswell/Immersive-Engineering/commit/8d43cb1b64669d87c8058c08884ec9085b4a27b7) | Aim gun turret prototype model toward last shot |
| 129 | [318a4bb8](https://github.com/Max-Haswell/Immersive-Engineering/commit/318a4bb88bc479a2e8a45dd36cbe1e415966bf1a) | Add vertical aiming and shot sound to turret prototype |
| 130 | [64895d4d](https://github.com/Max-Haswell/Immersive-Engineering/commit/64895d4d83c3f4f5044bb4a59ae5cb897ac9daf4) | Show garden cloche crops in NEI |
| 131 | [311eec16](https://github.com/Max-Haswell/Immersive-Engineering/commit/311eec16cfe8bfebd915fb14211099804323ccf9) | Show mixer recipes in NEI |
| 132 | [71a049dc](https://github.com/Max-Haswell/Immersive-Engineering/commit/71a049dcd1abbb768a77f3a51ad63575411eff13) | Add MineTweaker mixer recipe integration |
| 133 | [d1125a62](https://github.com/Max-Haswell/Immersive-Engineering/commit/d1125a620626ef800a080f25d3b0402b0166ef07) | Add reversible MineTweaker mixer recipe clearing |
| 134 | [0091994a](https://github.com/Max-Haswell/Immersive-Engineering/commit/0091994a2c0f1b1560f1b962e7e5748c807a3481) | Support counted MineTweaker mixer ingredients |
| 135 | [12d3b0b9](https://github.com/Max-Haswell/Immersive-Engineering/commit/12d3b0b9e7740ed9a85eae821e0aebf1d3e5ae66) | Add MineTweaker custom garden cloche recipes |
| 136 | [9730d425](https://github.com/Max-Haswell/Immersive-Engineering/commit/9730d42509b7a3c796d4ff16c3cb11c2112688cc) | Сводка отличий в README и исправление поиска контейнеров NEI смесителя |
| 137 | [309b02d4](https://github.com/Max-Haswell/Immersive-Engineering/commit/309b02d46cf6abf659434669a63c3e2699ffe997) | Рендер и рост клоша с учётом выбранного рецепта |
| 138 | [157b8c0f](https://github.com/Max-Haswell/Immersive-Engineering/commit/157b8c0f8a37cb22187f88c5a2b5c04e506f4249) | Твёрдые удобрения клоша через MineTweaker |
| 139 | [2f37a565](https://github.com/Max-Haswell/Immersive-Engineering/commit/2f37a565a1d1112797beeaa34d5aa2c1ea4dd701) | Жидкие удобрения клоша через MineTweaker |
| 140 | [096608fe](https://github.com/Max-Haswell/Immersive-Engineering/commit/096608fe38a9643f5835de80a6a823da1d10fde6) | Настраиваемый расход RF и жидкости садового клоша |
| 141 | [7171a8f3](https://github.com/Max-Haswell/Immersive-Engineering/commit/7171a8f372bad35a2cdffafd153077cb1a0cbfb2) | Поиск wildcard-рецептов клоша в NEI |
| 142 | [2392402e](https://github.com/Max-Haswell/Immersive-Engineering/commit/2392402e82565062485c03c6d0e0c2d678307243) | Анимация мешалки и перечень оставшейся работы |
| 143 | [9f0d6a0b](https://github.com/Max-Haswell/Immersive-Engineering/commit/9f0d6a0b257eadfd1bc4eb284d1e56205a2b4339) | Поверхности жидкостей и порядок слоёв смесителя |
| 144 | [b16ba75b](https://github.com/Max-Haswell/Immersive-Engineering/commit/b16ba75b2b2c9cbedd5dc65835b2cb2c77ce836c) | Клиентские частицы жидкости смесителя |
| 145 | [c07da7ca](https://github.com/Max-Haswell/Immersive-Engineering/commit/c07da7cacc2fbc40c98bc6d0365ea001b8c3fb34) | Подготовка размещения контейнерных остатков смесителя |
| 146 | [a6d3e2d8](https://github.com/Max-Haswell/Immersive-Engineering/commit/a6d3e2d808400ea02d7f8292ae8456782360813b) | Подготовка получения контейнерных остатков через Forge |
| 147 | [30420930](https://github.com/Max-Haswell/Immersive-Engineering/commit/30420930ada780cf7f1b6eb84677853cf9e96ef7) | Подготовка проверки состояния завершения смесителя |
| 148 | [f0934ca4](https://github.com/Max-Haswell/Immersive-Engineering/commit/f0934ca48ea8abd779c4320776f94f17d235a16e) | Возврат контейнерных остатков смесителя |
| 149 | [0bb48be1](https://github.com/Max-Haswell/Immersive-Engineering/commit/0bb48be136920f7d025ca9d9ccfa0cc274cd5be1) | Исправлена тестовая заглушка хранения энергии |
| 150 | [1222e556](https://github.com/Max-Haswell/Immersive-Engineering/commit/1222e556af503df356861f76c460066cb84a69d0) | Предпочтение ингредиентов без контейнерных остатков |
| 151 | [2f670d39](https://github.com/Max-Haswell/Immersive-Engineering/commit/2f670d3968058cedc6b41232d60682f34dceb458) | Первый рецепт жидкого зелья и розлив |
| 152 | [a957bd9c](https://github.com/Max-Haswell/Immersive-Engineering/commit/a957bd9c19cc1367d7e446cf00aba1794393baff) | Основные рецепты зелий смесителя и розлив |
| 153 | [12dda6a6](https://github.com/Max-Haswell/Immersive-Engineering/commit/12dda6a6372d0e43ed853e92877f0b22457c4caf) | Продлённые и усиленные зелья смесителя |
| 154 | [ef428c60](https://github.com/Max-Haswell/Immersive-Engineering/commit/ef428c60d748fb202d18839c595407fdd6a5e570) | Превращения зелий приготовленным паучьим глазом |
| 155 | [ea441536](https://github.com/Max-Haswell/Immersive-Engineering/commit/ea441536e9ea7a1aaaf33ef0f427bc5b7df3a97b) | Названия и цвета жидких зелий, оттенки в GUI и NEI |
| 156 | [24cfb986](https://github.com/Max-Haswell/Immersive-Engineering/commit/24cfb9863d425d93121fe82fd1c636827b7317ac) | Взрывные варианты жидких зелий и розлив |
| 157 | [fb8ad7fd](https://github.com/Max-Haswell/Immersive-Engineering/commit/fb8ad7fd2c141c99a3300050228098625c911fc4) | Поиск рецептов смесителя по бутылкам зелий в NEI |
| 158 | [8907e621](https://github.com/Max-Haswell/Immersive-Engineering/commit/8907e6218208778569653a5d954a86c1eae1fb5b) | Исправление NEI разливочной машины для зелий |
| 159 | [4a700aec](https://github.com/Max-Haswell/Immersive-Engineering/commit/4a700aec6e9273aa55a784623224409ed9cba18c) | Защищённый перелив бутылки в смеситель |
| 160 | [9f8bed32](https://github.com/Max-Haswell/Immersive-Engineering/commit/9f8bed325a55c7f9fcf179463770fbc341d526f4) | Обновление регрессии блокировки обработки смесителя |
| 161 | [16b67c04](https://github.com/Max-Haswell/Immersive-Engineering/commit/16b67c04f053ab1126ade8ccbbd47bf13eb49915) | Обновление регрессии блокировки зарядки смесителя |
| 162 | [c45fc715](https://github.com/Max-Haswell/Immersive-Engineering/commit/c45fc7159d5c2fa67a018e95a3ac9c9af0038ac5) | Ручное наполнение бутылки из смесителя |
| 163 | [5ec0c733](https://github.com/Max-Haswell/Immersive-Engineering/commit/5ec0c733) | Привязка прогресса смесителя к снимкам ингредиентов |
| 164 | [23fe00d5](https://github.com/Max-Haswell/Immersive-Engineering/commit/23fe00d57f67c2ee206477fba75899b0d5bed814) | Защита состояния процесса смесителя от реэнтрантной замены |
| 165 | [b0216dae](https://github.com/Max-Haswell/Immersive-Engineering/commit/b0216dae) | Исправление сбоя профилировщика переработки при пустом Ore Dictionary |
| 166 | [ea588809](https://github.com/Max-Haswell/Immersive-Engineering/commit/ea58880928bb19a712dd759a431a1fd874b69e51) | Проверяемые переходы уже взрывных зелий |
| 167 | [760ca157](https://github.com/Max-Haswell/Immersive-Engineering/commit/760ca157) | Попытка добавить взрывное неловкое зелье; отменена в 0.8.51 как несоответствующая 1.7.10 |
| 168 | [24e7acd4](https://github.com/Max-Haswell/Immersive-Engineering/commit/24e7acd4) | Исправление рецептов зелий 1.7.10 и отмена ошибочного взрывного неловкого зелья |
| 169 | [9310ebf8](https://github.com/Max-Haswell/Immersive-Engineering/commit/9310ebf8) | Регрессионные проверки битовых метаданных зелий 1.7.10 |
| 170 | [ccb0cc0a](https://github.com/Max-Haswell/Immersive-Engineering/commit/ccb0cc0a) | Проверяемое превращение неловкого зелья в слабость |
| 171 | [c8ef95d2](https://github.com/Max-Haswell/Immersive-Engineering/commit/c8ef95d26adc486001894e65cb19f8ffc927b21c) | Промежуточные обычные и густые зелья 1.7.10 |
| 172 | [93d2943a](https://github.com/Max-Haswell/Immersive-Engineering/commit/93d2943a) | Замена усиления зелья на продление с проверкой эффекта |
| 173 | [64da5aa2](https://github.com/Max-Haswell/Immersive-Engineering/commit/64da5aa2) | Замена продления зелья на усиление с проверкой эффекта |
| 174 | [ade6a949](https://github.com/Max-Haswell/Immersive-Engineering/commit/ade6a949) | Устранение повторной регистрации улучшений зелий |
| 175 | [d6eead0f](https://github.com/Max-Haswell/Immersive-Engineering/commit/d6eead0f) | Подготовка планирования контейнерных остатков автоверстака |
| 176 | [a292cf01](https://github.com/Max-Haswell/Immersive-Engineering/commit/a292cf01) | Подготовка получения Forge-остатков автоверстака |
| 177 | [619ebdcc](https://github.com/Max-Haswell/Immersive-Engineering/commit/619ebdcc) | Подготовка проверки снимка состояния автоверстака |
| 178 | [84c25bd6](https://github.com/Max-Haswell/Immersive-Engineering/commit/84c25bd6) | Защита автоверстака от повторного входа |
| 179 | [3e7c67c1](https://github.com/Max-Haswell/Immersive-Engineering/commit/3e7c67c1) | Проверка снимка и рецепта автоверстака при обработке |
| 180 | [e1bf1953](https://github.com/Max-Haswell/Immersive-Engineering/commit/e1bf1953) | Ограниченный возврат контейнерных остатков автоверстака |
| 181 | [b2510ff1](https://github.com/Max-Haswell/Immersive-Engineering/commit/b2510ff1) | Внешнее извлечение входных предметов автоверстака |
| 182 | [f63a5c58](https://github.com/Max-Haswell/Immersive-Engineering/commit/f63a5c58) | Защита загрузки NBT автоверстака во время операций |
| 183 | [8fe7076d](https://github.com/Max-Haswell/Immersive-Engineering/commit/8fe7076d) | Защита GUI, инвентаря и выходного стака автоверстака |
| 184 | [54200c57](https://github.com/Max-Haswell/Immersive-Engineering/commit/54200c57) | Исправление тестовой заглушки GUI автоверстака |
| 185 | [4a619b9a](https://github.com/Max-Haswell/Immersive-Engineering/commit/4a619b9a) | Привязка прогресса автоверстака к описанию рецепта |
| 186 | [c4885f4b](https://github.com/Max-Haswell/Immersive-Engineering/commit/c4885f4b) | Уточнение теста сброса слишком крупного рецепта |
| 187 | [b7e4f54f](https://github.com/Max-Haswell/Immersive-Engineering/commit/b7e4f54f) | Защита полного тика и обработка сбоев выгрузки автоверстака |
| 188 | [2b235ec6](https://github.com/Max-Haswell/Immersive-Engineering/commit/2b235ec6) | Защита выбора и переключения рецептов автоверстака |
| 189 | [f2a4e399](https://github.com/Max-Haswell/Immersive-Engineering/commit/f2a4e399) | Выбор ингредиентов и проверка входов автоверстака и смесителя |
| 190 | [64e6b085](https://github.com/Max-Haswell/Immersive-Engineering/commit/64e6b085) | Предварительная анимация механизмов и чертежа автоверстака |
| 191 | [6cf4bba4](https://github.com/Max-Haswell/Immersive-Engineering/commit/6cf4bba4) | Предварительное отображение выбранного ингредиента автоверстака |
| 192 | [50b9b27d](https://github.com/Max-Haswell/Immersive-Engineering/commit/50b9b27d) | Восстановление визуального ингредиента автоверстака после проверки сохранённого процесса |
| 193 | [fedb120a](https://github.com/Max-Haswell/Immersive-Engineering/commit/fedb120a) | Правила почвы клоша и поддержка песка Ore Dictionary |
| 194 | [76092994](https://github.com/Max-Haswell/Immersive-Engineering/commit/76092994) | Проверка предметов и NBT клоша, восстановление состояния рендера |
| 195 | [d8814b81](https://github.com/Max-Haswell/Immersive-Engineering/commit/d8814b81) | Предварительная визуализация роста, частиц и почвы клоша |
| 196 | [2dddf6e5](https://github.com/Max-Haswell/Immersive-Engineering/commit/2dddf6e5) | Актуализация проверки рендера почвы клоша |
| 197 | [b8b2053e](https://github.com/Max-Haswell/Immersive-Engineering/commit/b8b2053e) | Защита операций клоша и ограничение семян и почвы в GUI |
| 198 | [120bf4db](https://github.com/Max-Haswell/Immersive-Engineering/commit/120bf4db) | Привязка роста клоша к снимку культуры, урожая и инвентаря |
| 199 | [8ba03861](https://github.com/Max-Haswell/Immersive-Engineering/commit/8ba03861) | Пассивный выход урожая средней части клоша |
| 200 | [e88ed29a](https://github.com/Max-Haswell/Immersive-Engineering/commit/e88ed29a) | Актуализация проверки выходных слотов клоша |
| 201 | [6d38d1d9](https://github.com/Max-Haswell/Immersive-Engineering/commit/6d38d1d9) | Интеграционные проверки клоша на заглушках мира |
| 202 | [e15972b3](https://github.com/Max-Haswell/Immersive-Engineering/commit/e15972b3) | Проверки полного цикла клоша и сбоев стороннего приёмника |
| 203 | [a92be2b1](https://github.com/Max-Haswell/Immersive-Engineering/commit/a92be2b1) | Настраиваемая продолжительность порции клоша и синхронизация GUI |
| 204 | [78279c54](https://github.com/Max-Haswell/Immersive-Engineering/commit/78279c54) | Настраиваемая скорость роста клоша и её визуальная синхронизация |
| 205 | [59fd6214](https://github.com/Max-Haswell/Immersive-Engineering/commit/59fd6214) | Базовые множители жидких и твёрдых удобрений клоша |
| 206 | [1877967a](https://github.com/Max-Haswell/Immersive-Engineering/commit/1877967a) | Возврат контейнеров удобрений и совместное планирование урожая клоша |
| 207 | [89510fa6](https://github.com/Max-Haswell/Immersive-Engineering/commit/89510fa6) | Обновление проверки планирования выхода клоша |
| 208 | [326cb093](https://github.com/Max-Haswell/Immersive-Engineering/commit/326cb093) | Извлечение урожая клоша через запись уменьшенного стака в прокси-выход |
| 209 | [054868bb](https://github.com/Max-Haswell/Immersive-Engineering/commit/054868bb) | Поиск применения удобрений клоша в NEI и текстура влажной пашни |
| 210 | [2bf9c119](https://github.com/Max-Haswell/Immersive-Engineering/commit/2bf9c119) | Индивидуальные параметры роста пользовательских культур, MineTweaker и NEI |
| 211 | [01768ead](https://github.com/Max-Haswell/Immersive-Engineering/commit/01768ead) | Составные пользовательские растения клоша через API и MineTweaker |
| 212 | [711896b9](https://github.com/Max-Haswell/Immersive-Engineering/commit/711896b9) | Поиск wildcard-культур клоша по творческим подвидам в NEI |
| 213 | [c7f611ad](https://github.com/Max-Haswell/Immersive-Engineering/commit/c7f611ad) | Оптимизация поиска NEI и проверка метаданных выхода клоша |
| 214 | [f4faded7](https://github.com/Max-Haswell/Immersive-Engineering/commit/f4faded7) | Поиск применения культур клоша по wildcard-запросу NEI |
| 215 | [356158b5](https://github.com/Max-Haswell/Immersive-Engineering/commit/356158b5) | Почвы Ore Dictionary для дополнительных культур клоша, MineTweaker и NEI |
| 216 | [3f774880](https://github.com/Max-Haswell/Immersive-Engineering/commit/3f774880) | Твёрдые удобрения клоша из Ore Dictionary |
| 217 | [2a0a31a9](https://github.com/Max-Haswell/Immersive-Engineering/commit/2a0a31a9) | Полевые культуры HarvestCraft 1.7.10 для клоша |
| 218 | [680b3d25](https://github.com/Max-Haswell/Immersive-Engineering/commit/680b3d25) | Особые почвы культур HarvestCraft и проверка цикла клоша |
| 219 | [34c904ab](https://github.com/Max-Haswell/Immersive-Engineering/commit/34c904ab) | Культуры и удобрение Actually Additions 1.7.10 для клоша |
| 220 | [9b8e7d42](https://github.com/Max-Haswell/Immersive-Engineering/commit/9b8e7d42) | Поиск жидкостей клоша и зарегистрированных контейнеров в NEI |
| 221 | [70144434](https://github.com/Max-Haswell/Immersive-Engineering/commit/70144434) | Дополнение заглушки NEI для поиска жидкостей |
| 222 | [26c3eaef](https://github.com/Max-Haswell/Immersive-Engineering/commit/26c3eaef) | Жидкости клоша в динамических контейнерах и подсказка множителя NEI |
| 223 | [dbdfc6af](https://github.com/Max-Haswell/Immersive-Engineering/commit/dbdfc6af) | Медленные культуры клоша с дробным прогрессом и поддержкой API, MineTweaker и NEI |
| 224 | [6daad264](https://github.com/Max-Haswell/Immersive-Engineering/commit/6daad264) | Повторная проверка удобрений и настроек клоша после сторонних callback |
| 225 | [740f546d](https://github.com/Max-Haswell/Immersive-Engineering/commit/740f546d) | Опциональные базовые культуры Magical Crops 4 beta в садовом клоше |
| 226 | [a7e8bd89](https://github.com/Max-Haswell/Immersive-Engineering/commit/a7e8bd89) | Уточнение ограничений примеров клоша в NEI |
| 227 | [d5721186](https://github.com/Max-Haswell/Immersive-Engineering/commit/d5721186) | Условные культуры совместимости Magical Crops в клоше |
| 228 | [c6413ce9](https://github.com/Max-Haswell/Immersive-Engineering/commit/c6413ce9) | Визуализация использованных слотов автоверстака |
| 229 | [92320a7c](https://github.com/Max-Haswell/Immersive-Engineering/commit/92320a7c) | Исправление регрессионного теста автоверстака |
| 230 | [37b27ca2](https://github.com/Max-Haswell/Immersive-Engineering/commit/37b27ca2) | Проверки ограниченных сетевых визуальных данных автоверстака |
| 231 | [aba83a20](https://github.com/Max-Haswell/Immersive-Engineering/commit/aba83a20) | Настройка дальности турели и защита операций турели и Tesla |
| 232 | [17433324](https://github.com/Max-Haswell/Immersive-Engineering/commit/17433324) | Защита смены владельца катушки и турели во время операции |
| 233 | [b936fda7](https://github.com/Max-Haswell/Immersive-Engineering/commit/b936fda7) | NEI: чертежи автоверстака и поиск по динамическим жидкостным контейнерам |
| 234 | [24d032f8](https://github.com/Max-Haswell/Immersive-Engineering/commit/24d032f8) | Переключаемая инверсия сигнала оружейного прототипа |
| 235 | [8eab4b77](https://github.com/Max-Haswell/Immersive-Engineering/commit/8eab4b77) | Ender Lily для клоша и отключаемый эффект удобрений |
| 236 | [5ce067a](https://github.com/Max-Haswell/Immersive-Engineering/commit/5ce067a) | Посадка продуктами и водные культуры HarvestCraft, обратимое удаление рецептов клоша |
| 237 | [685dd97](https://github.com/Max-Haswell/Immersive-Engineering/commit/685dd97) | Обратимое удаление дополнительных удобрений клоша в MineTweaker |
| 238 | [501f492](https://github.com/Max-Haswell/Immersive-Engineering/commit/501f492) | Настройка полярности редстоуна клоша, смесителя и автоверстака |

</details>
