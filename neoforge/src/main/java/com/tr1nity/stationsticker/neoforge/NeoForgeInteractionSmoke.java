package com.tr1nity.stationsticker.neoforge;
import com.tr1nity.stationsticker.block.*;
import com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity;
import com.tr1nity.stationsticker.registration.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
public final class NeoForgeInteractionSmoke {
 public static void check(net.minecraft.server.MinecraftServer server){
  var level=server.overworld();
  var settings=new VerticalLineSettings(789,java.util.Map.of(123L,java.util.List.of("mtr:test")));
  var stand=new VerticalLineBlockEntity(BlockPos.ZERO,ModBlocks.VERTICAL_LINE.get().defaultBlockState());stand.setLevel(level);stand.applySettings(settings);
  var restored=new VerticalLineBlockEntity(BlockPos.ZERO,stand.getBlockState());restored.loadWithComponents(stand.saveWithoutMetadata(server.registryAccess()),server.registryAccess());
  if(!settings.equals(restored.settings()))throw new AssertionError("Settings NBT persistence");
  var synchronizedStand=new VerticalLineBlockEntity(BlockPos.ZERO,stand.getBlockState());
  synchronizedStand.loadWithComponents(packetTag(stand,server.registryAccess()),server.registryAccess());
  if(!settings.equals(synchronizedStand.settings()))throw new AssertionError("Settings block entity packet synchronization");
  var navigation=new com.tr1nity.stationsticker.block.entity.NavSignBlockEntity(BlockPos.ZERO,ModBlocks.NAV_SIGN.get().defaultBlockState());
  var navSettings=NavSignSettings.DEFAULT.withTransfer(987,0x2266AA).withExit(false,"A1").withIcon(false,0,"mtr:test");
  navigation.setLevel(level);navigation.applySettings(navSettings);
  var restoredNavigation=new com.tr1nity.stationsticker.block.entity.NavSignBlockEntity(BlockPos.ZERO,navigation.getBlockState());
  restoredNavigation.loadWithComponents(navigation.saveWithoutMetadata(server.registryAccess()),server.registryAccess());
  if(!navSettings.equals(restoredNavigation.getSettings()))throw new AssertionError("Navigation settings NBT persistence");
  restoredNavigation.loadWithComponents(packetTag(navigation,server.registryAccess()),server.registryAccess());
  if(!navSettings.equals(restoredNavigation.getSettings()))throw new AssertionError("Navigation block entity packet synchronization");
  var player=new net.minecraft.world.entity.player.Player(level,BlockPos.ZERO,0,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"StationSmoke")){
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
  com.tr1nity.stationsticker.StationStickerMod.LOGGER.info("NEOFORGE INTERACTION SMOKE PASS: 2 settings NBT saves, 2 vanilla block entity packet codec roundtrips and 4 part destruction actions");
 }
 private static net.minecraft.nbt.CompoundTag packetTag(net.minecraft.world.level.block.entity.BlockEntity source,net.minecraft.core.RegistryAccess registries){
  var packet=(net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket)source.getUpdatePacket();
  if(packet==null)throw new AssertionError("Missing block entity update packet");
  var buffer=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),registries);
  try{
   net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.STREAM_CODEC.encode(buffer,packet);
   var decoded=net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.STREAM_CODEC.decode(buffer);
   if(buffer.isReadable())throw new AssertionError("Trailing block entity packet bytes");
   if(!decoded.getPos().equals(source.getBlockPos()) || decoded.getType()!=source.getType())throw new AssertionError("Block entity packet identity");
   return decoded.getTag();
  }finally{buffer.release();}
 }
}
