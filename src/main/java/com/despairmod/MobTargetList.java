package com.despairmod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Set;

/**
 * 通常Mob強化の対象となるEntityTypeの明示的な許可リスト。
 * instanceofによるサブクラスの自動包含やMobCategoryによる判定は行わない。
 * このリストに登録されていないMobは、将来追加されるMobを含め、
 * 自動的には対象にならない。
 *
 * Minecraft 1.20.1には存在しない可能性があるMob（bogged, breeze, creaking）は、
 * EntityTypeの定数を直接参照せず、ResourceLocationによるレジストリ検索で
 * 存在確認を行う。検索対象はこの3つのIDのみに限定し、
 * それ以外の未知のMOD製MobやバニラMobを自動的に対象へ含めることはしない。
 */
public final class MobTargetList
{
    private static final String[] OPTIONAL_FUTURE_MOB_IDS = {
            "minecraft:bogged",
            "minecraft:breeze",
            "minecraft:creaking"
    };

    private static final Set<EntityType<?>> TARGET_TYPES = buildTargetTypes();

    private MobTargetList()
    {
    }

    private static Set<EntityType<?>> buildTargetTypes()
    {
        Set<EntityType<?>> set = new HashSet<>();

        // 敵対Mob
        set.add(EntityType.ZOMBIE);
        set.add(EntityType.SKELETON);
        set.add(EntityType.CREEPER);
        set.add(EntityType.SPIDER);
        set.add(EntityType.CAVE_SPIDER);
        set.add(EntityType.HUSK);
        set.add(EntityType.STRAY);
        set.add(EntityType.DROWNED);
        set.add(EntityType.WITCH);
        set.add(EntityType.SILVERFISH);
        set.add(EntityType.ENDERMITE);
        set.add(EntityType.BLAZE);
        set.add(EntityType.GHAST);
        set.add(EntityType.MAGMA_CUBE);
        set.add(EntityType.SLIME);
        set.add(EntityType.VEX);
        set.add(EntityType.VINDICATOR);
        set.add(EntityType.EVOKER);
        set.add(EntityType.ILLUSIONER);
        set.add(EntityType.PILLAGER);
        set.add(EntityType.RAVAGER);
        set.add(EntityType.PHANTOM);
        set.add(EntityType.SHULKER);
        set.add(EntityType.WITHER_SKELETON);
        set.add(EntityType.ZOGLIN);

        // 中立・半中立Mob
        set.add(EntityType.ENDERMAN);
        set.add(EntityType.POLAR_BEAR);
        set.add(EntityType.BEE);
        set.add(EntityType.ZOMBIFIED_PIGLIN);
        set.add(EntityType.PIGLIN);
        set.add(EntityType.PIGLIN_BRUTE);
        set.add(EntityType.HOGLIN);

        // 村人由来だが対象とするMob
        set.add(EntityType.ZOMBIE_VILLAGER);

        // 例外的に対象とするMob
        set.add(EntityType.IRON_GOLEM);

        // 通常Mob強化の対象（ElderGuardianは除く）
        set.add(EntityType.GUARDIAN);

        // 1.20.1に存在するか不確実なMobを、レジストリ検索で安全に追加する。
        // 限定した3つのIDのみを確認し、見つかった場合のみ追加する。
        // 1.20.1のバニラ環境では、通常これらは見つからず、何も追加されない。
        for (String id : OPTIONAL_FUTURE_MOB_IDS)
        {
            ResourceLocation loc = new ResourceLocation(id);
            if (ForgeRegistries.ENTITY_TYPES.containsKey(loc))
            {
                EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(loc);
                if (type != null)
                {
                    set.add(type);
                }
            }
        }

        return set;
    }

    /**
     * 指定されたEntityが通常Mob強化の対象かどうかを判定する。
     * 判定はEntityTypeの完全一致のみで行い、サブクラス関係は考慮しない。
     */
    public static boolean isTarget(Entity entity)
    {
        return TARGET_TYPES.contains(entity.getType());
    }
}