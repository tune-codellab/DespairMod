package com.despairmod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DespairRemnantItem extends Item
{
    private static final int COOLDOWN_TICKS = 20 * 60; // 60秒

    public DespairRemnantItem(Properties properties)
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

        // サーバー側のみ処理
        if (player.getCooldowns().isOnCooldown(this))
        {
            return InteractionResultHolder.pass(stack);
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ServerLevel overworld = serverLevel.getServer().overworld();
        StageData stageData = StageData.get(overworld);

        if (stageData.isMaxStage())
        {
            // Stage10到達後は何も起きず、クールダウンも発生しない
            return InteractionResultHolder.pass(stack);
        }

        long currentGameTime = overworld.getGameTime();
        boolean increased = stageData.increaseStage(currentGameTime);

        if (increased)
        {
            stack.shrink(1);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

            // 絶望の残骸使用SE（心臓の鼓動）
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.DESPAIR_REMNANT.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);

            announceStageChange(serverLevel.getServer(), stageData.getStage());
        }

        return InteractionResultHolder.success(stack);
    }

    /**
     * Stage上昇時の通知。右クリック（本クラス）・自然成長（ServerTickHandler）の
     * どちらから呼ばれても同じ文言・挙動になるよう、共通メソッドとして公開する。
     */
    static void announceStageChange(MinecraftServer server, int stage)
    {
        net.minecraft.sounds.SoundEvent sound;
        float volume;

        if (stage >= 10)
        {
            sound = ModSounds.STAGE_10.get();
            volume = 1.0f;
        }
        else if (stage >= 8)
        {
            sound = ModSounds.STAGE_8_TO_9.get();
            // ステージ8: 0.85f, ステージ9: 0.95f
            volume = 0.85f + (stage - 8) * 0.10f;
        }
        else if (stage >= 5)
        {
            sound = ModSounds.STAGE_5_TO_7.get();
            // ステージ5: 0.65f, ステージ6: 0.72f, ステージ7: 0.80f
            volume = 0.65f + (stage - 5) * 0.075f;
        }
        else if (stage >= 2)
        {
            sound = ModSounds.STAGE_2_TO_4.get();
            // ステージ2: 0.50f, ステージ3: 0.55f, ステージ4: 0.60f
            volume = 0.50f + (stage - 2) * 0.05f;
        }
        else
        {
            sound = ModSounds.STAGE_1.get();
            volume = 1.0f;
        }

        if (stage >= 10)
        {
            Component message = Component.translatable("message.despairmod.stage_10")
                    .withStyle(ChatFormatting.RED);

            for (ServerPlayer p : server.getPlayerList().getPlayers())
            {
                p.sendSystemMessage(message);
                p.playNotifySound(sound, net.minecraft.sounds.SoundSource.MASTER, volume, 1.0f);
            }
        }
        else
        {
            Component message = Component.translatable("message.despairmod.stage_increased", stage);

            for (ServerPlayer p : server.getPlayerList().getPlayers())
            {
                p.sendSystemMessage(message);
                p.playNotifySound(sound, net.minecraft.sounds.SoundSource.MASTER, volume, 1.0f);
            }
        }
    }
}