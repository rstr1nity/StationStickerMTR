# Порты Fabric и NeoForge 1.21.1

Ветка `feature/1.21.1-fabric`, Minecraft 1.21.1, Java 21, Fabric Loader 0.19.5, Fabric API 0.116.7, MTR 4.1.0-beta.2. Нужен именно MTR Fabric для той же версии Minecraft. Это отдельный JAR; файлы 1.19.x/1.20.x сюда не устанавливать.

Сборка: из папки `fabric` выполнить `./gradlew build`. Обычный запуск: `Fabric-1.21.1.cmd`. На этой машине официальный Temurin21 установлен локально в игнорируемой `.tools`, launcher выбирает его; на другом компьютере задайте JAVA_HOME на JDK21.

Loom1.16.3 и Gradle9.5.1 требуются новой сборке MTR. Корневой ForgeGradle скрипт унаследован от1.20.1 и не является сборкой этого порта; CI собирает Fabric и NeoForge. Для1.21.1 MTR опубликован наFabric/NeoForge, а неForge; NeoForge-порт выпуска 2.1.2 описан ниже.

## Что перенесено

Нативные API Minecraft/MTR вместо удалённых org.mtr.mapping.holder и org.mtr.mod, typed CustomPayload и StreamCodec, registry-aware NBT, взаимодействия предметом, codec блоков, новый vertex API, ResourceLocation factories и datapack-пути recipe/loot_table/tags/item. Логика маршрутов и внешний вид сохранены.

## Проверки

`./gradlew build`, `./gradlew runClient -PsmokeClient=true`, `./gradlew runServer -Psmoke=true`. Критерий — строки PASS в логах, а не только exit code Gradle: игровой сервер может завершиться после ошибки с успешным Gradle.

Проверяются меню, рендереры, текстура, шрифты, рецепты, NBT и действия составных блоков. Ручная проверка в MTR-мире остаётся отдельной от автоматических smoke. Для неё подготовлена независимая копия мира с Заводом и Автово; оригинал1.20.1 не изменяется. Не переносить конвертированный мир обратно в старую версию.

Версия MTR4.1 beta; стабильность всех игровых сценариев не гарантируется одним успешным запуском.

Hot swap: `Fabric-1.21.1-hot-swap.cmd`, отдельный порт5011. Структурные изменения классов требуют полного перезапуска. Новый JDI запуск пока не проходил отдельный self-test.

### Библиотеки MTR в dev-запуске

Loom не подключил вложенные Elementa/Kotlin/UniversalCraft из MTR автоматически. Это вызвало NoClassDefFoundError UGraphics и сброс ресурспаков, хотя прежний smoke завершился PASS. Теперь dev-runtime явно получает все библиотеки из fabric.mod.json выбранного MTR (версии не дублируются). Они не упаковываются в Station Sticker: обычный загрузчик получает их из MTR. Повторная проверка: build+clientSmoke SUCCESS, NoClassDefFoundError и сброса паков в логе нет.

## NeoForge: порт выпуска 2.1.2 (2026-12-06)

Проект `neoforge` генерирует общие исходники этой ветки с адаптерами DeferredRegister/DeferredHolder, payload-сети и клиентских событий. Java 21, NeoForge 21.1.209, MTR NEOFORGE-4.1.0-beta.2+1.21.1. На этапе разработки версия аддона общая с Fabric; порт включён в выпуск 2.1.2.

Сборка: `./fabric/gradlew -p neoforge build`. Запуск: `NeoForge-1.21.1.cmd`; он использует локальную Java21 из .tools, если она есть, иначе JAVA_HOME. Hot swap для нового порта не заявляется; требуется полный перезапуск.

Проверки: `./fabric/gradlew -p neoforge runClient -PsmokeClient=true`, `runClient -PdiagramSmoke=true`, `runServer -Psmoke=true`. Отдельные папки run-smoke-client/run-diagram-smoke/run-smoke-server. Меню, восемь рендереров, рецепты, NBT, vanilla packet codecs и разрушение частей прошли PASS. Проверка кеша (32 общих стенда, девять разных схем, перезагрузка и очистка памяти) также PASS; смотреть строки PASS в build/smoke-*.log. Старые игровые миры не меняются.

В META-INF/neoforge.mods.toml объявлены обязательные зависимости NeoForge/Minecraft/MTR; теги рецептов используют общие stationsticker aliases. Пакеты сохраняют v8 ID, формат данных, проверки расстояния и права редактирования, исполняются на основном потоке. Межзагрузочная совместимость клиента и сервера не заявляется.

Исправление отсечения NeoForge (2026-12-06): IBlockEntityRendererExtension.getRenderBoundingBox вызывается на рендерере, а не на block entity. Адаптер добавляет этот метод пяти базовым рендерерам, покрывая восемь типов блоков. DisplayRenderBounds задаёт конечные границы геометрии, в том числе ширину/поворот/опускание широких экранов. Клиентский тест NEOFORGE CULLING PASS проверяет верх стенда при невидимой основной клетке и конечные границы всех восьми типов. Нужен полный перезапуск клиента.
