package com.despairmod;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

public class MobEventHandler
{
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event)
    {
        if (event.getLevel().isClientSide())
        {
            return;
        }

        Entity entity = event.getEntity();

        if (!(entity instanceof LivingEntity livingEntity))
        {
            return;
        }

        boolean isBoss = BossTargetChecker.isBoss(livingEntity);
        boolean isNormalTarget = MobTargetList.isTarget(livingEntity);

        if (!isBoss && !isNormalTarget)
        {
            return;
        }

        String entityId = livingEntity.getType().getDescriptionId()
                + "/" + livingEntity.getUUID().toString().substring(0, 8);
        boolean alreadyInitialized = MobOriginalStatsStorage.isInitialized(livingEntity);

        LOGGER.info("[DespairMod-Debug] EntityJoinLevelEvent fired: entity={}, isBoss={}, alreadyInitialized={}",
                entityId, isBoss, alreadyInitialized);

        ServerLevel serverLevel = (ServerLevel) event.getLevel();
        ServerLevel overworld = serverLevel.getServer().overworld();
        StageData stageData = StageData.get(overworld);
        int currentStage = stageData.getStage();

        LOGGER.info("[DespairMod-Debug] currentStage={} (from Overworld StageData), entity={}",
                currentStage, entityId);

        if (!alreadyInitialized)
        {
            LOGGER.info("[DespairMod-Debug] isInitialized=false, saving original stats. entity={}, isBoss={}",
                    entityId, isBoss);

            MobOriginalStatsStorage.saveOriginalStatsIfAbsent(livingEntity, stageData.getResetGeneration());
            if (isBoss)
            {
                BossEnhancementApplier.applyStage(livingEntity, currentStage);
            }
            else
            {
                // ステージ5以上の場合、確率で光るエリートMobとして誕生
                // 5: 5%, 6: 6%, 7: 7%, 8: 8%, 9: 9%, 10: 10%
                boolean becomeElite = false;
                if (currentStage >= 5)
                {
                    double eliteChance = currentStage * 0.01;
                    if (livingEntity.getRandom().nextDouble() < eliteChance)
                    {
                        becomeElite = true;
                    }
                }

                if (becomeElite)
                {
                    EliteMobHelper.markAsElite(livingEntity);
                    EliteMobHelper.applyEliteStats(livingEntity);
                    LOGGER.info("[DespairMod-Debug] Elite mob spawned! entity={}, stage={}", entityId, currentStage);
                }
                else
                {
                    MobEnhancementApplier.applyStage(livingEntity, currentStage);
                }
            }
            MobOriginalStatsStorage.setAppliedStage(livingEntity, currentStage);

            // 生まれた時（新規スポーン時）に現在体力を強化後の最大値まで引き上げる
            livingEntity.setHealth(livingEntity.getMaxHealth());

            LOGGER.info("[DespairMod-Debug] initial apply done. appliedStage set to {}. health set to max ({}). entity={}",
                    currentStage, livingEntity.getMaxHealth(), entityId);
            logCurrentAttributes(livingEntity, entityId);
            return;
        }

        int appliedStage = MobOriginalStatsStorage.getAppliedStage(livingEntity);
        long savedGen = MobOriginalStatsStorage.getSavedResetGeneration(livingEntity);
        long currentGen = stageData.getResetGeneration();

        LOGGER.info("[DespairMod-Debug] isInitialized=true, savedGen={}, currentGen={}, appliedStage={}, currentStage={}, entity={}, isBoss={}",
                savedGen, currentGen, appliedStage, currentStage, entityId, isBoss);

        if (savedGen != currentGen || appliedStage != currentStage)
        {
            LOGGER.info("[DespairMod-Debug] mismatch detected (savedGen={}, currentGen={}, appliedStage={}, currentStage={}). calling applyStage({}). entity={}, isBoss={}",
                    savedGen, currentGen, appliedStage, currentStage, currentStage, entityId, isBoss);

            if (isBoss)
            {
                BossEnhancementApplier.applyStage(livingEntity, currentStage);
            }
            else if (EliteMobHelper.isElite(livingEntity))
            {
                // エリートMobは固定強化（10倍/10倍/1.5倍）を維持
                EliteMobHelper.applyEliteStats(livingEntity);
            }
            else
            {
                MobEnhancementApplier.applyStage(livingEntity, currentStage);
            }
            MobOriginalStatsStorage.setAppliedStage(livingEntity, currentStage);
            MobOriginalStatsStorage.setSavedResetGeneration(livingEntity, currentGen);

            LOGGER.info("[DespairMod-Debug] reapply done. appliedStage set to {}, resetGen set to {}. entity={}",
                    currentStage, currentGen, entityId);
            logCurrentAttributes(livingEntity, entityId);
        }
        else
        {
            LOGGER.info("[DespairMod-Debug] stage and generation match, no reapply needed. entity={}", entityId);
        }
    }

    @SubscribeEvent
    public void onStageReset(StageResetEvent event)
    {
        LOGGER.info("[DespairDiag] stage_reset_event_received generation={}", event.getGeneration());
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null)
        {
            LOGGER.warn("[DespairDiag] stage_reset_server_unavailable generation={}", event.getGeneration());
            return;
        }

        LOGGER.info("[DespairDiag] stage_reset_server_available generation={}", event.getGeneration());
        LOGGER.info("[DespairMod-Debug] StageResetEvent received. generation={}. Resetting all loaded mobs.",
                event.getGeneration());

        LOGGER.info("[DespairDiag] mob_update_begin targetStage=0 generation={}", event.getGeneration());
        boolean mobUpdateCompleted = false;
        try
        {
            MobEnhancementApplier.updateAllLoadedMobs(server, 0, event.getGeneration());
            mobUpdateCompleted = true;
        }
        catch (RuntimeException e)
        {
            LOGGER.error("[DespairDiag] mob_update_failed targetStage=0 generation={} exceptionType={} message={}",
                    event.getGeneration(), e.getClass().getName(), e.getMessage());
            throw e;
        }
        finally
        {
            LOGGER.info("[DespairDiag] mob_update_end targetStage=0 generation={} completed={}",
                    event.getGeneration(), mobUpdateCompleted);
        }

        // クライアントへStage0を同期
        com.despairmod.network.ModMessages.sendToAll(new com.despairmod.network.SyncStageS2CPacket(0));

        // リセット時は天候を晴天に戻す
        server.overworld().setWeatherParameters(60000, 0, false, false);
    }

    @SubscribeEvent
    public void onStageChange(StageChangeEvent event)
    {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null)
        {
            return;
        }

        LOGGER.info("[DespairMod-Debug] StageChangeEvent received. oldStage={}, newStage={}, generation={}. Updating all loaded mobs.",
                event.getOldStage(), event.getNewStage(), event.getGeneration());

        MobEnhancementApplier.updateAllLoadedMobs(server, event.getNewStage(), event.getGeneration());

        // クライアントへ新Stageを同期
        com.despairmod.network.ModMessages.sendToAll(new com.despairmod.network.SyncStageS2CPacket(event.getNewStage()));

        // ステージ10に到達した場合は直ちに雷雨を開始
        if (event.getNewStage() >= 10)
        {
            server.overworld().setWeatherParameters(0, 24000, true, true);
        }
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event)
    {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity == null || livingEntity.level().isClientSide())
        {
            return;
        }

        // プレイヤーによる撃破のみ対象（直近の被弾がプレイヤー、またはダメージソースがプレイヤー）
        boolean killedByPlayer = event.isRecentlyHit() || (event.getSource().getEntity() instanceof Player);
        if (!killedByPlayer)
        {
            return;
        }

        if (!(livingEntity.level() instanceof ServerLevel serverLevel))
        {
            return;
        }

        ServerLevel overworld = serverLevel.getServer().overworld();
        StageData stageData = StageData.get(overworld);
        int currentStage = stageData.getStage();

        if (currentStage <= 0)
        {
            return;
        }

        // 希望の欠片ドロップ確率：ステージ × 5%
        double chance = currentStage * 0.05;
        var random = livingEntity.getRandom();
        int dropCount = 0;

        boolean isBossOrElite = BossTargetChecker.isBoss(livingEntity) || EliteMobHelper.isElite(livingEntity);

        if (isBossOrElite)
        {
            // ボスおよびエリートMob：確定10個 + 追加抽選（現在ステージ×5%の確率で成功するたび1個追加、失敗するまで継続）
            dropCount = 10;
            while (random.nextDouble() < chance)
            {
                dropCount++;
            }

            LOGGER.info("[DespairMod-Debug] Boss or Elite mob killed by player! entity={}, isElite={}, stage={}, dropCount={}",
                    livingEntity.getType().getDescriptionId(), EliteMobHelper.isElite(livingEntity), currentStage, dropCount);
        }
        else if (MobTargetList.isTarget(livingEntity))
        {
            // 通常Mob：現在ステージ×5%の確率で1個ドロップ
            if (random.nextDouble() < chance)
            {
                dropCount = 1;
            }

            if (dropCount > 0)
            {
                LOGGER.info("[DespairMod-Debug] Target mob dropped Hope Fragment! entity={}, stage={}",
                        livingEntity.getType().getDescriptionId(), currentStage);
            }
        }

        if (dropCount > 0)
        {
            ItemStack stack = new ItemStack(ModItems.HOPE_FRAGMENT.get(), dropCount);
            ItemEntity itemEntity = new ItemEntity(
                    serverLevel,
                    livingEntity.getX(),
                    livingEntity.getY(),
                    livingEntity.getZ(),
                    stack
            );
            itemEntity.setDefaultPickUpDelay();
            event.getDrops().add(itemEntity);
        }
    }

    @SubscribeEvent
    public void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (entity != null)
        {
            EliteMobHelper.checkEliteExpiration(entity);
        }
    }

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !BossTargetChecker.isBoss(entity))
        {
            return;
        }

        if (!(entity.level() instanceof ServerLevel serverLevel))
        {
            return;
        }

        ServerLevel overworld = serverLevel.getServer().overworld();
        StageData stageData = StageData.get(overworld);
        int currentStage = stageData.getStage();

        if (currentStage > 0)
        {
            double jumpVelocity = BossStageData.getJumpVelocity(currentStage);
            entity.setDeltaMovement(entity.getDeltaMovement().x, jumpVelocity, entity.getDeltaMovement().z);
        }
    }

    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !BossTargetChecker.isBoss(entity))
        {
            return;
        }

        // ボスの大ジャンプによる自爆落下ダメージを無効化
        event.setCanceled(true);
    }

    private void logCurrentAttributes(LivingEntity entity, String entityId)
    {
        double attack = getAttributeValue(entity, Attributes.ATTACK_DAMAGE);
        double maxHealth = getAttributeValue(entity, Attributes.MAX_HEALTH);
        double speed = getAttributeValue(entity, Attributes.MOVEMENT_SPEED);
        double armor = getAttributeValue(entity, Attributes.ARMOR);
        double toughness = getAttributeValue(entity, Attributes.ARMOR_TOUGHNESS);

        LOGGER.info("[DespairMod-Debug] attributes after apply:"
                        + " attack={}, maxHealth={}, speed={}, armor={}, toughness={}, entity={}",
                attack, maxHealth, speed, armor, toughness, entityId);
    }

    private double getAttributeValue(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attribute)
    {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null)
        {
            return -1.0;
        }
        return instance.getBaseValue();
    }
}