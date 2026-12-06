package com.tr1nity.stationsticker;
import com.tr1nity.stationsticker.registration.*;
import net.neoforged.bus.api.IEventBus;import net.neoforged.fml.common.Mod;
@Mod(StationStickerMod.MOD_ID)
public final class StationStickerMod {
 public static final String MOD_ID="stationsticker";
 public static final org.slf4j.Logger LOGGER=org.slf4j.LoggerFactory.getLogger(MOD_ID);
 public StationStickerMod(IEventBus bus){ModBlocks.BLOCKS.register(bus);ModBlocks.ITEMS.register(bus);ModBlockEntities.BLOCK_ENTITIES.register(bus);ModTabs.TABS.register(bus);ModSounds.SOUNDS.register(bus);com.tr1nity.stationsticker.neoforge.NeoForgeSmokeChecks.install();bus.addListener(com.tr1nity.stationsticker.network.ModNetwork::register);}
}