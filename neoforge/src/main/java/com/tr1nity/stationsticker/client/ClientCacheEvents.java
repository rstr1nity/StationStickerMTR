package com.tr1nity.stationsticker.client;
@net.neoforged.fml.common.EventBusSubscriber(modid="stationsticker",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class ClientCacheEvents {
 @net.neoforged.bus.api.SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){SPBDynamicTextureCache.instance.tick();VerticalLineRenderer.tick();}
 @net.neoforged.bus.api.SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){NetworkMapCache.reset();VerticalLineRenderer.reset();}
}