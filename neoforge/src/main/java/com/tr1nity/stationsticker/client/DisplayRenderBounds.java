package com.tr1nity.stationsticker.client;

import com.tr1nity.stationsticker.block.*;
import com.tr1nity.stationsticker.block.entity.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** NeoForge 1.21 moved frustum bounds from block entities to their renderers. */
public final class DisplayRenderBounds {
 private DisplayRenderBounds() {}
 public static AABB of(BlockEntity entity) {
  var pos=entity.getBlockPos();var state=entity.getBlockState();
  if(entity instanceof VerticalLineBlockEntity) return new AABB(pos.getX()-.05,pos.getY()-.05,pos.getZ()-.05,pos.getX()+1.05,pos.getY()+3.05,pos.getZ()+1.05);
  if(entity instanceof NetworkMapBlockEntity map) return map.getRenderBoundingBox();
  if(entity instanceof LineSchemeEntity) return new AABB(pos).inflate(4,2,4);
  if(state.getBlock() instanceof WideDisplayBlock block) {
   var facing=state.getValue(WideDisplayBlock.FACING);var axis=facing.getCounterClockWise();
   double minX=Double.POSITIVE_INFINITY,minZ=minX,maxX=Double.NEGATIVE_INFINITY,maxZ=maxX;
   for(double x:new double[]{-.55,block.width(state)-.45})for(double z:new double[]{-.6,.6}) {
    double wx=pos.getX()+.5+axis.getStepX()*x+facing.getStepX()*z;
    double wz=pos.getZ()+.5+axis.getStepZ()*x+facing.getStepZ()*z;
    minX=Math.min(minX,wx);maxX=Math.max(maxX,wx);minZ=Math.min(minZ,wz);maxZ=Math.max(maxZ,wz);
   }
   var attachment=state.getValue(WideDisplayBlock.ATTACHMENT);
   double bottom=WideDisplayBlock.bodyBottom(attachment)/16.0-WideDisplayBlock.drop(state);
   double top=WideDisplayBlock.bodyTop(attachment)/16.0-WideDisplayBlock.drop(state);
   return new AABB(minX,pos.getY()+Math.min(0,bottom)-.05,minZ,maxX,pos.getY()+Math.max(1,top)+.05,maxZ);
  }
  double radius=1;
  if(entity instanceof StationStickerBlockEntity) {
   var station=PlatformLocator.findStationAt(pos);
   if(station!=null) radius=Math.max(radius,net.minecraft.client.Minecraft.getInstance().font.width(station.getName())*.0125+.55);
  }
  return new AABB(pos).inflate(radius);
 }
}