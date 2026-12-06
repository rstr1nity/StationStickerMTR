package com.tr1nity.stationsticker.forge;
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="stationsticker", bus=net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD, value=net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class ForgeClientSmokeSetup {
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
  event.enqueueWork(() -> { ForgeClientSmoke.install(); ForgeDiagramSmoke.install(); });
 }
}