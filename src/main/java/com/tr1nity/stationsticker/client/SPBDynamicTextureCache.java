package com.tr1nity.stationsticker.client;

import org.mtr.core.data.Platform;
import org.mtr.core.data.SimplifiedRoute;
import org.mtr.core.data.SimplifiedRoutePlatform;
import org.mtr.core.servlet.MessageQueue;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.Object2LongArrayMap;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.mtr.MTR;
import org.mtr.client.MinecraftClientData; // <-- ДОБАВЛЕН ИМПОРТ
import org.mtr.config.Config;
import org.mtr.render.MainRenderer;
import org.mtr.render.MoreRenderLayers;
import org.mtr.data.IGui;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class SPBDynamicTextureCache implements IGui {

    private final Object2ObjectLinkedOpenHashMap<String, DynamicResource> dynamicResources = new Object2ObjectLinkedOpenHashMap<>();
    private final ObjectOpenHashSet<String> generatingResources = new ObjectOpenHashSet<>();
    private final MessageQueue<Runnable> resourceRegistryQueue = new MessageQueue<>();
    private final Object2LongArrayMap<ResourceLocation> deletedResources = new Object2LongArrayMap<>();

    private record Version(long hash, long checked) {}
    private final java.util.Map<Long, Version> routeVersions = new java.util.HashMap<>();

    public static SPBDynamicTextureCache instance = new SPBDynamicTextureCache();

    private static final int COOLDOWN_TIME = 10000;
    private static final ResourceLocation DEFAULT_BLACK_RESOURCE = ResourceLocation.fromNamespaceAndPath(MTR.MOD_ID, "textures/block/black.png");
    private static final ResourceLocation DEFAULT_WHITE_RESOURCE = ResourceLocation.fromNamespaceAndPath(MTR.MOD_ID, "textures/block/white.png");
    private static final ResourceLocation DEFAULT_TRANSPARENT_RESOURCE = ResourceLocation.fromNamespaceAndPath(MTR.MOD_ID, "textures/block/transparent.png");
    private static final int MAX_IMAGE_SIZE = 2048;

    public void reload() {
        refresh();
    }

    public void refresh() {
        routeVersions.clear();
        MTR.LOGGER.debug("Refreshing dynamic resources; {} textures in memory; {} textures queued to be destroyed", dynamicResources.size(), deletedResources.size());
        dynamicResources.values().forEach(dynamicResource -> dynamicResource.needsRefresh = true);
        generatingResources.clear();
    }

    public void tick() {
        NetworkMapCache.tick();
        resourceRegistryQueue.process(Runnable::run);
        final ObjectArrayList<String> keysToRemove = new ObjectArrayList<>();
        final long currentTimeMillis = System.currentTimeMillis();
        routeVersions.values().removeIf(v -> currentTimeMillis - v.checked() > COOLDOWN_TIME);
        dynamicResources.forEach((checkKey, checkDynamicResource) -> {
            if (checkDynamicResource.expiryTime < currentTimeMillis) {
                checkDynamicResource.remove();
                deletedResources.put(checkDynamicResource.identifier, currentTimeMillis + COOLDOWN_TIME);
                keysToRemove.add(checkKey);
            }
        });
        keysToRemove.forEach(dynamicResources::remove);

        final ObjectArrayList<ResourceLocation> deletedResourcesToRemove = new ObjectArrayList<>();
        deletedResources.forEach((identifier, expiryTime) -> {
            if (expiryTime < currentTimeMillis) {
                Minecraft.getInstance().getTextureManager().release(identifier);
                deletedResourcesToRemove.add(identifier);
            }
        });
        deletedResourcesToRemove.forEach(deletedResources::removeLong);
    }

    // ================== ИЗМЕНЕНИЯ ЗДЕСЬ ==================

    public DynamicResource getRouteMap(long platformId, boolean vertical, boolean flip, float aspectRatio, boolean transparentWhite) {

        // --- ЭТА СТРОКА РЕШАЕТ ПРОБЛЕМУ ---
        // Отправляем фейковый запрос в оригинальный кэш MTR.
        // Это заставляет MTR загрузить свои шрифты ДО того, как наш SPBRouteMapGenerator попытается ими воспользоваться.
        org.mtr.client.DynamicTextureCache.instance.getPixelatedText("", 0, 10, 1, false);

        // 1. Генерируем "версию" данных
        final long dataVersion = generateDataVersion(platformId);

        // 2. Включаем эту версию в ключ
        String key = String.format("spb_route_map_v3_%s_%s_%s_%s_%s_%s", platformId, dataVersion, vertical, flip, aspectRatio, transparentWhite) + ":" + Config.getClient().getDynamicTextureResolution() + ":" + net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected();

        // 3. Вызываем ваш генератор
        return getResource(key, () -> SPBRouteMapGenerator.generateRouteMap(platformId, vertical, flip, aspectRatio, transparentWhite),
                transparentWhite ? DefaultRenderingColor.TRANSPARENT : DefaultRenderingColor.WHITE);
    }


    /**
     * Создает уникальный хэш (версию) для всех данных, которые влияют на вид схемы.
     * Если этот хэш изменится, значит, схему нужно перерисовать.
     */
    private long generateDataVersion(long platformId) {
        long now = System.currentTimeMillis();
        var previous = routeVersions.get(platformId);
        if (previous != null && now - previous.checked() < 1000) return previous.hash();
        long hash=0xcbf29ce484222325L;for(char c:NavigationRoutes.signature(platformId).toCharArray()){hash^=c;hash*=0x100000001b3L;}
        routeVersions.put(platformId, new Version(hash, now));
        return hash;
    }
    // ================== КОНЕЦ ИЗМЕНЕНИЙ ==================

    private DynamicResource getResource(String key, Supplier<NativeImage> supplier, DefaultRenderingColor defaultRenderingColor) {
        resourceRegistryQueue.process(Runnable::run);
        final DynamicResource dynamicResource = dynamicResources.get(key);

        // Эта проверка теперь будет работать правильно, потому что `key` уже содержит версию данных
        if (dynamicResource != null && !dynamicResource.needsRefresh) {
            dynamicResource.expiryTime = System.currentTimeMillis() + COOLDOWN_TIME;
            return dynamicResource;
        }

        if (generatingResources.contains(key)) {
            return defaultRenderingColor.dynamicResource;
        }

        // До постановки задачи: генератор в рабочем потоке читает scale и размеры линий
        SPBRouteMapGenerator.setConstants();
        MainRenderer.WORKER_THREAD.scheduleDynamicTextures(() -> {
            final NativeImage nativeImage = supplier.get();

            resourceRegistryQueue.put(() -> {
                final DynamicResource staticTextureProviderOld = dynamicResources.get(key);
                if (staticTextureProviderOld != null) {
                    staticTextureProviderOld.remove();
                    deletedResources.put(staticTextureProviderOld.identifier, System.currentTimeMillis() + COOLDOWN_TIME);
                }

                final DynamicResource dynamicResourceNew;
                if (nativeImage != null) {
                    final NativeImage newNativeImage;
                    final int newMaxImageSize = MAX_IMAGE_SIZE * (int) Math.pow(2, Config.getClient().getDynamicTextureResolution());
                    if (nativeImage.getWidth() > newMaxImageSize || nativeImage.getHeight() > newMaxImageSize) {
                        newNativeImage = new NativeImage(NativeImage.Format.RGBA, Math.min(newMaxImageSize, nativeImage.getWidth()), Math.min(newMaxImageSize, nativeImage.getHeight()), false);
                        for (int x = 0; x < Math.min(newMaxImageSize, nativeImage.getWidth()); x++) {
                            for (int y = 0; y < Math.min(newMaxImageSize, nativeImage.getHeight()); y++) {
                                newNativeImage.setPixelRGBA(x, y, nativeImage.getPixelRGBA(x, y));
                            }
                        }
                    } else {
                        newNativeImage = nativeImage;
                    }

                    final DynamicTexture nativeImageBackedTexture = new DynamicTexture(newNativeImage);
                    final ResourceLocation identifier = ResourceLocation.fromNamespaceAndPath("stationsticker", "spb_id_" + MTR.randomString());
                    Minecraft.getInstance().getTextureManager().register(identifier, nativeImageBackedTexture);
                    dynamicResourceNew = new DynamicResource(identifier, nativeImageBackedTexture);
                    dynamicResources.put(key, dynamicResourceNew);
                }

                generatingResources.remove(key);
            });
        });
        generatingResources.add(key);

        if (dynamicResource == null) {
            return defaultRenderingColor.dynamicResource;
        } else {
            dynamicResource.expiryTime = System.currentTimeMillis() + COOLDOWN_TIME;
            dynamicResource.needsRefresh = false;
            return dynamicResource;
        }
    }

    public static class DynamicResource {
        private long expiryTime;
        private boolean needsRefresh;
        public final int width;
        public final int height;
        public final ResourceLocation identifier;

        private DynamicResource(ResourceLocation identifier, @Nullable DynamicTexture nativeImageBackedTexture) {
            this.identifier = identifier;
            if (nativeImageBackedTexture != null) {
                final NativeImage nativeImage = nativeImageBackedTexture.getPixels();
                if (nativeImage != null) {
                    width = nativeImage.getWidth();
                    height = nativeImage.getHeight();
                } else {
                    width = 16;
                    height = 16;
                }
            } else {
                width = 16;
                height = 16;
            }
        }

        private void remove() {
            MainRenderer.cancelRender(identifier);
            MoreRenderLayers.removeFromCache(identifier);
        }
    }

    private enum DefaultRenderingColor {
        BLACK(DEFAULT_BLACK_RESOURCE),
        WHITE(DEFAULT_WHITE_RESOURCE),
        TRANSPARENT(DEFAULT_TRANSPARENT_RESOURCE);

        private final DynamicResource dynamicResource;

        DefaultRenderingColor(ResourceLocation identifier) {
            dynamicResource = new DynamicResource(identifier, null);
        }
    }
}
