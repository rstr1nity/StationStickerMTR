package com.tr1nity.stationsticker.registration;
public final class ModTabs {
 public static final net.minecraft.world.item.CreativeModeTab STICKER_TAB=net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup.builder(new net.minecraft.resources.ResourceLocation("stationsticker","main"))
  .title(net.minecraft.network.chat.Component.translatable("itemGroup.stationsticker_tab"))
  .icon(()->new net.minecraft.world.item.ItemStack(ModBlocks.STATION_STICKER.get()))
  .displayItems((parameters,output)->{for(var item:java.util.List.of(ModBlocks.STATION_STICKER,ModBlocks.LINE_SCHEME,ModBlocks.ARRIVAL_DISPLAY,ModBlocks.DIRECTION_SIGN,ModBlocks.NAV_SIGN,ModBlocks.INFO_DISPLAY,ModBlocks.NETWORK_MAP,ModBlocks.VERTICAL_LINE))output.accept(item.get());}).build();
 public static void init(){}
}
