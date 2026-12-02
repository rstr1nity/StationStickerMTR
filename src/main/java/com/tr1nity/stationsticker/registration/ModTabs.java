package com.tr1nity.stationsticker.registration;

import com.tr1nity.stationsticker.StationStickerMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static void register(net.minecraftforge.event.CreativeModeTabEvent.Register event) {
        event.registerCreativeModeTab(new net.minecraft.resources.ResourceLocation("stationsticker","main"), builder -> builder
          .title(Component.translatable("itemGroup.stationsticker_tab"))
          .icon(()->new ItemStack(ModBlocks.STATION_STICKER.get()))
          .displayItems((parameters,output)->{for(var item:java.util.List.of(ModBlocks.STATION_STICKER,ModBlocks.LINE_SCHEME,ModBlocks.ARRIVAL_DISPLAY,ModBlocks.DIRECTION_SIGN,ModBlocks.NAV_SIGN,ModBlocks.INFO_DISPLAY,ModBlocks.NETWORK_MAP,ModBlocks.VERTICAL_LINE))output.accept(item.get());}));
    }
}
