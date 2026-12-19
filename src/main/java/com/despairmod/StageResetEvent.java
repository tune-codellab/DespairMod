package com.despairmod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import org.slf4j.Logger;

/**
 * Stageおよび自然成長のデータがリセットされたときに発行されるイベント。
 * リセット後の世代番号（resetGeneration）を持つ。
 *
 * 発行元は「希望の塊」の使用と、デバッグコマンドの
 * "/despairmod debug reset confirm" の2箇所。
 * どちらも postSafely(...) を経由することで、発行経路を統一している。
 *
 * 将来のMob強化実装時、このイベントを購読することで、
 * 現在ロード中のMobの強化解除処理を行うことを想定している。
 * 未ロードのMobについては、Mob側のPersistentDataに
 * 強化適用時の世代番号を記録しておき、ロード時に
 * StageData.getResetGeneration() と比較する方式で別途対応する想定。
 * （このクラスおよび今回の実装では、実際のMob解除処理は行わない）
 */
public class StageResetEvent extends Event
{
    private static final Logger LOGGER = LogUtils.getLogger();

    private final long generation;

    public StageResetEvent(long generation)
    {
        this.generation = generation;
    }

    public long getGeneration()
    {
        return generation;
    }

    /**
     * イベントを安全に発行する。
     * 発行処理中に例外が発生しても、ここで捕捉してログに残すのみとし、
     * 呼び出し元のリセット成功判定・アイテム消費には影響させない。
     */
    public static void postSafely(long generation)
    {
        LOGGER.info("[DespairDiag] stage_reset_event_post_begin generation={}", generation);
        try
        {
            MinecraftForge.EVENT_BUS.post(new StageResetEvent(generation));
            LOGGER.info("[DespairDiag] stage_reset_event_post_completed generation={}", generation);
        }
        catch (Exception e)
        {
            LOGGER.error("[DespairDiag] stage_reset_event_post_failed generation={}", generation, e);
        }
    }
}