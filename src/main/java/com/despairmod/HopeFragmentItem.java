package com.despairmod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class HopeFragmentItem extends Item
{
    public HopeFragmentItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide())
        {
            return InteractionResultHolder.success(stack);
        }

        // 全セット（A〜D）が1000回に達しているかチェック
        if (PlayerEnhancementData.isMaxed(player))
        {
            player.sendSystemMessage(Component.translatable("message.despairmod.hope_fragment.maxed")
                    .withStyle(ChatFormatting.GOLD));
            return InteractionResultHolder.pass(stack);
        }

        List<Character> availableSets = PlayerEnhancementData.getAvailableSets(player);
        if (availableSets.isEmpty())
        {
            return InteractionResultHolder.pass(stack);
        }

        // 未完成のセットからランダムに1つ選択
        int index = player.getRandom().nextInt(availableSets.size());
        char selectedSet = availableSets.get(index);

        MutableComponent message;
        switch (selectedSet)
        {
            case 'A':
            {
                int newCount = PlayerEnhancementData.getCountA(player) + 1;
                PlayerEnhancementData.setCountA(player, newCount);
                message = Component.translatable("message.despairmod.hope_fragment.enhanced_a", newCount);
                break;
            }
            case 'B':
            {
                int newCount = PlayerEnhancementData.getCountB(player) + 1;
                PlayerEnhancementData.setCountB(player, newCount);
                message = Component.translatable("message.despairmod.hope_fragment.enhanced_b", newCount);
                break;
            }
            case 'C':
            {
                int newCount = PlayerEnhancementData.getCountC(player) + 1;
                PlayerEnhancementData.setCountC(player, newCount);
                message = Component.translatable("message.despairmod.hope_fragment.enhanced_c", newCount);
                break;
            }
            case 'D':
            {
                int newCount = PlayerEnhancementData.getCountD(player) + 1;
                PlayerEnhancementData.setCountD(player, newCount);
                message = Component.translatable("message.despairmod.hope_fragment.enhanced_d", newCount);
                break;
            }
            default:
                return InteractionResultHolder.pass(stack);
        }

        // 属性を再計算・適用
        PlayerEnhancementData.applyAttributes(player);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
        {
            PlayerEventHandler.syncPlayerEnhancements(serverPlayer);
        }

        // アイテムを1個消費
        stack.shrink(1);

        // 通知と効果音
        player.sendSystemMessage(message.withStyle(ChatFormatting.AQUA));
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.5f);

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
