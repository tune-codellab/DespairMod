package com.despairmod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import org.slf4j.Logger;

/**
 * Stageが変更（上昇またはデバッグ設定）されたときに発行されるイベント。
 * 変更前のStage（oldStage）、変更後のStage（newStage）、現在のリセット世代（generation）を持つ。
 *
 * 発行元は以下のStage変更経路：
 * - 絶望の残骸（DespairRemnantItem）
 * - 自然成長（ServerTickHandler）
 * - デバッグコマンド（DebugCommands の grow / stage）
 * これらすべてが StageData.increaseStage(...) または StageData.setStageDebug(...) を呼び出すため、
 * その内部から postSafely(...) を経由して発行される。
 */
public class StageChangeEvent extends Event
{
    private static final Logger LOGGER = LogUtils.getLogger();

    private final int oldStage;
    private final int newStage;
    private final long generation;

    public StageChangeEvent(int oldStage, int newStage, long generation)
    {
        this.oldStage = oldStage;
        this.newStage = newStage;
        this.generation = generation;
    }

    public int getOldStage()
    {
        return oldStage;
    }

    public int getNewStage()
    {
        return newStage;
    }

    public long getGeneration()
    {
        return generation;
    }

    /**
     * イベントを安全に発行する。
     * 発行処理中に例外が発生しても、ここで捕捉してログに残すのみとし、
     * 呼び出し元のStage変更処理には影響させない。
     */
    public static void postSafely(int oldStage, int newStage, long generation)
    {
        try
        {
            MinecraftForge.EVENT_BUS.post(new StageChangeEvent(oldStage, newStage, generation));
        }
        catch (Exception e)
        {
            LOGGER.error("StageChangeEventの発行中にエラーが発生しました", e);
        }
    }
}
