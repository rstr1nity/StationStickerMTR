package com.tr1nity.stationsticker.forge;
import com.tr1nity.stationsticker.client.*;import com.tr1nity.stationsticker.registration.*;
public final class ForgeClientSmoke {
 private static boolean finished;
 public static void install(){
  if(!Boolean.getBoolean("stationsticker.smokeClient"))return;
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent event)->{ if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END)return; var client=net.minecraft.client.Minecraft.getInstance();
   if(finished || client.screen==null || client.getOverlay()!=null)return;finished=true;
   try{
    var font=NetworkMapFont.load(id->client.getResourceManager().open(new net.minecraft.resources.ResourceLocation(id)),java.util.Set.of((int)'A',(int)'Я',(int)'中'));
    font.size(8);if(font.width("AЯ中")<=0)throw new AssertionError("Minecraft font loading");
    for(var type:java.util.List.of(ModBlockEntities.STATION_STICKER.get(),ModBlockEntities.LINE_SCHEME.get(),ModBlockEntities.ARRIVAL_DISPLAY.get(),ModBlockEntities.DIRECTION_SIGN.get(),ModBlockEntities.NAV_SIGN.get(),ModBlockEntities.INFO_DISPLAY.get(),ModBlockEntities.NETWORK_MAP.get(),ModBlockEntities.VERTICAL_LINE.get())){
     var entity=type.create(net.minecraft.core.BlockPos.ZERO,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
     if(client.getBlockEntityRenderDispatcher().getRenderer(entity)==null)throw new AssertionError("Missing renderer");
    }
    var image=new java.awt.image.BufferedImage(64,64,java.awt.image.BufferedImage.TYPE_INT_ARGB);image.setRGB(0,0,0x80cc2233);
    var id=new net.minecraft.resources.ResourceLocation("stationsticker","smoke_texture");client.getTextureManager().register(id,new net.minecraft.client.renderer.texture.DynamicTexture(NetworkMapImages.create(image)));client.getTextureManager().release(id);image.flush();
    var pos=net.minecraft.core.BlockPos.ZERO;
    var nav=(com.tr1nity.stationsticker.block.entity.NavSignBlockEntity)ModBlockEntities.NAV_SIGN.get().create(pos,ModBlocks.NAV_SIGN.get().defaultBlockState());
    var vertical=(com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity)ModBlockEntities.VERTICAL_LINE.get().create(pos,ModBlocks.VERTICAL_LINE.get().defaultBlockState());
    var navigation=new NavSignScreen(nav);
    var graphics=new net.minecraft.client.gui.GuiGraphics(client,client.renderBuffers().bufferSource());
    for(var screen:java.util.List.of(new DisplayWidthScreen(pos,ModBlocks.ARRIVAL_DISPLAY.get().defaultBlockState()),new VerticalLineScreen(vertical),navigation,new ExitIconsScreen(navigation,false),new IconPickerScreen(navigation,"",selected->{}))){
     screen.init(client,client.getWindow().getGuiScaledWidth(),client.getWindow().getGuiScaledHeight());
     screen.render(graphics,0,0,0);graphics.flush();
     com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("FORGE SCREEN SMOKE PASS: {}",screen.getClass().getSimpleName());
    }
    var picker=new IconPickerScreen(navigation,"",selected->{});picker.init(client,240,180);
    var idsField=IconPickerScreen.class.getDeclaredField("ids");idsField.setAccessible(true);
    @SuppressWarnings("unchecked") var ids=(java.util.List<String>)idsField.get(picker);for(int i=0;i<200;i++)ids.add("smoke:"+i);
    ((net.minecraft.client.gui.screens.Screen)picker).mouseScrolled(0,0,0,-1);
    var rowsField=IconPickerScreen.class.getDeclaredField("scrollRows");rowsField.setAccessible(true);
    if(rowsField.getInt(picker)!=1)throw new AssertionError("Icon scrolling override was not called");
    com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("FORGE SCROLL SMOKE PASS: real Screen mouseScrolled dispatch");
    com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("FORGE CLIENT SMOKE PASS: 8 renderers, Minecraft fonts, native texture upload, 5 settings screens");
   }catch(Exception error){throw new RuntimeException("Fabric client smoke failed",error);}finally{if(Boolean.getBoolean("stationsticker.hotSwapVerification"))try{Thread.sleep(45000);}catch(InterruptedException e){Thread.currentThread().interrupt();}client.stop();}
  });
 }
}
