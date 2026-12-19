package com.despairmod;

/**
 * ボスMob強化のStage別能力値テーブル。
 * 説明書7章の仕様に基づく：
 * - 攻撃力：Stage 10で元の10倍
 * - 最大体力：Stage 10で元の5倍
 * - 移動速度：Stage 10で元の1.5倍
 * - 防御力：Stage 10で100
 * - 防御強度：Stage 10で20
 * - ジャンプ力：Stage 10で最大3ブロック（初速 約0.75m/s）
 *
 * Stage 1〜9では、Stage 10の最大値に向けて段階的に強化される。
 * Stage 0は「追加強化なし（元の値を維持）」。
 */
public final class BossStageData
{
    private static final double[] ATTACK_MULTIPLIER = {
            1.00, 1.30, 1.70, 2.20, 2.80, 3.60, 4.60, 5.80, 7.00, 8.40, 10.00
    };

    private static final double[] MAXHEALTH_MULTIPLIER = {
            1.00, 1.15, 1.30, 1.50, 1.75, 2.00, 2.40, 2.90, 3.50, 4.20, 5.00
    };

    private static final double[] SPEED_MULTIPLIER = {
            1.00, 1.05, 1.10, 1.15, 1.20, 1.25, 1.30, 1.35, 1.40, 1.45, 1.50
    };

    private static final double[] ARMOR_VALUE = {
            0, 5, 10, 15, 25, 35, 50, 65, 80, 90, 100
    };

    private static final double[] TOUGHNESS_VALUE = {
            0, 1, 2, 3, 5, 7, 10, 13, 16, 18, 20
    };

    // 通常ジャンプのY初速は約0.42（約1.25ブロック）。
    // 3ブロック跳躍には約0.75が必要。Stage 1〜10で段階的に増加させる。
    private static final double[] JUMP_VELOCITY = {
            0.42, 0.45, 0.48, 0.52, 0.56, 0.60, 0.64, 0.67, 0.70, 0.72, 0.75
    };

    private BossStageData()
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

    public static double getJumpVelocity(int stage)
    {
        return JUMP_VELOCITY[clampStage(stage)];
    }
}
