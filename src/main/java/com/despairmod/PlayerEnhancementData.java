package com.despairmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * プレイヤーの希望の欠片による強化データを管理するクラス。
 *
 * 強化セット（各最大1000回）：
 * - セットA：攻撃力+0.3、採掘速度+0.1
 * - セットB：防御力+0.5、防御強度+0.1
 * - セットC：移動速度+0.1%（上限：通常の2倍）、ジャンプ力+0.003ブロック（上限：3ブロック）
 * - セットD：最大体力+0.5ハート（+1.0 HP）、体力回復+0.01（1秒ごと）
 */
public final class PlayerEnhancementData
{
    public static final int MAX_COUNT = 1000;

    private static final String ROOT_TAG = "despairmod_enhancements";
    private static final String KEY_A = "count_a";
    private static final String KEY_B = "count_b";
    private static final String KEY_C = "count_c";
    private static final String KEY_D = "count_d";

    private static final UUID UUID_ATTACK = UUID.fromString("d359a101-7001-4b10-9111-000000000001");
    private static final UUID UUID_ARMOR = UUID.fromString("d359a101-7001-4b10-9111-000000000002");
    private static final UUID UUID_TOUGHNESS = UUID.fromString("d359a101-7001-4b10-9111-000000000003");
    private static final UUID UUID_SPEED = UUID.fromString("d359a101-7001-4b10-9111-000000000004");
    private static final UUID UUID_MAX_HEALTH = UUID.fromString("d359a101-7001-4b10-9111-000000000005");

    private PlayerEnhancementData()
    {
    }

    private static CompoundTag getEnhancementTag(Player player)
    {
        CompoundTag persistent = player.getPersistentData();
        CompoundTag playerPersisted = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        if (!playerPersisted.contains(ROOT_TAG))
        {
            playerPersisted.put(ROOT_TAG, new CompoundTag());
            persistent.put(Player.PERSISTED_NBT_TAG, playerPersisted);
        }
        return playerPersisted.getCompound(ROOT_TAG);
    }

    public static int getCountA(Player player)
    {
        return getEnhancementTag(player).getInt(KEY_A);
    }

    public static int getCountB(Player player)
    {
        return getEnhancementTag(player).getInt(KEY_B);
    }

    public static int getCountC(Player player)
    {
        return getEnhancementTag(player).getInt(KEY_C);
    }

    public static int getCountD(Player player)
    {
        return getEnhancementTag(player).getInt(KEY_D);
    }

    public static void setCountA(Player player, int count)
    {
        getEnhancementTag(player).putInt(KEY_A, Math.min(MAX_COUNT, Math.max(0, count)));
    }

    public static void setCountB(Player player, int count)
    {
        getEnhancementTag(player).putInt(KEY_B, Math.min(MAX_COUNT, Math.max(0, count)));
    }

    public static void setCountC(Player player, int count)
    {
        getEnhancementTag(player).putInt(KEY_C, Math.min(MAX_COUNT, Math.max(0, count)));
    }

    public static void setCountD(Player player, int count)
    {
        getEnhancementTag(player).putInt(KEY_D, Math.min(MAX_COUNT, Math.max(0, count)));
    }

    public static boolean isMaxed(Player player)
    {
        return getCountA(player) >= MAX_COUNT
                && getCountB(player) >= MAX_COUNT
                && getCountC(player) >= MAX_COUNT
                && getCountD(player) >= MAX_COUNT;
    }

    public static List<Character> getAvailableSets(Player player)
    {
        List<Character> list = new ArrayList<>(4);
        if (getCountA(player) < MAX_COUNT)
        {
            list.add('A');
        }
        if (getCountB(player) < MAX_COUNT)
        {
            list.add('B');
        }
        if (getCountC(player) < MAX_COUNT)
        {
            list.add('C');
        }
        if (getCountD(player) < MAX_COUNT)
        {
            list.add('D');
        }
        return list;
    }

    /**
     * すべての強化データをリセットする（死亡時用）。
     */
    public static void resetAll(Player player)
    {
        setCountA(player, 0);
        setCountB(player, 0);
        setCountC(player, 0);
        setCountD(player, 0);
        applyAttributes(player);
    }

    /**
     * 保存されている強化カウントに基づいて、プレイヤーの属性（Modifier）を適用・更新する。
     */
    public static void applyAttributes(Player player)
    {
        int countA = getCountA(player);
        int countB = getCountB(player);
        int countC = getCountC(player);
        int countD = getCountD(player);

        // セットA：攻撃力 (+0.3 * countA = 1回につき基本素手攻撃力1.0の+30%)
        applyModifier(player, Attributes.ATTACK_DAMAGE, UUID_ATTACK, "DespairMod Attack Bonus",
                countA * 0.3, AttributeModifier.Operation.ADDITION);

        // セットB：防御力 (+0.5 * countB)
        applyModifier(player, Attributes.ARMOR, UUID_ARMOR, "DespairMod Armor Bonus",
                countB * 0.5, AttributeModifier.Operation.ADDITION);

        // セットB：防御強度 (+0.1 * countB)
        applyModifier(player, Attributes.ARMOR_TOUGHNESS, UUID_TOUGHNESS, "DespairMod Toughness Bonus",
                countB * 0.1, AttributeModifier.Operation.ADDITION);

        // セットC：移動速度 (+0.1% * countC, 上限+100% = 通常の2倍)
        double speedBonus = Math.min(countC * 0.001, 1.0);
        applyModifier(player, Attributes.MOVEMENT_SPEED, UUID_SPEED, "DespairMod Speed Bonus",
                speedBonus, AttributeModifier.Operation.MULTIPLY_BASE);

        // セットD：最大体力 (+0.5ハート = +1.0 HP * countD)
        applyModifier(player, Attributes.MAX_HEALTH, UUID_MAX_HEALTH, "DespairMod Max Health Bonus",
                countD * 1.0, AttributeModifier.Operation.ADDITION);
    }

    private static void applyModifier(Player player, net.minecraft.world.entity.ai.attributes.Attribute attribute,
                                     UUID uuid, String name, double value, AttributeModifier.Operation operation)
    {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null)
        {
            return;
        }

        instance.removeModifier(uuid);
        if (value > 0.0)
        {
            instance.addPermanentModifier(new AttributeModifier(uuid, name, value, operation));
        }
    }
}
