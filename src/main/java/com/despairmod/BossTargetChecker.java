package com.despairmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Set;

/**
 * ボスMobの判定を行うユーティリティクラス。
 *
 * 判定条件：
 * 1. 個別登録されたMob（エンダードラゴン、ウィザー、ウォーデン、エルダーガーディアン）
 * 2. Forgeの標準ボスタグ（forge:bosses）を持つMob
 * 3. バニラ以外のMOD追加Mobで、元の最大体力が150以上のMob
 */
public final class BossTargetChecker
{
    private static final Set<EntityType<?>> WHITE_LISTED_BOSSES = buildWhiteList();

    private BossTargetChecker()
    {
    }

    private static Set<EntityType<?>> buildWhiteList()
    {
        Set<EntityType<?>> set = new HashSet<>();
        set.add(EntityType.ENDER_DRAGON);
        set.add(EntityType.WITHER);
        set.add(EntityType.WARDEN);
        set.add(EntityType.ELDER_GUARDIAN);
        return set;
    }

    /**
     * 指定されたLivingEntityがボスかどうかを判定する。
     */
    public static boolean isBoss(LivingEntity entity)
    {
        if (entity == null)
        {
            return false;
        }

        EntityType<?> type = entity.getType();

        // 1. 個別ホワイトリストに含まれているか
        if (WHITE_LISTED_BOSSES.contains(type))
        {
            return true;
        }

        // 2. Forgeボスタグ（forge:bosses）に含まれているか
        if (type.is(Tags.EntityTypes.BOSSES))
        {
            return true;
        }

        // 3. MOD追加Mobで元の最大体力が150以上か
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (key != null && !"minecraft".equals(key.getNamespace()))
        {
            double baseHealth = getOriginalOrBaseMaxHealth(entity);
            if (baseHealth >= 150.0)
            {
                return true;
            }
        }

        return false;
    }

    /**
     * 強化適用前の元の最大体力を取得する。
     * 保存済みの元体力があればそれを優先し、なければ属性のBaseValueを使用する。
     */
    private static double getOriginalOrBaseMaxHealth(LivingEntity entity)
    {
        if (MobOriginalStatsStorage.hasBaseMaxHealth(entity))
        {
            return MobOriginalStatsStorage.getBaseMaxHealth(entity);
        }

        if (entity.getAttribute(Attributes.MAX_HEALTH) != null)
        {
            return entity.getAttributeBaseValue(Attributes.MAX_HEALTH);
        }

        return entity.getMaxHealth();
    }
}
