package com.tr1nity.stationsticker.network;

import com.tr1nity.stationsticker.fabric.compat.PacketContext;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
 public static void register(){
  server(VERTICAL,VerticalLineSettingsPacket::new,VerticalLineSettingsPacket::encode,VerticalLineSettingsPacket::handle);
  server(REQUEST,NetworkMapRequestPacket::new,NetworkMapRequestPacket::encode,NetworkMapRequestPacket::handle);
  server(MOUNT,DisplayMountPacket::new,DisplayMountPacket::encode,DisplayMountPacket::handle);
  server(NAV,NavSignSettingsPacket::new,NavSignSettingsPacket::encode,NavSignSettingsPacket::handle);
  server(WIDTH,DisplayWidthPacket::new,DisplayWidthPacket::encode,DisplayWidthPacket::handle);
  PayloadTypeRegistry.playS2C().register(MAP,codec(MAP,NetworkMapPacket::new,NetworkMapPacket::encode));
 }
 private static <T> StreamCodec<RegistryFriendlyByteBuf,Payload<T>> codec(CustomPacketPayload.Type<Payload<T>> type,Function<FriendlyByteBuf,T> decoder,BiConsumer<T,FriendlyByteBuf> encoder){
  return new StreamCodec<>(){
   @Override public Payload<T> decode(RegistryFriendlyByteBuf buffer){return new Payload<>(type,decoder.apply(buffer));}
   @Override public void encode(RegistryFriendlyByteBuf buffer,Payload<T> payload){encoder.accept(payload.packet(),buffer);}
  };
 }
 private static <T> void server(CustomPacketPayload.Type<Payload<T>> type,Function<FriendlyByteBuf,T> decoder,BiConsumer<T,FriendlyByteBuf> encoder,BiConsumer<T,Supplier<PacketContext.Context>> handler){
  PayloadTypeRegistry.playC2S().register(type,codec(type,decoder,encoder));
  ServerPlayNetworking.registerGlobalReceiver(type,(payload,context)->{
   // Keep the existing handler validation and execute world mutations on the server thread.
   ServerPlayer player=context.player();
   context.server().execute(()->handler.accept(payload.packet(),()->new PacketContext.Context(player)));
  });
 }
 public static final class Channel {
  public void sendToServer(Object packet){com.tr1nity.stationsticker.fabric.FabricClient.send(packet);}
  public void send(ServerPlayer player,NetworkMapPacket packet){ServerPlayNetworking.send(player,new Payload<>(MAP,packet));}
 }
}
