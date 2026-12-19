package com.despairmod.network;

import com.despairmod.client.ClientEnhancementData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncPlayerEnhancementsS2CPacket
{
    private final int countA;
    private final int countB;
    private final int countC;
    private final int countD;

    public SyncPlayerEnhancementsS2CPacket(int countA, int countB, int countC, int countD)
    {
        this.countA = countA;
        this.countB = countB;
        this.countC = countC;
        this.countD = countD;
    }

    public SyncPlayerEnhancementsS2CPacket(FriendlyByteBuf buf)
    {
        this.countA = buf.readInt();
        this.countB = buf.readInt();
        this.countC = buf.readInt();
        this.countD = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf)
    {
        buf.writeInt(countA);
        buf.writeInt(countB);
        buf.writeInt(countC);
        buf.writeInt(countD);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ClientEnhancementData.setCounts(countA, countB, countC, countD);
        });
        return true;
    }
}
