package com.despairmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 対象Mobの元能力値をPersistentData(NBT)へ保存・読込するユーティリティ。
 *
 * 保存ルール：
 * - 属性が存在する場合のみ、そのキーを書き込む。属性が存在しない場合、
 *   キー自体を作成しない（番兵値は使わない）。
 * - 元能力値は一度だけ保存し、以後は上書きしない。
 *   初期化済みかどうかは despairmod_applied_stage キーの存在で判定する。
 * - despairmod_applied_stage は、他のすべての保存処理が完了した後、
 *   最後に書き込む。これにより、保存処理が途中で失敗した場合に
 *   「初期化済み」と誤認することを防ぐ。
 *
 * Phase2で追加：
 * - 保存済みの元能力値を読み取るgetter群（hasXxx / getXxx）。
 * - 適用済みStageを更新するsetAppliedStage（強化適用後に呼ぶ）。
 *   これはdespairmod_base_*を一切変更しないため、
 *   「元能力値の上書き禁止」の原則には抵触しない。
 */
public final class MobOriginalStatsStorage
{
    private static final String KEY_BASE_ATTACK = "despairmod_base_attack";
    private static final String KEY_BASE_MAXHEALTH = "despairmod_base_maxhealth";
    private static final String KEY_BASE_SPEED = "despairmod_base_speed";
    private static final String KEY_BASE_ARMOR = "despairmod_base_armor";
    private static final String KEY_BASE_TOUGHNESS = "despairmod_base_toughness";
    private static final String KEY_APPLIED_STAGE = "despairmod_applied_stage";
    private static final String KEY_RESET_GENERATION = "despairmod_reset_generation";

    private MobOriginalStatsStorage()
    {
    }

    /**
     * このMobが既に元能力値を保存済みかどうかを判定する。
     * despairmod_applied_stage キーの存在をもって判定する
     * （専用の初期化済みフラグは使わない）。
     */
    public static boolean isInitialized(LivingEntity entity)
    {
        CompoundTag tag = entity.getPersistentData();
        return tag.contains(KEY_APPLIED_STAGE);
    }

    /**
     * 現在の属性値を「元能力値」としてPersistentDataに保存する。
     * 既に初期化済みの場合は何もしない（呼び出し側でisInitialized()を
     * 確認済みであることを前提とするが、念のためここでも二重に確認する）。
     * 属性が存在しない場合は、そのキーを書き込まない。
     *
     * @param entity           対象のMob
     * @param resetGeneration  保存時点のStageDataのリセット世代
     */
    public static void saveOriginalStatsIfAbsent(LivingEntity entity, long resetGeneration)
    {
        if (isInitialized(entity))
        {
            return;
        }

        CompoundTag tag = entity.getPersistentData();

        saveAttributeIfPresent(entity, Attributes.ATTACK_DAMAGE, tag, KEY_BASE_ATTACK);
        saveAttributeIfPresent(entity, Attributes.MAX_HEALTH, tag, KEY_BASE_MAXHEALTH);
        saveAttributeIfPresent(entity, Attributes.MOVEMENT_SPEED, tag, KEY_BASE_SPEED);
        saveAttributeIfPresent(entity, Attributes.ARMOR, tag, KEY_BASE_ARMOR);
        saveAttributeIfPresent(entity, Attributes.ARMOR_TOUGHNESS, tag, KEY_BASE_TOUGHNESS);

        tag.putLong(KEY_RESET_GENERATION, resetGeneration);

        // 他のすべての保存が完了した最後に書き込む。
        // Phase1時点では「まだ強化は適用していない」という意味を持たせ、0を保存する。
        tag.putInt(KEY_APPLIED_STAGE, 0);
    }

    private static void saveAttributeIfPresent(LivingEntity entity, Attribute attribute, CompoundTag tag, String key)
    {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null)
        {
            tag.putDouble(key, instance.getBaseValue());
        }
        // 属性が存在しない場合、キー自体を書き込まない
    }

    // ===== Phase2で追加：読み取り用メソッド =====

    public static boolean hasBaseAttack(LivingEntity entity)
    {
        return entity.getPersistentData().contains(KEY_BASE_ATTACK);
    }

    public static double getBaseAttack(LivingEntity entity)
    {
        return entity.getPersistentData().getDouble(KEY_BASE_ATTACK);
    }

    public static boolean hasBaseMaxHealth(LivingEntity entity)
    {
        return entity.getPersistentData().contains(KEY_BASE_MAXHEALTH);
    }

    public static double getBaseMaxHealth(LivingEntity entity)
    {
        return entity.getPersistentData().getDouble(KEY_BASE_MAXHEALTH);
    }

    public static boolean hasBaseSpeed(LivingEntity entity)
    {
        return entity.getPersistentData().contains(KEY_BASE_SPEED);
    }

    public static double getBaseSpeed(LivingEntity entity)
    {
        return entity.getPersistentData().getDouble(KEY_BASE_SPEED);
    }

    public static boolean hasBaseArmor(LivingEntity entity)
    {
        return entity.getPersistentData().contains(KEY_BASE_ARMOR);
    }

    public static double getBaseArmor(LivingEntity entity)
    {
        return entity.getPersistentData().getDouble(KEY_BASE_ARMOR);
    }

    public static boolean hasBaseToughness(LivingEntity entity)
    {
        return entity.getPersistentData().contains(KEY_BASE_TOUGHNESS);
    }

    public static double getBaseToughness(LivingEntity entity)
    {
        return entity.getPersistentData().getDouble(KEY_BASE_TOUGHNESS);
    }

    public static int getAppliedStage(LivingEntity entity)
    {
        return entity.getPersistentData().getInt(KEY_APPLIED_STAGE);
    }

    public static long getSavedResetGeneration(LivingEntity entity)
    {
        return entity.getPersistentData().getLong(KEY_RESET_GENERATION);
    }

    /**
     * 強化適用後、適用済みStageを更新する。
     * despairmod_base_* は一切変更しないため、元能力値の上書き禁止の
     * 原則には抵触しない。
     */
    public static void setAppliedStage(LivingEntity entity, int stage)
    {
        entity.getPersistentData().putInt(KEY_APPLIED_STAGE, stage);
    }

    /**
     * リセット時やロード時の同期処理において、適用済みリセット世代を更新する。
     * despairmod_base_* は一切変更しないため、元能力値の上書き禁止の
     * 原則には抵触しない。
     */
    public static void setSavedResetGeneration(LivingEntity entity, long generation)
    {
        entity.getPersistentData().putLong(KEY_RESET_GENERATION, generation);
    }
}