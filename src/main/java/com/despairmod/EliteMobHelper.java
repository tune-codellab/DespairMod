package com.despairmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * ステージ5以上で低確率出現する特殊個体（光るエリートMob）の管理クラス。
 *
 * 仕様:
 * - 攻撃力: 元の値の 10倍
 * - 最大体力: 元の値の 10倍
 * - 移動速度: 元の値の 1.5倍
 * - 防御力・防具強度: 元のまま
 * - 発光エフェクト: 20分間 (24,000 tick)
 * - 発光エフェクトが切れたら消滅 (デスポーン)
 * - ドロップ: ボス判定（希望の欠片確定10個 + ステージ×5%追加抽選ループ）
 */
public final class EliteMobHelper
{
    public static final String KEY_IS_ELITE = "despairmod_is_elite";
    public static final int GLOW_DURATION_TICKS = 20 * 60 * 20; // 20分 = 24,000 tick

    private EliteMobHelper()
    {
    }

    public static boolean isElite(LivingEntity entity)
    {
        if (entity == null)
        {
            return false;
        }
        return entity.getPersistentData().getBoolean(KEY_IS_ELITE);
    }

    public static void markAsElite(LivingEntity entity)
    {
        CompoundTag tag = entity.getPersistentData();
        tag.putBoolean(KEY_IS_ELITE, true);

        // 発光エフェクトを20分付与（パーティクル非表示、アイコン非表示）
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_DURATION_TICKS, 0, false, false, true));
    }

    public static void applyEliteStats(LivingEntity entity)
    {
        // 攻撃力: 元の値の10倍
        if (MobOriginalStatsStorage.hasBaseAttack(entity))
        {
            AttributeInstance instance = entity.getAttribute(Attributes.ATTACK_DAMAGE);
            if (instance != null)
            {
                double base = MobOriginalStatsStorage.getBaseAttack(entity);
                instance.setBaseValue(base * 10.0);
            }
        }

        // 最大体力: 元の値の10倍
        if (MobOriginalStatsStorage.hasBaseMaxHealth(entity))
        {
            AttributeInstance instance = entity.getAttribute(Attributes.MAX_HEALTH);
            if (instance != null)
            {
                double base = MobOriginalStatsStorage.getBaseMaxHealth(entity);
                instance.setBaseValue(base * 10.0);
            }
        }

        // 移動速度: 元の値の1.5倍
        if (MobOriginalStatsStorage.hasBaseSpeed(entity))
        {
            AttributeInstance instance = entity.getAttribute(Attributes.MOVEMENT_SPEED);
            if (instance != null)
            {
                double base = MobOriginalStatsStorage.getBaseSpeed(entity);
                instance.setBaseValue(base * 1.5);
            }
        }
    }

    /**
     * 毎tick呼び出され、発光エフェクトが消失したエリートMobを消滅させる。
     */
    public static void checkEliteExpiration(LivingEntity entity)
    {
        if (!entity.level().isClientSide() && isElite(entity))
        {
            // 発光エフェクトが切れたら消滅
            if (!entity.hasEffect(MobEffects.GLOWING))
            {
                if (entity.level() instanceof ServerLevel serverLevel)
                {
                    serverLevel.sendParticles(ParticleTypes.POOF,
                            entity.getX(), entity.getY() + entity.getBbHeight() / 2.0, entity.getZ(),
                            20, 0.5, 0.5, 0.5, 0.05);
                }
                entity.discard();
            }
        }
    }
}
