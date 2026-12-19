package com.despairmod;

/**
 * 通常Mob強化のStage別能力値テーブル。
 * 攻撃力・最大体力・移動速度は元の値に対する倍率、
 * 防御力・防具強度はStageごとの目標値（倍率ではない）を表す。
 *
 * Stage0は「追加強化なし」を意味し、倍率1.00・防御目標値0は
 * 「元の値を維持する」という扱いであり、元の防御値を0で
 * 上書きすることを意味しない（呼び出し側で判定する）。
 *
 * ボスMob専用のテーブルは別クラスで扱うため、ここには含めない。
 */
public final class MobStageData
{
    private static final double[] ATTACK_MULTIPLIER = {
            1.00, 1.15, 1.30, 1.50, 1.75, 2.00, 2.40, 2.90, 3.50, 4.20, 5.00
    };

    private static final double[] MAXHEALTH_MULTIPLIER = {
            1.00, 1.15, 1.30, 1.50, 1.75, 2.00, 2.40, 2.90, 3.50, 4.20, 5.00
    };

    private static final double[] SPEED_MULTIPLIER = {
            1.00, 1.05, 1.10, 1.15, 1.20, 1.30, 1.40, 1.50, 1.65, 1.80, 2.00
    };

    private static final double[] ARMOR_VALUE = {
            0, 1, 2, 3, 4, 6, 8, 11, 14, 17, 20
    };

    private static final double[] TOUGHNESS_VALUE = {
            0, 0.5, 1, 1.5, 2, 3, 4, 5, 6.5, 8, 10
    };

    private MobStageData()
    {
    }

    private static int clampStage(int stage)
    {
        if (stage < 0)
        {
            return 0;
        }
        if (stage > 10)
        {
            return 10;
        }
        return stage;
    }

    public static double getAttackMultiplier(int stage)
    {
        return ATTACK_MULTIPLIER[clampStage(stage)];
    }

    public static double getMaxHealthMultiplier(int stage)
    {
        return MAXHEALTH_MULTIPLIER[clampStage(stage)];
    }

    public static double getSpeedMultiplier(int stage)
    {
        return SPEED_MULTIPLIER[clampStage(stage)];
    }

    public static double getArmorValue(int stage)
    {
        return ARMOR_VALUE[clampStage(stage)];
    }

    public static double getToughnessValue(int stage)
    {
        return TOUGHNESS_VALUE[clampStage(stage)];
    }
}