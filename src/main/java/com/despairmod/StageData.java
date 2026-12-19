package com.despairmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class StageData extends SavedData
{
    private static final String DATA_NAME = "despairmod_stage";
    private static final int MAX_STAGE = 10;
    private static final long TICKS_PER_DAY = 24000L;
    private static final long NO_NEXT_GROWTH = -1L;

    private int stage = 0;
    private boolean growthStarted = false;
    private long nextGrowthTick = NO_NEXT_GROWTH;
    private long resetGeneration = 0L;

    public int getStage()
    {
        return stage;
    }

    public boolean isMaxStage()
    {
        return stage >= MAX_STAGE;
    }

    public boolean isGrowthStarted()
    {
        return growthStarted;
    }

    public long getNextGrowthTick()
    {
        return nextGrowthTick;
    }

    public long getResetGeneration()
    {
        return resetGeneration;
    }

    /**
     * Stageを1上昇させる共通処理。
     * 右クリック（DespairRemnantItem）、自然成長（ServerTickHandler）、
     * debug growの3箇所から呼ばれる。
     *
     * @param currentGameTime 呼び出し時点のOverworldのゲーム内tick
     * @return Stageが上昇できた場合はtrue、既に上限で何もしなかった場合はfalse
     */
    public boolean increaseStage(long currentGameTime)
    {
        if (stage >= MAX_STAGE)
        {
            return false;
        }

        int oldStage = this.stage;
        stage++;

        if (stage >= MAX_STAGE)
        {
            nextGrowthTick = NO_NEXT_GROWTH;
        }
        else if (!growthStarted)
        {
            growthStarted = true;
            nextGrowthTick = currentGameTime + TICKS_PER_DAY;
        }
        else
        {
            long intervalDays = (long) stage * 2L + 1L;
            nextGrowthTick = currentGameTime + intervalDays * TICKS_PER_DAY;
        }

        setDirty();
        StageChangeEvent.postSafely(oldStage, this.stage, this.resetGeneration);
        return true;
    }

    /**
     * デバッグ専用：Stageを任意の値に直接設定する。
     * - 現在と同じStageを指定した場合、タイマーは変更しない。
     * - Stage0を指定した場合、自然成長を未開始状態にする。
     * - Stage10を指定した場合、自然成長を停止する。
     * - Stage1〜9を指定した場合、そのStageに対応する期間でタイマーを再設定する。
     *
     * @param newStage        0〜10の範囲（呼び出し側で範囲チェック済みであること）
     * @param currentGameTime 呼び出し時点のOverworldのゲーム内tick
     */
    public void setStageDebug(int newStage, long currentGameTime)
    {
        if (newStage == this.stage)
        {
            return;
        }

        int oldStage = this.stage;
        this.stage = newStage;

        if (newStage <= 0)
        {
            this.growthStarted = false;
            this.nextGrowthTick = NO_NEXT_GROWTH;
        }
        else if (newStage >= MAX_STAGE)
        {
            this.growthStarted = true;
            this.nextGrowthTick = NO_NEXT_GROWTH;
        }
        else
        {
            this.growthStarted = true;
            long intervalDays = (long) newStage * 2L + 1L;
            this.nextGrowthTick = currentGameTime + intervalDays * TICKS_PER_DAY;
        }

        setDirty();
        StageChangeEvent.postSafely(oldStage, this.stage, this.resetGeneration);
    }

    /**
     * Stageと自然成長に関するデータを初期状態に戻し、リセット世代を1進める。
     * このメソッド自体はイベント発行を行わない。
     * 呼び出し側（HopeClusterItem / DebugCommands）が、
     * このメソッドの完了（＝例外が起きなかったこと）をもってリセット成功と判断し、
     * その後必要に応じて StageResetEvent.postSafely(...) を呼ぶこと。
     */
    public void resetAll()
    {
        this.stage = 0;
        this.growthStarted = false;
        this.nextGrowthTick = NO_NEXT_GROWTH;
        this.resetGeneration++;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag)
    {
        tag.putInt("stage", stage);
        tag.putBoolean("growthStarted", growthStarted);
        tag.putLong("nextGrowthTick", nextGrowthTick);
        tag.putLong("resetGeneration", resetGeneration);
        return tag;
    }

    public static StageData load(CompoundTag tag)
    {
        StageData data = new StageData();
        data.stage = tag.getInt("stage");
        data.growthStarted = tag.getBoolean("growthStarted");
        data.nextGrowthTick = tag.contains("nextGrowthTick") ? tag.getLong("nextGrowthTick") : NO_NEXT_GROWTH;
        data.resetGeneration = tag.contains("resetGeneration") ? tag.getLong("resetGeneration") : 0L;
        return data;
    }

    /**
     * 必ずオーバーワールドのDimensionDataStorageから取得する。
     * ネザー・エンドなど、どのディメンションで呼ばれても同じインスタンスを返す。
     */
    public static StageData get(ServerLevel level)
    {
        ServerLevel overworld = level.getServer().overworld();

        return overworld.getDataStorage().computeIfAbsent(
                StageData::load,
                StageData::new,
                DATA_NAME
        );
    }
}