package com.tr1nity.stationsticker.network;

import com.tr1nity.stationsticker.StationStickerMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;

// Сетевой канал мода. Версия протокола меняется при изменении формата пакетов.
public final class ModNetwork {

    private static final String PROTOCOL_VERSION = "8";

    private static final SimpleChannel WIRE = ChannelBuilder
            .named(new ResourceLocation(StationStickerMod.MOD_ID, "main"))
            .networkProtocolVersion(Integer.parseInt(PROTOCOL_VERSION)).simpleChannel();
    public static final LegacyChannel CHANNEL = new LegacyChannel();
    public static final class LegacyChannel {
        public void sendToServer(Object packet) { WIRE.send(packet, net.minecraftforge.network.PacketDistributor.SERVER.noArg()); }
        public void send(net.minecraftforge.network.PacketDistributor.PacketTarget target, Object packet) { WIRE.send(packet, target); }
    }
    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        WIRE.messageBuilder(VerticalLineSettingsPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(VerticalLineSettingsPacket::encode).decoder(VerticalLineSettingsPacket::new)
                .consumerMainThread((message, context) -> { message.handle(() -> context); }).add();
        WIRE.messageBuilder(NetworkMapRequestPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(NetworkMapRequestPacket::encode).decoder(NetworkMapRequestPacket::new)
                .consumerMainThread((message, context) -> { message.handle(() -> context); }).add();
        WIRE.messageBuilder(NetworkMapPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(NetworkMapPacket::encode).decoder(NetworkMapPacket::new)
                .consumerMainThread((message, context) -> { message.handle(() -> context); }).add();
        WIRE.messageBuilder(DisplayMountPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(DisplayMountPacket::encode)
                .decoder(DisplayMountPacket::new)
                .consumerMainThread((message, context) -> { message.handle(() -> context); })
                .add();
        WIRE.messageBuilder(NavSignSettingsPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(NavSignSettingsPacket::encode)
                .decoder(NavSignSettingsPacket::new)
                .consumerMainThread((message, context) -> { message.handle(() -> context); })
                .add();
        WIRE.messageBuilder(DisplayWidthPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(DisplayWidthPacket::encode)
                .decoder(DisplayWidthPacket::new)
                .consumerMainThread((message, context) -> { message.handle(() -> context); })
                .add();
    }
}
