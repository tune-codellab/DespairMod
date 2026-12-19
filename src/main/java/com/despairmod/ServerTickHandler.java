package com.despairmod;

import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ServerTickHandler
{
    // 200tick（10秒）に1回だけ判定する
    private static final int CHECK_INTERVAL_TICKS = 200;

    private int tickCounter = 0;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END)
        {
            return;
        }

        tickCounter++;
        if (tickCounter < CHECK_INTERVAL_TICKS)
        {
            return;
        }
        tickCounter = 0;

        if (event.getServer() == null)
        {
            return;
        }

        ServerLevel overworld = event.getServer().overworld();
        StageData stageData = StageData.get(overworld);

        // ステージ10では雷雨を永続固定する
        if (stageData.getStage() >= 10)
        {
            if (!overworld.isThundering() || !overworld.isRaining())
            {
                overworld.setWeatherParameters(0, 24000, true, true);
            }
        }

        // 自然成長が未開始、またはStage10到達済みなら何もしない
        if (!stageData.isGrowthStarted() || stageData.isMaxStage())
        {
            return;
        }

        long currentGameTime = overworld.getGameTime();

        if (currentGameTime >= stageData.getNextGrowthTick())
        {
            boolean increased = stageData.increaseStage(currentGameTime);
            if (increased)
            {
                DespairRemnantItem.announceStageChange(overworld.getServer(), stageData.getStage());
            }
        }
    }
}