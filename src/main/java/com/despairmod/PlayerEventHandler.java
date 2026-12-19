package com.despairmod;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * プレイヤー強化の非属性効果（採掘速度、ジャンプ力、自然回復）および
 * ログイン・リスポーン時の属性再適用を管理するイベントハンドラー。
 */
public class PlayerEventHandler
{
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event)
    {
        Player player = event.getEntity();
        if (player == null)
        {
            return;
        }

        int countA = PlayerEnhancementData.getCountA(player);
        if (countA > 0)
        {
            // 採掘速度 +0.1 * countA
            float bonus = (float) (countA * 0.1);
            event.setNewSpeed(event.getOriginalSpeed() + bonus);
        }
    }

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event)
    {
        if (!(event.getEntity() instanceof Player player))
        {
            return;
        }

        int countC = PlayerEnhancementData.getCountC(player);
        if (countC <= 0)
        {
            return;
        }

        // 通常ジャンプのY初速は約0.42（約1.25ブロック）。
        // 3ブロック到達には約0.75が必要（差分 +0.33）。
        // 1000回で最大3ブロックに達するように段階加算。
        double bonusVelocity = Math.min((double) countC * 0.00033, 0.33);
        double targetVelocity = 0.42 + bonusVelocity;

        player.setDeltaMovement(player.getDeltaMovement().x, targetVelocity, player.getDeltaMovement().z);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide())
        {
            return;
        }

        // 20tick（1秒）に1回判定
        if (event.player.tickCount % 20 != 0)
        {
            return;
        }

        int countD = PlayerEnhancementData.getCountD(event.player);
        if (countD > 0 && event.player.getHealth() < event.player.getMaxHealth())
        {
            // 体力回復 +0.01 * countD（最大1000回で毎秒10.0回復）
            float healAmount = (float) (countD * 0.01);
            event.player.heal(healAmount);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
        {
            PlayerEnhancementData.applyAttributes(player);
            syncPlayerEnhancements(player);

            ServerLevel overworld = player.server.overworld();
            StageData stageData = StageData.get(overworld);
            com.despairmod.network.ModMessages.sendToPlayer(
                    new com.despairmod.network.SyncStageS2CPacket(stageData.getStage()),
                    player
            );
        }
    }

    public static void syncPlayerEnhancements(ServerPlayer player)
    {
        com.despairmod.network.ModMessages.sendToPlayer(
                new com.despairmod.network.SyncPlayerEnhancementsS2CPacket(
                        PlayerEnhancementData.getCountA(player),
                        PlayerEnhancementData.getCountB(player),
                        PlayerEnhancementData.getCountC(player),
                        PlayerEnhancementData.getCountD(player)
                ),
                player
        );
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event)
    {
        PlayerEnhancementData.applyAttributes(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player)
        {
            syncPlayerEnhancements(player);
            ServerLevel overworld = player.server.overworld();
            com.despairmod.network.ModMessages.sendToPlayer(
                    new com.despairmod.network.SyncStageS2CPacket(StageData.get(overworld).getStage()),
                    player
            );
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event)
    {
        PlayerEnhancementData.applyAttributes(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player)
        {
            syncPlayerEnhancements(player);
            ServerLevel overworld = player.server.overworld();
            com.despairmod.network.ModMessages.sendToPlayer(
                    new com.despairmod.network.SyncStageS2CPacket(StageData.get(overworld).getStage()),
                    player
            );
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event)
    {
        if (!(event.getEntity() instanceof ServerPlayer player))
        {
            return;
        }

        ServerLevel overworld = player.server.overworld();
        StageData stageData = StageData.get(overworld);
        int currentStage = stageData.getStage();
        boolean resetEligible = currentStage >= 1 && currentStage <= 9;

        LOGGER.info("[DespairDiag] player_death playerUuid={} stage={} stageResetEligible={}",
                player.getUUID(), currentStage, resetEligible);

        // ステージ0：何もしない（強化維持）
        if (currentStage <= 0)
        {
            LOGGER.info("[DespairDiag] player_death_reset_skipped playerUuid={} reason=stage_not_positive stage={}",
                    player.getUUID(), currentStage);
            return;
        }

        if (currentStage >= 1 && currentStage <= 9)
        {
            // ステージ1〜9：プレイヤー強化リセット、ステージ0に戻す、Mob強化リセット、自然成長未開始
            PlayerEnhancementData.resetAll(player);
            syncPlayerEnhancements(player);
            LOGGER.info("[DespairDiag] stage_reset_before playerUuid={} stage={} generation={}",
                    player.getUUID(), stageData.getStage(), stageData.getResetGeneration());
            stageData.resetAll();
            LOGGER.info("[DespairDiag] stage_reset_after playerUuid={} stage={} generation={}",
                    player.getUUID(), stageData.getStage(), stageData.getResetGeneration());
            LOGGER.info("[DespairDiag] stage_reset_event_call_begin playerUuid={} stage={} generation={}",
                    player.getUUID(), stageData.getStage(), stageData.getResetGeneration());
            StageResetEvent.postSafely(stageData.getResetGeneration());
            LOGGER.info("[DespairDiag] stage_reset_event_call_returned playerUuid={} stage={} generation={}",
                    player.getUUID(), stageData.getStage(), stageData.getResetGeneration());

            Component message = Component.translatable("message.despairmod.death.stage_reset", player.getDisplayName())
                    .withStyle(ChatFormatting.YELLOW);
            for (ServerPlayer p : player.server.getPlayerList().getPlayers())
            {
                p.sendSystemMessage(message);
            }
        }
        else if (currentStage >= 10)
        {
            LOGGER.info("[DespairDiag] player_death_stage_reset_skipped playerUuid={} reason=stage_10_or_higher stage={}",
                    player.getUUID(), currentStage);
            // ステージ10：プレイヤー強化だけリセット。ステージ10・Mob強化・雷雨は永続
            PlayerEnhancementData.resetAll(player);
            syncPlayerEnhancements(player);

            Component message = Component.translatable("message.despairmod.death.stage_persists", player.getDisplayName())
                    .withStyle(ChatFormatting.RED);
            for (ServerPlayer p : player.server.getPlayerList().getPlayers())
            {
                p.sendSystemMessage(message);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event)
    {
        if (event.isWasDeath())
        {
            // 死亡リスポーン時、新プレイヤーエンティティに属性を再適用
            PlayerEnhancementData.applyAttributes(event.getEntity());
            if (event.getEntity() instanceof ServerPlayer serverPlayer)
            {
                syncPlayerEnhancements(serverPlayer);
                ServerLevel overworld = serverPlayer.server.overworld();
                com.despairmod.network.ModMessages.sendToPlayer(
                        new com.despairmod.network.SyncStageS2CPacket(StageData.get(overworld).getStage()),
                        serverPlayer
                );
            }
        }
    }
}
