package com.despairmod.client;

import com.despairmod.StageData;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;

public final class ClientStageData
{
    private static int clientStage = 0;

    private ClientStageData()
    {
    }

    public static int getClientStage()
    {
        // シングルプレイ環境であれば、直接サーバーの最新StageDataから確実に取得（フォールバック）
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null)
        {
            ServerLevel overworld = mc.getSingleplayerServer().overworld();
            if (overworld != null)
            {
                return StageData.get(overworld).getStage();
            }
        }
        return clientStage;
    }

    public static void setClientStage(int stage)
    {
        clientStage = stage;
    }
}
