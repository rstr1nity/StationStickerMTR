package com.tr1nity.stationsticker.client;

import com.tr1nity.stationsticker.block.LineSchemeBlock;
import com.tr1nity.stationsticker.block.entity.LineSchemeEntity;
// Убедитесь, что импортируете ваш класс кэша
// import com.tr1nity.stationsticker.client.SPBDynamicTextureCache;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.core.data.Platform;
import org.mtr.render.MainRenderer;
import org.mtr.render.QueuedRenderLayer;
import org.mtr.render.StoredMatrixTransformations;
import org.mtr.client.IDrawing;
import com.mojang.math.Axis;



public class LineSchemeRenderer implements BlockEntityRenderer<LineSchemeEntity> {

    private static final float SCHEME_WIDTH = 4.0f;
    private static final float SCHEME_HEIGHT = 1.5f;
    private static final float SCHEME_Z_OFFSET = 0.005f;

    public LineSchemeRenderer(BlockEntityRendererProvider.Context context) {
    }

    private float getRotationAngle(Direction facing) {
        return switch (facing) {
            case NORTH -> 0;
            case EAST -> -90;
            case SOUTH -> 180;
            case WEST -> 90;
            default -> 0;
        };
    }


    @Override
    public void render(LineSchemeEntity entity, float partialTick,
                       com.mojang.blaze3d.vertex.PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {

        Level level = entity.getLevel();
        if (level == null) return;

        BlockPos pos = entity.getBlockPos();
        BlockState state = entity.getBlockState();

        Direction facing = state.getValue(LineSchemeBlock.FACING);

        Platform platform = PlatformLocator.findPlatformAt(pos);
        if (platform == null) return;

        long platformId = platform.getId();

        int arrowDir = state.getValue(LineSchemeBlock.ARROW_DIRECTION);
        boolean flip = (arrowDir == 2);
        var texture = SPBDynamicTextureCache.instance.getRouteMap(platformId, false, flip, SCHEME_WIDTH / SCHEME_HEIGHT, false);
        if (texture == null) return;

        StoredMatrixTransformations transformations = new StoredMatrixTransformations(
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5
        );
        transformations.add(graphicsHolder -> {
            graphicsHolder.mulPose(Axis.ZP.rotationDegrees(180));
            graphicsHolder.mulPose(Axis.YP.rotationDegrees(-getRotationAngle(facing)));
            graphicsHolder.translate(0, 0, 0.5 - 0.081f);
        });

        MainRenderer.scheduleRender(texture.identifier, false, QueuedRenderLayer.EXTERIOR,
                (graphicsHolder, vertexConsumer, offset) -> {
                    transformations.transform(graphicsHolder, offset);
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer,
                            -SCHEME_WIDTH / 2, -SCHEME_HEIGHT / 2,
                            SCHEME_WIDTH, SCHEME_HEIGHT,
                            0, 0, 1, 1,
                            facing,
                            0xFFFFFFFF,
                            packedLight);

                    graphicsHolder.popPose();
                }
        );

        // --- ОТРИСОВКА ПОЛНОЦЕННОГО 3D-КОРПУСА ---
        MainRenderer.scheduleRender(ResourceLocation.fromNamespaceAndPath("mtr", "textures/block/white.png"), false, QueuedRenderLayer.EXTERIOR,
                (graphicsHolder, vertexConsumer, offset) -> {
                    StoredMatrixTransformations frameTransformations = new StoredMatrixTransformations(
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5
                    );
                    frameTransformations.add(gh -> {
                        gh.mulPose(Axis.ZP.rotationDegrees(180));
                        gh.mulPose(Axis.YP.rotationDegrees(-getRotationAngle(facing)));
                        gh.translate(0, 0, 0.5); // Прижимаем корпус к стене
                    });
                    frameTransformations.transform(graphicsHolder, offset);

                    float W = SCHEME_WIDTH;
                    float H = SCHEME_HEIGHT;
                    float border = 0.05f;      // Толщина рамки (спереди)
                    float totalDepth = 0.1f;   // Насколько весь стенд выпирает от стены
                    float screenDepth = 0.08f; // Глубина, на которой лежит экран (он утоплен)

                    int frameColor = 0xFF505050; // Серый цвет корпуса
                    int backColor = 0xFF101010;  // Черный фон-подложка под экраном

                    // 1. Черный фон для экрана
                    graphicsHolder.pushPose();
                    graphicsHolder.translate(0, 0, -screenDepth);
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2, -H/2, W, H, 0, 0, 1, 1, Direction.UP, backColor, packedLight);
                    graphicsHolder.popPose();

                    // 2. Передние рамки (выступают вперед)
                    graphicsHolder.pushPose();
                    graphicsHolder.translate(0, 0, -totalDepth);
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2, -H/2, border, H, 0, 0, 1, 1, Direction.UP, frameColor, packedLight); // Левая
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, W/2 - border, -H/2, border, H, 0, 0, 1, 1, Direction.UP, frameColor, packedLight); // Правая
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2 + border, -H/2, W - border*2, border, 0, 0, 1, 1, Direction.UP, frameColor, packedLight); // Верхняя
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2 + border, H/2 - border, W - border*2, border, 0, 0, 1, 1, Direction.UP, frameColor, packedLight); // Нижняя
                    graphicsHolder.popPose();

                    // 3. Внешние боковые стенки (придают объем сбоку, сверху и снизу)
                    // Левая стенка
                    graphicsHolder.pushPose();
                    graphicsHolder.translate(-W/2, 0, 0);
                    graphicsHolder.mulPose(Axis.YP.rotationDegrees(90));
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, 0, -H/2, totalDepth, H, 0, 0, 1, 1, Direction.UP, frameColor, packedLight);
                    graphicsHolder.popPose();

                    // Правая стенка
                    graphicsHolder.pushPose();
                    graphicsHolder.translate(W/2, 0, 0);
                    graphicsHolder.mulPose(Axis.YP.rotationDegrees(-90));
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -totalDepth, -H/2, totalDepth, H, 0, 0, 1, 1, Direction.UP, frameColor, packedLight);
                    graphicsHolder.popPose();

                    // Верхняя стенка
                    graphicsHolder.pushPose();
                    graphicsHolder.translate(0, -H/2, 0);
                    graphicsHolder.mulPose(Axis.XP.rotationDegrees(-90));
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2, 0, W, totalDepth, 0, 0, 1, 1, Direction.UP, frameColor, packedLight);
                    graphicsHolder.popPose();

                    // Нижняя стенка
                    graphicsHolder.pushPose();
                    graphicsHolder.translate(0, H/2, 0);
                    graphicsHolder.mulPose(Axis.XP.rotationDegrees(90));
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2, -totalDepth, W, totalDepth, 0, 0, 1, 1, Direction.UP, frameColor, packedLight);
                    graphicsHolder.popPose();


                    graphicsHolder.pushPose();
                    // Поворачиваем ее на 180 градусов, чтобы она "смотрела" назад
                    graphicsHolder.mulPose(Axis.YP.rotationDegrees(180));
                    // Рисуем плоскость, которая закрывает всю заднюю часть стенда
                    // frameColor или backColor - на ваш выбор
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer, -W/2, -H/2, W, H, 0, 0, 1, 1, Direction.UP, frameColor, packedLight);
                    graphicsHolder.popPose();

                    graphicsHolder.popPose();
                }
        );

        // --- ОТРИСОВКА ПАСХАЛКИ (На задней стенке) ---
        // Укажите ваш MOD_ID и путь к картинке
        ResourceLocation easterEggTexture = ResourceLocation.fromNamespaceAndPath("stationsticker", "textures/block/sticker.png");

        MainRenderer.scheduleRender(easterEggTexture, false, QueuedRenderLayer.EXTERIOR,
                (graphicsHolder, vertexConsumer, offset) -> {
                    StoredMatrixTransformations eggTransformations = new StoredMatrixTransformations(
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5
                    );
                    eggTransformations.add(gh -> {
                        gh.mulPose(Axis.ZP.rotationDegrees(180));
                        gh.mulPose(Axis.YP.rotationDegrees(-getRotationAngle(facing)));
                        gh.translate(0, 0, 0.5); // Идем к задней стенке корпуса
                        gh.mulPose(Axis.YP.rotationDegrees(180));  // Разворачиваемся, чтобы смотреть назад
                        gh.translate(0, 0, -0.001f); // Выдвигаем на 1 миллиметр, чтобы не мерцало с серой стеной
                    });

                    eggTransformations.transform(graphicsHolder, offset);

                    // Размеры вашей картинки (1.0f = 1 блок)
                    float eggWidth = 1.0f;
                    float eggHeight = 1.0f;

                    // Позиция картинки на задней стенке.
                    // 0 и 0 - это ровно по центру таблички.
                    // Меняйте эти числа, чтобы сдвинуть картинку (например, offsetX = 1.0f сдвинет вправо)
                    float offsetX = 0.0f;
                    float offsetY = 0.0f;

                    // Отрисовка (используем ARGB_WHITE, чтобы картинка сохранила свои оригинальные цвета)
                    int whiteColor = 0xFFFFFFFF;
                    IDrawing.drawTexture(graphicsHolder, vertexConsumer,
                            -eggWidth / 2 + offsetX, -eggHeight / 2 + offsetY,
                            eggWidth, eggHeight,
                            0, 0, 1, 1,
                            Direction.UP, whiteColor, packedLight);

                    graphicsHolder.popPose();
                }
        );


    }

    @Override
    public boolean shouldRenderOffScreen(LineSchemeEntity entity) {
        return true;
    }
}
