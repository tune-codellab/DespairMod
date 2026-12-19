package com.despairmod.network;

import com.despairmod.client.ClientStageData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncStageS2CPacket
{
    private final int stage;

    public SyncStageS2CPacket(int stage)
    {
        this.stage = stage;
    }

    public SyncStageS2CPacket(FriendlyByteBuf buf)
    {
        this.stage = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf)
    {
        buf.writeInt(stage);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ClientStageData.setClientStage(stage);
        });
        return true;
    }
}
