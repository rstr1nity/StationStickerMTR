package com.tr1nity.stationsticker.client;

import com.tr1nity.stationsticker.StationStickerMod;
import com.tr1nity.stationsticker.registration.ModBlockEntities;
import com.tr1nity.stationsticker.registration.ModBlocks;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = StationStickerMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.NETWORK_MAP.get(), NetworkMapRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.VERTICAL_LINE.get(), VerticalLineRenderer::new);
        event.registerBlockEntityRenderer(
                ModBlockEntities.STATION_STICKER.get(),
                StationStickerRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntities.LINE_SCHEME.get(),
                LineSchemeRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntities.ARRIVAL_DISPLAY.get(),
                ArrivalDisplayRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntities.DIRECTION_SIGN.get(),
                DirectionSignRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntities.NAV_SIGN.get(),
                NavSignRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModBlockEntities.INFO_DISPLAY.get(),
                InfoDisplayRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerNetworkMapReload(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) resources ->
                net.minecraft.client.Minecraft.getInstance().execute(() -> { NetworkMapCache.reset(); VerticalLineRenderer.reset(); }));
    }


    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            com.tr1nity.stationsticker.neoforge.NeoForgeClientSmoke.install();
            com.tr1nity.stationsticker.neoforge.NeoForgeDiagramSmoke.install();
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.STATION_STICKER.get(),
                    RenderType.translucent() // или RenderType.cutout()
            );
        });
    }
}
