package com.despairmod;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 保存済みの元能力値（MobOriginalStatsStorage）を基準に、
 * 現在のStageに応じたボス専用の能力値を適用する。
 *
 * 原則：
 * - 必ず「保存済みの元の値」から計算し、結果をsetBaseValueで上書きする（重複適用防止）。
 * - 属性が存在しないMobには、その属性の適用処理自体を行わない。
 * - 防御力・防具強度は、Stage0の場合は保存済みの元の値に明示的に戻す。
 * - 最大体力の変更後も、変更前の体力割合を維持する。
 * - MobOriginalStatsStorageに保存されている元能力値（NBT）は一切変更しない。
 */
public final class BossEnhancementApplier
{
    private BossEnhancementApplier()
    {
    }

    public static void applyStage(LivingEntity entity, int stage)
    {
        applyAttack(entity, stage);
        applyMaxHealth(entity, stage);
        applySpeed(entity, stage);
        // ボスは防御力・防御強度を強化しない（元能力値を維持・復元）
        restoreArmorToBase(entity);
        restoreToughnessToBase(entity);
    }

    private static void applyAttack(LivingEntity entity, int stage)
    {
        if (!MobOriginalStatsStorage.hasBaseAttack(entity))
        {
            return;
        }

        AttributeInstance instance = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (instance == null)
        {
            return;
        }

        double base = MobOriginalStatsStorage.getBaseAttack(entity);
        double multiplier = BossStageData.getAttackMultiplier(stage);
        instance.setBaseValue(base * multiplier);
    }

    private static void applyMaxHealth(LivingEntity entity, int stage)
    {
        if (!MobOriginalStatsStorage.hasBaseMaxHealth(entity))
        {
            return;
        }

        AttributeInstance instance = entity.getAttribute(Attributes.MAX_HEALTH);
        if (instance == null)
        {
            return;
        }

        float currentHealth = entity.getHealth();
        float previousMaxHealth = entity.getMaxHealth();
        double base = MobOriginalStatsStorage.getBaseMaxHealth(entity);
        double multiplier = BossStageData.getMaxHealthMultiplier(stage);
        instance.setBaseValue(base * multiplier);

        float newMaxHealth = entity.getMaxHealth();
        if (currentHealth == 0.0F)
        {
            entity.setHealth(0.0F);
            return;
        }

        if (!Float.isFinite(currentHealth) || currentHealth < 0.0F
                || !Float.isFinite(previousMaxHealth) || previousMaxHealth <= 0.0F
                || !Float.isFinite(newMaxHealth) || newMaxHealth <= 0.0F)
        {
            return;
        }

        float healthRatio = currentHealth / previousMaxHealth;
        if (!Float.isFinite(healthRatio) || healthRatio < 0.0F)
        {
            return;
        }

        float newHealth = newMaxHealth * healthRatio;
        if (!Float.isFinite(newHealth))
        {
            return;
        }

        entity.setHealth(Math.min(newHealth, newMaxHealth));
    }

    private static void applySpeed(LivingEntity entity, int stage)
    {
        if (!MobOriginalStatsStorage.hasBaseSpeed(entity))
        {
            return;
        }

        AttributeInstance instance = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (instance == null)
        {
            return;
        }

        double base = MobOriginalStatsStorage.getBaseSpeed(entity);
        double multiplier = BossStageData.getSpeedMultiplier(stage);
        instance.setBaseValue(base * multiplier);
    }

    private static void applyArmorAndToughness(LivingEntity entity, int stage)
    {
        if (stage <= 0)
        {
            restoreArmorToBase(entity);
            restoreToughnessToBase(entity);
            return;
        }

        if (MobOriginalStatsStorage.hasBaseArmor(entity))
        {
            AttributeInstance armorInstance = entity.getAttribute(Attributes.ARMOR);
            if (armorInstance != null)
            {
                double targetArmor = BossStageData.getArmorValue(stage);
                armorInstance.setBaseValue(targetArmor);
            }
        }

        if (MobOriginalStatsStorage.hasBaseToughness(entity))
        {
            AttributeInstance toughnessInstance = entity.getAttribute(Attributes.ARMOR_TOUGHNESS);
            if (toughnessInstance != null)
            {
                double targetToughness = BossStageData.getToughnessValue(stage);
                toughnessInstance.setBaseValue(targetToughness);
            }
        }
    }

    private static void restoreArmorToBase(LivingEntity entity)
    {
        if (!MobOriginalStatsStorage.hasBaseArmor(entity))
        {
            return;
        }

        AttributeInstance armorInstance = entity.getAttribute(Attributes.ARMOR);
        if (armorInstance == null)
        {
            return;
        }

        double base = MobOriginalStatsStorage.getBaseArmor(entity);
        armorInstance.setBaseValue(base);
    }

    private static void restoreToughnessToBase(LivingEntity entity)
    {
        if (!MobOriginalStatsStorage.hasBaseToughness(entity))
        {
            return;
        }

        AttributeInstance toughnessInstance = entity.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (toughnessInstance == null)
        {
            return;
        }

        double base = MobOriginalStatsStorage.getBaseToughness(entity);
        toughnessInstance.setBaseValue(base);
    }
}
