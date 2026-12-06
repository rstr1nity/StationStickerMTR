package com.tr1nity.stationsticker.forge;

import com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity;
import com.tr1nity.stationsticker.registration.ModBlocks;

import net.minecraft.core.BlockPos;
import java.lang.reflect.*;
import java.util.*;

/** Exercises the actual GPU cache without modifying any player world. */
public final class ForgeDiagramSmoke {
    private static long started;
    private static int frames;
    private static boolean reset;
    private static boolean unique;
    private static final Map<Integer, Object> stableIds = new HashMap<>();
    public static void install() {
        if (!Boolean.getBoolean("stationsticker.diagramSmoke")) return;
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent event) -> { if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END)return; var client=net.minecraft.client.Minecraft.getInstance();
            if (client.getOverlay() != null || client.screen == null) return;
            try {
                Class<?> cache = Class.forName("com.tr1nity.stationsticker.client.VerticalLineTextures");
                Method get = cache.getDeclaredMethod("get", VerticalLineBlockEntity.class); get.setAccessible(true);
                if (started == 0) started = System.currentTimeMillis();
                for (int i = 0; i < 32; i++) {
                    var pos = new BlockPos(i, 0, 0);
                    var entity = new VerticalLineBlockEntity(pos, ModBlocks.VERTICAL_LINE.get().defaultBlockState());
                    if (unique) {
                        get.invoke(null, entity);
                        Field standsField = cache.getDeclaredField("STANDS"); standsField.setAccessible(true);
                        Object stand = ((Map<?, ?>) standsField.get(null)).get(pos);
                        Field checked = stand.getClass().getDeclaredField("checked"); checked.setAccessible(true);
                        checked.setLong(stand, System.nanoTime() / 1_000_000);
                        Field key = stand.getClass().getDeclaredField("key"); key.setAccessible(true);
                        var constructor = key.getType().getDeclaredConstructors()[0]; constructor.setAccessible(true);
                        int route = i % 9;
                        var stop = new com.tr1nity.stationsticker.client.VerticalLineData.Stop("Test " + route, "", true, false, List.of());
                        var data = new com.tr1nity.stationsticker.client.VerticalLineData(route, "" + route, "Route " + route, List.of(stop), List.of());
                        key.set(stand, constructor.newInstance(data, client.getLanguageManager().getSelected()));
                        Field texture = stand.getClass().getDeclaredField("texture"); texture.setAccessible(true);
                        Field pool = cache.getDeclaredField("TEXTURES"); pool.setAccessible(true);
                        @SuppressWarnings("unchecked") Map<Object, Object> values = (Map<Object, Object>) pool.get(null);
                        var textureConstructor = texture.getType().getDeclaredConstructors()[0]; textureConstructor.setAccessible(true);
                        Object pooled = values.get(key.get(stand));
                        if (pooled == null) { pooled = textureConstructor.newInstance(); values.put(key.get(stand), pooled); }
                        texture.set(stand, pooled);
                    }
                    get.invoke(null, entity);
                }
                Field textures = cache.getDeclaredField("TEXTURES"); textures.setAccessible(true);
                Map<?, ?> entries = (Map<?, ?>) textures.get(null);
                if (entries.size() != (unique ? 10 : 1)) throw new AssertionError("Unexpected texture count: " + entries.size());
                boolean ready = true;
                int index = 0;
                for (Object value : entries.values()) {
                    Field textureId = value.getClass().getDeclaredField("id"); textureId.setAccessible(true);
                    Object actual = textureId.get(value);
                    if (actual == null) ready = false;
                    if (ready && frames > 0 && !Objects.equals(stableIds.get(index), actual)) throw new AssertionError("Cached texture was regenerated");
                    stableIds.put(index++, actual);
                }
                Object entry = entries.values().iterator().next();
                Field id = entry.getClass().getDeclaredField("id"); id.setAccessible(true);
                if (ready && id.get(entry) != null && ++frames >= 120) {
                    if (!reset) {
                        com.tr1nity.stationsticker.client.VerticalLineRenderer.reset(); reset = true; frames = 0;
                        stableIds.clear();
                    } else if (!unique) {
                        unique = true; frames = 0; stableIds.clear();
                    } else {
                        Field standsField = cache.getDeclaredField("STANDS"); standsField.setAccessible(true);
                        for (Object stand : ((Map<?, ?>) standsField.get(null)).values()) {
                            Field used = stand.getClass().getDeclaredField("used"); used.setAccessible(true); used.setLong(stand, 0);
                        }
                        for (Object value : entries.values()) {
                            Field used = value.getClass().getDeclaredField("used"); used.setAccessible(true); used.setLong(value, 0);
                        }
                        Field cleaned = cache.getDeclaredField("cleaned"); cleaned.setAccessible(true); cleaned.setLong(null, 0);
                        com.tr1nity.stationsticker.client.VerticalLineRenderer.tick();
                        if (!entries.isEmpty()) throw new AssertionError("Idle GPU textures were not released");
                        com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("DIAGRAM CACHE PASS: 32 shared stands, reload, nine distinct diagrams, stable GPU IDs for 120 ticks");
                        client.stop();
                    }
                }
                if (System.currentTimeMillis() - started > 60_000) throw new AssertionError("Texture generation timed out");
            } catch (ReflectiveOperationException error) { throw new RuntimeException(error); }
        });
    }
}
