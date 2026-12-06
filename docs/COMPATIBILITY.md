# Совместимость и проверки

Проверка 2026-12-06. На Modrinth и CurseForge опубликованы восемь сборок 2.1.1. Два новых порта и оптимизации ниже пока являются локальными изменениями следующего выпуска: релизные файлы не подготовлены к публикации.

| Minecraft | Fabric | Forge / NeoForge |
| --- | --- | --- |
| 1.19.2 | Есть, оптимизации собраны | Forge: есть, оптимизации собраны |
| 1.19.4 | Есть, оптимизации собраны | Forge: есть, оптимизации собраны |
| 1.20.1 | Есть, оптимизации собраны | Forge: есть, оптимизации собраны |
| 1.20.4 | Есть, оптимизации собраны | Новый Forge-порт: автопроверки PASS, пользователь подтвердил в игре 2026-12-06 |
| 1.21.1 | Есть, оптимизации собраны | Новый NeoForge-порт: build, меню, сервер и кеш PASS |

У MTR 1.21.1 есть Fabric и NeoForge; сборки Forge для этой версии MTR нет. Не подменять NeoForge меткой Forge. Для каждой пары Minecraft/загрузчик используется отдельный JAR. Оптимизации вертикальных диаграмм, схем и поиска платформ включены в общие исходники соответствующих веток.

## Сборка новых портов

- Forge 1.20.4: из основной ветки выполнить `./fabric/gradlew -p forge-1.20.4 build`, Java 17, Forge 49.2.13, MTR FORGE-4.0.5+1.20.4. Запуск — `Forge-1.20.4.cmd`.
- NeoForge 1.21.1: из ветки 1.21.1 выполнить `./fabric/gradlew -p neoforge build`, Java 21, NeoForge 21.1.209, MTR NEOFORGE-4.1.0-beta.2+1.21.1. Запуск — `NeoForge-1.21.1.cmd`.
- Оба новых порта генерируют loader-specific исходники из общей папки `src/main/java`. Править файлы в `build/generated` не нужно.

## Проверки

У всех восьми прежних целей прошли сборки после оптимизации. В Forge 1.19.2/1.19.4/1.20.1 также прошли проверки изображений и согласованности маршрутов. Клиентский тест кеша проверяет 32 одинаковых стенда, девять разных диаграмм, стабильность GPU-текстур и очистку неиспользуемой памяти.

Для новых портов доступны `runClient -PsmokeClient=true`, `runClient -PdiagramSmoke=true`, `runServer -Psmoke=true`. Smoke использует отдельные игровые папки, не затрагивая проверочные миры пользователя. Успех подтверждается строками PASS в логах, а не только exit code Gradle. Это не заменяет проверку всех игровых и многопользовательских сценариев.

## Ограничения версий

Для 1.19.3 и 1.20.2/3/5/6 нет соответствующих официальных сборок MTR 4 для наших целей. Старые широкие отметки совместимости на площадке не являются основанием для новых портов.

Подтверждённые API-переходы: 1.19.3 — реестры, вкладки, JOML; 1.19.4 — Font.DisplayMode и биомы; 1.20.4 — Screen.renderBackground, mouseScrolled, BaseEntityBlock.codec, playerWillDestroy и NBT; 1.21 — typed payload/StreamCodec, registry-aware NBT, vertex API, ResourceLocation factories и пути datapack. MTR 4.1 удаляет org.mtr.mod и org.mtr.mapping.holder.

Источники: https://api.modrinth.com/v2/project/minecraft-transit-railway/version ; https://www.curseforge.com/minecraft/mc-mods/station-sticker/files/all ; https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml ; исходные JAR Forge 49.2.13 и NeoForge 21.1.209.
