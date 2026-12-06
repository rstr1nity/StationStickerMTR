package com.tr1nity.stationsticker.neoforge;
import com.tr1nity.stationsticker.client.*;import com.tr1nity.stationsticker.registration.*;
public final class NeoForgeClientSmoke {
 private static boolean finished;
 public static void install(){
  if(!Boolean.getBoolean("stationsticker.smokeClient"))return;
  net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event)->{ var client=net.minecraft.client.Minecraft.getInstance();
   if(finished || client.screen==null || client.getOverlay()!=null)return;finished=true;
   try{
    var font=NetworkMapFont.load(id->client.getResourceManager().open(net.minecraft.resources.ResourceLocation.parse(id)),java.util.Set.of((int)'A',(int)'Я',(int)'中'));
    font.size(8);if(font.width("AЯ中")<=0)throw new AssertionError("Minecraft font loading");
    var types=java.util.List.of(ModBlockEntities.STATION_STICKER.get(),ModBlockEntities.LINE_SCHEME.get(),ModBlockEntities.ARRIVAL_DISPLAY.get(),ModBlockEntities.DIRECTION_SIGN.get(),ModBlockEntities.NAV_SIGN.get(),ModBlockEntities.INFO_DISPLAY.get(),ModBlockEntities.NETWORK_MAP.get(),ModBlockEntities.VERTICAL_LINE.get());
    var blocks=java.util.List.of(ModBlocks.STATION_STICKER.get(),ModBlocks.LINE_SCHEME.get(),ModBlocks.ARRIVAL_DISPLAY.get(),ModBlocks.DIRECTION_SIGN.get(),ModBlocks.NAV_SIGN.get(),ModBlocks.INFO_DISPLAY.get(),ModBlocks.NETWORK_MAP.get(),ModBlocks.VERTICAL_LINE.get());
    for(int index=0;index<types.size();index++){
     var entity=types.get(index).create(net.minecraft.core.BlockPos.ZERO,blocks.get(index).defaultBlockState());
     if(entity==null || client.getBlockEntityRenderDispatcher().getRenderer(entity)==null)throw new AssertionError("Missing renderer "+blocks.get(index));
    }
    var standForBounds=new com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity(net.minecraft.core.BlockPos.ZERO,ModBlocks.VERTICAL_LINE.get().defaultBlockState());
    var renderer=client.getBlockEntityRenderDispatcher().getRenderer(standForBounds);
    var bounds=renderer.getRenderBoundingBox(standForBounds);
    var frustum=new net.minecraft.client.renderer.culling.Frustum(new org.joml.Matrix4f(),new org.joml.Matrix4f().perspective((float)Math.toRadians(70),16f/9f,.05f,64f));
    frustum.prepare(.5,2.7,2);
    if(frustum.isVisible(new net.minecraft.world.phys.AABB(net.minecraft.core.BlockPos.ZERO)))throw new AssertionError("Culling fixture must hide the base cell");
    if(!frustum.isVisible(bounds))throw new AssertionError("Top of the stand was culled");
    for(int index=0;index<types.size();index++){
     var entity=types.get(index).create(net.minecraft.core.BlockPos.ZERO,blocks.get(index).defaultBlockState());
     var box=client.getBlockEntityRenderDispatcher().getRenderer(entity).getRenderBoundingBox(entity);
     if(!Double.isFinite(box.minX)||!Double.isFinite(box.maxX)||!Double.isFinite(box.minY)||!Double.isFinite(box.maxY)||!Double.isFinite(box.minZ)||!Double.isFinite(box.maxZ))throw new AssertionError("Unbounded frustum box");
     if(box.getXsize()<=1 && box.getYsize()<=1 && box.getZsize()<=1)throw new AssertionError("Renderer still uses one-block bounds: "+blocks.get(index));
    }
    com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("NEOFORGE CULLING PASS: 8 finite renderer bounds; visible stand top with off-screen base cell");
    var image=new java.awt.image.BufferedImage(64,64,java.awt.image.BufferedImage.TYPE_INT_ARGB);image.setRGB(0,0,0x80cc2233);
    var id=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("stationsticker","smoke_texture");client.getTextureManager().register(id,new net.minecraft.client.renderer.texture.DynamicTexture(NetworkMapImages.create(image)));client.getTextureManager().release(id);image.flush();
    var pos=net.minecraft.core.BlockPos.ZERO;
    var nav=(com.tr1nity.stationsticker.block.entity.NavSignBlockEntity)ModBlockEntities.NAV_SIGN.get().create(pos,ModBlocks.NAV_SIGN.get().defaultBlockState());
    var vertical=(com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity)ModBlockEntities.VERTICAL_LINE.get().create(pos,ModBlocks.VERTICAL_LINE.get().defaultBlockState());
    var navigation=new NavSignScreen(nav);
    var graphics=new net.minecraft.client.gui.GuiGraphics(client,client.renderBuffers().bufferSource());
    for(var screen:java.util.List.of(new DisplayWidthScreen(pos,ModBlocks.ARRIVAL_DISPLAY.get().defaultBlockState()),new VerticalLineScreen(vertical),navigation,new ExitIconsScreen(navigation,false),new IconPickerScreen(navigation,"",selected->{}))){
     screen.init(client,client.getWindow().getGuiScaledWidth(),client.getWindow().getGuiScaledHeight());
     if(screen instanceof IconPickerScreen && !screen.mouseScrolled(20,40,0,1))throw new AssertionError("Icon picker scroll action");
     if(screen.getClass().getMethod("renderBackground",net.minecraft.client.gui.GuiGraphics.class,int.class,int.class,float.class).getDeclaringClass()!=screen.getClass())throw new AssertionError("Vanilla background would blur already rendered menu: "+screen.getClass().getSimpleName());
     screen.render(graphics,0,0,0);graphics.flush();
     com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("NEOFORGE SCREEN SMOKE PASS: {}",screen.getClass().getSimpleName());
    }
    com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("NEOFORGE CLIENT SMOKE PASS: 8 renderers, Minecraft fonts, native texture upload, 5 settings screens and icon picker scroll action");
   }catch(Exception error){throw new RuntimeException("Fabric client smoke failed",error);}finally{if(Boolean.getBoolean("stationsticker.hotSwapVerification"))try{Thread.sleep(45000);}catch(InterruptedException e){Thread.currentThread().interrupt();}client.stop();}
  });
 }
}
