package com.despairmod.network;

import com.despairmod.PlayerEnhancementData;
import com.despairmod.PlayerEventHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RequestSyncEnhancementsC2SPacket
{
    public RequestSyncEnhancementsC2SPacket()
    {
    }

    public RequestSyncEnhancementsC2SPacket(FriendlyByteBuf buf)
    {
    }

    public void toBytes(FriendlyByteBuf buf)
    {
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null)
            {
                PlayerEventHandler.syncPlayerEnhancements(player);
            }
        });
        return true;
    }
}
