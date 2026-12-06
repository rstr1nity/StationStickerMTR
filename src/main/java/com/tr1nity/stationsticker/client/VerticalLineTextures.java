package com.tr1nity.stationsticker.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.tr1nity.stationsticker.block.VerticalLineBlock;
import com.tr1nity.stationsticker.block.VerticalLineSettings;
import com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.concurrent.*;

/** Render-thread ownership; only immutable diagram snapshots cross into the worker. */
final class VerticalLineTextures {
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");
    private record Key(VerticalLineData data, String language) {}
    private record Query(long platform, int selection, VerticalLineSettings settings, String language) {}
    private record Data(VerticalLineData value, long checked) {}
    private static final class Stand {
        long checked = Long.MIN_VALUE, used;
        int selection;
        VerticalLineSettings settings;
        String language;
        Key key;
        Texture texture;
        ResourceLocation previous;
    }
    private static final class Texture {
        ResourceLocation id;
        long used, retry;
        boolean pending;
    }
    private static final Map<BlockPos, Stand> STANDS = new HashMap<>();
    private static final Map<Query, Data> DATA = new HashMap<>();
    private static final Map<Key, Texture> TEXTURES = new HashMap<>();
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Station Sticker diagram"); thread.setDaemon(true); return thread;
    });
    private static Object world;
    private static long generation, cleaned;
    private static boolean busy;

    static void reset() {
        generation++;
        TEXTURES.values().forEach(t -> { if (t.id != null) Minecraft.getInstance().getTextureManager().release(t.id); });
        STANDS.clear(); DATA.clear(); TEXTURES.clear(); world = null;
        // An old job still owns the worker slot until its result has been disposed.
    }

    static ResourceLocation get(VerticalLineBlockEntity entity) {
        if (world != entity.getLevel()) { reset(); world = entity.getLevel(); }
        long now = System.nanoTime() / 1_000_000;
        var mc = Minecraft.getInstance();
        var stand = STANDS.computeIfAbsent(entity.getBlockPos().immutable(), p -> new Stand());
        stand.used = now;
        String language = mc.getLanguageManager().getSelected().getCode();
        int selection = entity.getBlockState().getValue(VerticalLineBlock.ROUTE);
        if (stand.checked == Long.MIN_VALUE || now - stand.checked >= 2000
                || selection != stand.selection || !entity.settings().equals(stand.settings) || !language.equals(stand.language)) {
            var platform = PlatformLocator.findPlatformAt(entity.getBlockPos());
            if (platform == null) stand.key = new Key(null, language);
            else {
                var query = new Query(platform.getId(), selection, entity.settings(), language);
                var data = DATA.get(query);
                if (data == null || now - data.checked() >= 2000) {
                    data = new Data(VerticalLineData.at(entity.getBlockPos(), selection), now);
                    DATA.put(query, data);
                }
                stand.key = new Key(data.value(), language);
            }
            stand.checked = now; stand.selection = selection; stand.settings = entity.settings(); stand.language = language;
            stand.texture = TEXTURES.computeIfAbsent(stand.key, key -> new Texture());
        }
        var texture = stand.texture;
        texture.used = now;
        if (texture.id == null && !texture.pending && !busy && now >= texture.retry) {
            busy = true; texture.pending = true;
            long version = generation;
            var key = stand.key;
            var resources = mc.getResourceManager();
            Map<String, com.tr1nity.stationsticker.client.display.MtrSigns.Sign> signs = new HashMap<>();
            if (key.data() != null) for (var stop : key.data().allStops()) for (String id : stop.icons()) {
                var sign = com.tr1nity.stationsticker.client.display.MtrSigns.get(id);
                if (sign != null) signs.put(id, sign);
            }
            CompletableFuture.supplyAsync(() -> {
                try { return paint(key.data(), resources, signs); }
                catch (Exception error) { throw new CompletionException(error); }
            }, WORKER).whenComplete((image, error) -> mc.execute(() -> {
                busy = false; texture.pending = false;
                if (version != generation) { if (image != null) image.close(); return; }
                if (error != null) {
                    texture.retry = System.nanoTime() / 1_000_000 + 30_000;
                    org.mtr.mod.Init.LOGGER.error("Could not draw vertical line diagram", error);
                } else {
                    DynamicTexture uploaded = null;
                    try {
                        uploaded = new DynamicTexture(image);
                        texture.id = mc.getTextureManager().register("stationsticker_vertical_line", uploaded);
                    } catch (Exception failure) {
                        if (uploaded != null) uploaded.close(); else image.close();
                        texture.retry = System.nanoTime() / 1_000_000 + 30_000;
                        org.mtr.mod.Init.LOGGER.error("Could not upload vertical line diagram", failure);
                    }
                }
            }));
        }
        clean(now);
        if (texture.id != null) stand.previous = texture.id;
        return stand.previous == null ? WHITE : stand.previous;
    }

    static void tick() {
        if (world != null && world != Minecraft.getInstance().level) reset();
        clean(System.nanoTime() / 1_000_000);
    }

    private static void clean(long now) {
        if (now - cleaned > 1000) {
            cleaned = now;
            STANDS.values().removeIf(s -> now - s.used > 10_000);
            DATA.values().removeIf(d -> now - d.checked() > 10_000);
            // Never evict a texture that nearby stands are still using.
            TEXTURES.values().removeIf(t -> {
                if (t.pending || now - t.used <= 30_000 || STANDS.values().stream().anyMatch(s -> Objects.equals(s.previous, t.id))) return false;
                if (t.id != null) Minecraft.getInstance().getTextureManager().release(t.id);
                return true;
            });
        }
    }

    private static NativeImage paint(VerticalLineData data, net.minecraft.server.packs.resources.ResourceManager resources,
                                    Map<String, com.tr1nity.stationsticker.client.display.MtrSigns.Sign> signs) throws java.io.IOException {
        Set<Integer> chars = new HashSet<>();
        "MTR↑По часовой стрелке Против часовой стрелки Посадки нет Clockwise Counterclockwise No boarding".codePoints().forEach(chars::add);
        if (data != null) {
            (data.heading() + data.number()).codePoints().forEach(chars::add);
            data.allStops().forEach(s -> {
                (s.name() + s.secondary()).codePoints().forEach(chars::add);
                s.transfers().forEach(t -> t.number().codePoints().forEach(chars::add));
            });
            data.legend().forEach(t -> (t.name() + t.number()).codePoints().forEach(chars::add));
        }
        var font = NetworkMapFont.load(id -> resources.open(new ResourceLocation(id)), chars);
        Map<String, BufferedImage> icons = new HashMap<>();
        try {
            if (data != null) for (var stop : data.allStops()) for (String id : stop.icons()) if (!icons.containsKey(id)) {
                var sign = signs.get(id);
                if (sign == null) continue;
                try (var input = resources.open(sign.texture())) {
                    icons.put(id, VerticalLineIconImages.read(input, sign.background(), sign.flip()));
                } catch (java.io.IOException ignored) {}
            }
            var image = VerticalLinePainter.paint(data, font, icons);
            try { return NetworkMapImages.create(image); } finally { image.flush(); }
        } finally { icons.values().forEach(BufferedImage::flush); }
    }
}
