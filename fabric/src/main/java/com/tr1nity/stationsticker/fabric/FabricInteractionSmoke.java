package com.tr1nity.stationsticker.fabric;
import com.tr1nity.stationsticker.block.*;
import com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity;
import com.tr1nity.stationsticker.registration.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
public final class FabricInteractionSmoke {
 public static void check(net.minecraft.server.MinecraftServer server){
  var level=server.overworld();
  var settings=new VerticalLineSettings(789,java.util.Map.of(123L,java.util.List.of("mtr:test")));
  var stand=new VerticalLineBlockEntity(BlockPos.ZERO,ModBlocks.VERTICAL_LINE.get().defaultBlockState());stand.applySettings(settings);
  var restored=new VerticalLineBlockEntity(BlockPos.ZERO,stand.getBlockState());restored.load(stand.saveWithoutMetadata());
  if(!settings.equals(restored.settings()))throw new AssertionError("Settings NBT persistence");
  var player=new net.minecraft.world.entity.player.Player(level,BlockPos.ZERO,0,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"StationSmoke"),null){
   @Override public boolean isSpectator(){return false;}
   @Override public boolean isCreative(){return true;}
  };
  Block[] parts={ModBlocks.DISPLAY_PART.get(),ModBlocks.LINE_SCHEME_PART.get(),ModBlocks.NETWORK_MAP_PART.get(),ModBlocks.VERTICAL_LINE_PART.get()};
  Block[] owners={ModBlocks.ARRIVAL_DISPLAY.get(),ModBlocks.LINE_SCHEME.get(),ModBlocks.NETWORK_MAP.get(),ModBlocks.VERTICAL_LINE.get()};
  for(int index=0;index<parts.length;index++){
   var partPos=new BlockPos(200+index*20,180,0);BlockState state=parts[index].defaultBlockState();
   if(index==3)state=state.setValue(VerticalLinePartBlock.ROW,1);
   BlockPos main=switch(index){case 0->DisplayPartBlock.getMainPos(state,partPos);case 1->LineSchemePartBlock.getMainPos(state,partPos);case 2->NetworkMapPartBlock.mainPos(partPos,state);default->VerticalLinePartBlock.mainPos(partPos,state);};
   if(main.equals(partPos))throw new AssertionError("Smoke part overlaps owner");
   level.setBlock(main,owners[index].defaultBlockState(),2);level.setBlock(partPos,state,2);
   parts[index].playerWillDestroy(level,partPos,state,player);
   if(!level.getBlockState(main).isAir())throw new AssertionError("Part destruction left owner: "+parts[index]);
   level.removeBlock(partPos,false);
  }
  com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("FABRIC INTERACTION SMOKE PASS: settings NBT persistence and 4 part destruction actions");
 }
}
