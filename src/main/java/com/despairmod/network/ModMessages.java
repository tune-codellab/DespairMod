package com.despairmod.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModMessages
{
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("despairmod", "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    private static int id()
    {
        return packetId++;
    }

    public static void register()
    {
        INSTANCE.messageBuilder(SyncStageS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncStageS2CPacket::new)
                .encoder(SyncStageS2CPacket::toBytes)
                .consumerMainThread(SyncStageS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(SyncPlayerEnhancementsS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncPlayerEnhancementsS2CPacket::new)
                .encoder(SyncPlayerEnhancementsS2CPacket::toBytes)
                .consumerMainThread(SyncPlayerEnhancementsS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(RequestSyncEnhancementsC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(RequestSyncEnhancementsC2SPacket::new)
                .encoder(RequestSyncEnhancementsC2SPacket::toBytes)
                .consumerMainThread(RequestSyncEnhancementsC2SPacket::handle)
                .add();
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player)
    {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAll(MSG message)
    {
        INSTANCE.send(PacketDistributor.ALL.noArg(), message);
    }

    public static <MSG> void sendToServer(MSG message)
    {
        INSTANCE.sendToServer(message);
    }
}
