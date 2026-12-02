# Совместимость по API, а не только по метаданным

Аудит 2026-12-02. Пользователь подтвердил открытие исправленных меню на 1.20.4.

## Проверенные сборочные цели

- Fabric 1.20.1: Java 17, MTR 4.0.5. Отдельный JAR.
- Fabric 1.20.4: Java 17, MTR 4.0.5. `fabric/gradlew build "-PtargetMinecraft=1.20.4"` (из папки fabric без префикса fabric/). JAR в `fabric/build-1.20.4/libs/`.
- Forge 1.20.1: отдельная исходная сборка. Проверки Fabric не означают проверки Forge 1.20.4.
- Fabric 1.21.1: отдельная ветка `feature/1.21.1-fabric`, Java 21, MTR 4.1.0-beta.2. Пока в разработке.
- 1.19.2 и 1.19.4 требуют отдельных адаптаций. Непрерывный диапазон 1.19.2–1.19.4 нельзя объявлять: для 1.19.3 нет MTR 4.

Для 1.20.2/3/5/6 в официальном списке MTR нет соответствующих сборок MTR 4.0.5. Не назначать эти версии опубликованным файлам только потому, что загрузчик допускает запуск.

## Выявленные изменения

- 1.19.3: реестры, творческие вкладки, JOML, Button builder.
- 1.19.4: Font.DisplayMode и биомы.
- 1.20.4 относительно 1.20.1: Screen.renderBackground, mouseScrolled (4 double), FriendlyByteBuf.writeNbt(Tag), playerWillDestroy с результатом BlockState, getCloneItemStack(LevelReader), BaseEntityBlock.codec. Отдельная цель 1.20.4 адаптирует эти вызовы при сборке.
- 1.20.5: Java 21, typed CustomPayload и registry-aware NBT.
- 1.21: новый vertex API, ResourceLocation factories, singular data paths.
- MTR 4.1: удалены org.mtr.mod и org.mtr.mapping.holder; требуется нативная интеграция.

## Проверки действий

На Fabric 1.20.1 и 1.20.4 прошли build, клиентский и серверный smoke: отрисовка пяти меню, вызов прокрутки через Screen API, сериализация пакета и настроек block entity, разрушение частей четырёх типов блоков, восемь рецептов и рендереров. Эти проверки не заменяют полноценный игровой и многопользовательский прогон.

Источники: https://fabricmc.net/2022/11/24/1193.html ; https://fabricmc.net/2023/03/01/1194.html ; https://fabricmc.net/2024/04/19/1205.html ; https://fabricmc.net/2024/05/31/121.html ; https://api.modrinth.com/v2/project/minecraft-transit-railway/version . Сигнатуры дополнительно проверены javap по реальным JAR Minecraft.
