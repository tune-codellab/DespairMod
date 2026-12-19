package com.despairmod;

import com.mojang.logging.LogUtils;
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
import org.slf4j.Logger;

public class HopeClusterItem extends Item
{
    private static final Logger LOGGER = LogUtils.getLogger();

    public HopeClusterItem(Properties properties)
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

        ServerLevel serverLevel = (ServerLevel) level;
        MinecraftServer server = serverLevel.getServer();
        StageData stageData;

        try
        {
            ServerLevel overworld = server.overworld();
            stageData = StageData.get(overworld);

            stageData.resetAll();
            // ここまで例外なく到達 = リセット成功
        }
        catch (Exception e)
        {
            LOGGER.error("希望の塊のリセット処理に失敗しました", e);
            player.sendSystemMessage(Component.translatable("message.despairmod.hope_cluster.reset_failed"));
            return InteractionResultHolder.fail(stack);
        }

        // リセット成功が確定したので、ここでアイテムを消費する
        stack.shrink(1);

        // 希望の塊使用SE（澄んだ高音の鐘）
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.HOPE_CLUSTER.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);

        // イベント発行（失敗してもリセット成功・消費済みの事実は変わらない）
        StageResetEvent.postSafely(stageData.getResetGeneration());

        // 全プレイヤーに成功通知
        announceReset(server);

        return InteractionResultHolder.success(stack);
    }

    private void announceReset(MinecraftServer server)
    {
        Component message = Component.translatable("message.despairmod.hope_cluster.reset_succeeded")
                .withStyle(ChatFormatting.YELLOW);

        for (ServerPlayer p : server.getPlayerList().getPlayers())
        {
            p.sendSystemMessage(message);
        }
    }
}