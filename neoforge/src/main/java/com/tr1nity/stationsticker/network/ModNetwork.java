package com.tr1nity.stationsticker.network;

import com.tr1nity.stationsticker.neoforge.compat.PacketContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.*;

public final class ModNetwork {
 public static final Channel CHANNEL=new Channel();
 public record Payload<T>(CustomPacketPayload.Type<Payload<T>> type,T packet) implements CustomPacketPayload {}
 public static final CustomPacketPayload.Type<Payload<VerticalLineSettingsPacket>> VERTICAL=type("vertical_line");
 public static final CustomPacketPayload.Type<Payload<NetworkMapRequestPacket>> REQUEST=type("network_request");
 public static final CustomPacketPayload.Type<Payload<DisplayMountPacket>> MOUNT=type("mount");
 public static final CustomPacketPayload.Type<Payload<NavSignSettingsPacket>> NAV=type("nav_sign");
 public static final CustomPacketPayload.Type<Payload<DisplayWidthPacket>> WIDTH=type("width");
 public static final CustomPacketPayload.Type<Payload<NetworkMapPacket>> MAP=type("network_map");
 private static <T> CustomPacketPayload.Type<Payload<T>> type(String name){return new CustomPacketPayload.Type<>(id(name));}
 public static ResourceLocation id(String name){return ResourceLocation.fromNamespaceAndPath("stationsticker","v8/"+name);}
 public static void register(RegisterPayloadHandlersEvent event){
  var registrar=event.registrar("8");
  server(registrar,VERTICAL,VerticalLineSettingsPacket::new,VerticalLineSettingsPacket::encode,VerticalLineSettingsPacket::handle);
  server(registrar,REQUEST,NetworkMapRequestPacket::new,NetworkMapRequestPacket::encode,NetworkMapRequestPacket::handle);
  server(registrar,MOUNT,DisplayMountPacket::new,DisplayMountPacket::encode,DisplayMountPacket::handle);
  server(registrar,NAV,NavSignSettingsPacket::new,NavSignSettingsPacket::encode,NavSignSettingsPacket::handle);
  server(registrar,WIDTH,DisplayWidthPacket::new,DisplayWidthPacket::encode,DisplayWidthPacket::handle);
  registrar.playToClient(MAP,codec(MAP,NetworkMapPacket::new,NetworkMapPacket::encode),(payload,context)->context.enqueueWork(()->payload.packet().handle(()->new PacketContext.Context(null))));
 }
 private static <T> StreamCodec<RegistryFriendlyByteBuf,Payload<T>> codec(CustomPacketPayload.Type<Payload<T>> type,Function<FriendlyByteBuf,T> decoder,BiConsumer<T,FriendlyByteBuf> encoder){
  return new StreamCodec<>(){
   @Override public Payload<T> decode(RegistryFriendlyByteBuf buffer){return new Payload<>(type,decoder.apply(buffer));}
   @Override public void encode(RegistryFriendlyByteBuf buffer,Payload<T> payload){encoder.accept(payload.packet(),buffer);}
  };
 }
 private static <T> void server(PayloadRegistrar registrar,CustomPacketPayload.Type<Payload<T>> type,Function<FriendlyByteBuf,T> decoder,BiConsumer<T,FriendlyByteBuf> encoder,BiConsumer<T,Supplier<PacketContext.Context>> handler){
  registrar.playToServer(type,codec(type,decoder,encoder),(payload,context)->context.enqueueWork(()->{
   if(context.player() instanceof ServerPlayer player)handler.accept(payload.packet(),()->new PacketContext.Context(player));
  }));
 }
 public static final class Channel {
  public void sendToServer(Object packet){
   CustomPacketPayload payload;
   if(packet instanceof VerticalLineSettingsPacket p)payload=new Payload<>(VERTICAL,p);
   else if(packet instanceof NetworkMapRequestPacket p)payload=new Payload<>(REQUEST,p);
   else if(packet instanceof DisplayMountPacket p)payload=new Payload<>(MOUNT,p);
   else if(packet instanceof NavSignSettingsPacket p)payload=new Payload<>(NAV,p);
   else if(packet instanceof DisplayWidthPacket p)payload=new Payload<>(WIDTH,p);
   else throw new IllegalArgumentException("Unknown packet");
   net.neoforged.neoforge.network.PacketDistributor.sendToServer(payload);
  }
  public void send(ServerPlayer player,NetworkMapPacket packet){net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,new Payload<>(MAP,packet));}
 }
}