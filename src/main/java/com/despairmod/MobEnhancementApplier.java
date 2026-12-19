package com.despairmod;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * 保存済みの元能力値（MobOriginalStatsStorage）を基準に、
 * 現在のStageに応じた能力値をMobへ適用する。
 *
 * 原則：
 * - 必ず「保存済みの元の値」から計算し、結果をsetBaseValueで上書きする
 *   （現在値に対する加算・乗算は行わない）。これにより重複適用を防ぐ。
 * - 属性が存在しないMobには、その属性の適用処理自体を行わない
 *   （Phase1でキーが保存されていないため、hasXxx()がfalseになる）。
 * - 防御力・防具強度は、Stage0の場合は保存済みの元の値に明示的に戻す
 *   （「触れない」のではなく、「元の値に書き戻す」）。
 *   これにより、過去にStage1以上で強化された後にStage0へ戻った
 *   既存Mobでも、防御力・防具強度が正しく元の値に復元される。
 * - 最大体力を変更する際、現在体力への追加の調整処理は行わない。
 *   Minecraft標準の属性システムの挙動に委ねる。
 * - MobOriginalStatsStorageに保存されている元能力値（NBT）は、
 *   このクラスのどのメソッドからも一切変更しない。
 */
public final class MobEnhancementApplier
{
    private static final Logger LOGGER = LogUtils.getLogger();

    private MobEnhancementApplier()
    {
    }

    public static void applyStage(LivingEntity entity, int stage)
    {
        applyAttack(entity, stage);
        applyMaxHealth(entity, stage);
        applySpeed(entity, stage);
        applyArmorAndToughness(entity, stage);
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
        double multiplier = MobStageData.getAttackMultiplier(stage);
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

        double base = MobOriginalStatsStorage.getBaseMaxHealth(entity);
        double multiplier = MobStageData.getMaxHealthMultiplier(stage);
        instance.setBaseValue(base * multiplier);

        // 現在体力に対する追加の調整処理は行わない。
        // 最大体力変更時にMinecraft標準の属性システムが
        // 現在体力をどう扱うかは、ゲーム内テストで確認する。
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
        double multiplier = MobStageData.getSpeedMultiplier(stage);
        instance.setBaseValue(base * multiplier);
    }

    private static void applyArmorAndToughness(LivingEntity entity, int stage)
    {
        // ユーザー要望: 通常モブも防御力・防御強度は強化せず、元の値のまま維持する。
        restoreArmorToBase(entity);
        restoreToughnessToBase(entity);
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

    /**
     * 現在ロードされているすべての対象Mobを、指定されたStageおよびリセット世代に合わせて更新する。
     * - Stageが0の場合は強化解除（元能力値への復元）となる。
     * - 元能力値が保存されていない（未初期化の）Mobに対しては誤った復元・更新を行わないようスキップする。
     * - 元能力値（NBT）は一切変更せず、適用済みStageとリセット世代のみを最新化する。
     *
     * @param server           MinecraftServerインスタンス
     * @param targetStage      適用する新しいStage（0の場合は解除）
     * @param targetGeneration 適用するリセット世代
     */
    public static void updateAllLoadedMobs(MinecraftServer server, int targetStage, long targetGeneration)
    {
        if (server == null)
        {
            if (targetStage == 0)
            {
                LOGGER.warn("[DespairDiag] loaded_mob_update_skipped reason=server_null targetStage={} generation={}",
                        targetStage, targetGeneration);
            }
            return;
        }

        boolean diagnosticReset = targetStage == 0;
        if (diagnosticReset)
        {
            LOGGER.info("[DespairDiag] loaded_mob_scan_begin targetStage={} generation={}",
                    targetStage, targetGeneration);
        }

        for (ServerLevel level : server.getAllLevels())
        {
            for (Entity entity : level.getAllEntities())
            {
                if (!(entity instanceof LivingEntity livingEntity))
                {
                    continue;
                }

                boolean isBoss = BossTargetChecker.isBoss(livingEntity);
                boolean isNormalTarget = MobTargetList.isTarget(livingEntity);
                boolean candidate = isBoss || isNormalTarget;
                boolean initialized = candidate && MobOriginalStatsStorage.isInitialized(livingEntity);

                if (diagnosticReset)
                {
                    ResourceLocation entityTypeId = ForgeRegistries.ENTITY_TYPES.getKey(livingEntity.getType());
                    LOGGER.debug("[DespairDiag] loaded_entity_scan type={} uuid={} dimension={} boss={} normalTarget={} initialized={} candidate={}",
                            entityTypeId, livingEntity.getUUID(), level.dimension().location(),
                            isBoss, isNormalTarget, candidate ? String.valueOf(initialized) : "not_applicable",
                            candidate);
                }

                if (candidate)
                {
                    if (diagnosticReset && isBoss)
                    {
                        logBossMetadata(livingEntity, targetGeneration, initialized, "before");
                    }

                    // 元能力値が保存されている（初期化済み）Mobのみを対象とする
                    if (initialized)
                    {
                        if (isBoss)
                        {
                            if (diagnosticReset)
                            {
                                logBossAttributes(livingEntity, "before_apply");
                            }
                            BossEnhancementApplier.applyStage(livingEntity, targetStage);
                            if (diagnosticReset)
                            {
                                logBossAttributes(livingEntity, "after_apply");
                            }
                        }
                        else
                        {
                            applyStage(livingEntity, targetStage);
                        }
                        MobOriginalStatsStorage.setAppliedStage(livingEntity, targetStage);
                        MobOriginalStatsStorage.setSavedResetGeneration(livingEntity, targetGeneration);

                        if (diagnosticReset && isBoss)
                        {
                            logBossMetadata(livingEntity, targetGeneration, true, "after");
                        }
                    }
                    else if (diagnosticReset && isBoss)
                    {
                        LOGGER.warn("[DespairDiag] boss_update_skipped type={} uuid={} reason=not_initialized targetStage={} generation={}",
                                ForgeRegistries.ENTITY_TYPES.getKey(livingEntity.getType()),
                                livingEntity.getUUID(), targetStage, targetGeneration);
                        logBossAttributes(livingEntity, "skipped_not_initialized");
                    }
                }
            }
        }

        if (diagnosticReset)
        {
            LOGGER.info("[DespairDiag] loaded_mob_scan_completed targetStage={} generation={}",
                    targetStage, targetGeneration);
        }
    }

    private static void logBossMetadata(LivingEntity entity, long currentGeneration,
                                        boolean initialized, String phase)
    {
        boolean hasMaxHealth = MobOriginalStatsStorage.hasBaseMaxHealth(entity);
        boolean hasArmor = MobOriginalStatsStorage.hasBaseArmor(entity);
        boolean hasToughness = MobOriginalStatsStorage.hasBaseToughness(entity);
        String appliedStage = initialized
                ? String.valueOf(MobOriginalStatsStorage.getAppliedStage(entity))
                : "MISSING";
        String savedGeneration = initialized
                ? String.valueOf(MobOriginalStatsStorage.getSavedResetGeneration(entity))
                : "MISSING";

        LOGGER.info("[DespairDiag] boss_metadata phase={} type={} uuid={} dimension={} boss=true normalTarget={} initialized={} originalBase[maxHealth={},armor={},armorToughness={}] appliedStage={} savedGeneration={} currentGeneration={}",
                phase,
                ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()),
                entity.getUUID(),
                entity.level().dimension().location(),
                MobTargetList.isTarget(entity),
                hasMaxHealth ? String.valueOf(MobOriginalStatsStorage.getBaseMaxHealth(entity)) : "MISSING",
                hasArmor ? String.valueOf(MobOriginalStatsStorage.getBaseArmor(entity)) : "MISSING",
                hasToughness ? String.valueOf(MobOriginalStatsStorage.getBaseToughness(entity)) : "MISSING",
                appliedStage,
                savedGeneration,
                currentGeneration);
    }

    private static void logBossAttributes(LivingEntity entity, String phase)
    {
        boolean hasMaxHealth = MobOriginalStatsStorage.hasBaseMaxHealth(entity);
        boolean hasArmor = MobOriginalStatsStorage.hasBaseArmor(entity);
        boolean hasToughness = MobOriginalStatsStorage.hasBaseToughness(entity);

        logBossAttribute(entity, phase, "MAX_HEALTH", Attributes.MAX_HEALTH,
                hasMaxHealth,
                hasMaxHealth ? String.valueOf(MobOriginalStatsStorage.getBaseMaxHealth(entity)) : "MISSING");
        logBossAttribute(entity, phase, "ARMOR", Attributes.ARMOR,
                hasArmor,
                hasArmor ? String.valueOf(MobOriginalStatsStorage.getBaseArmor(entity)) : "MISSING");
        logBossAttribute(entity, phase, "ARMOR_TOUGHNESS", Attributes.ARMOR_TOUGHNESS,
                hasToughness,
                hasToughness ? String.valueOf(MobOriginalStatsStorage.getBaseToughness(entity)) : "MISSING");
    }

    private static void logBossAttribute(LivingEntity entity, String phase, String attributeName,
                                         Attribute attribute, boolean storedBasePresent, String storedBase)
    {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null)
        {
            LOGGER.info("[DespairDiag] boss_attribute phase={} type={} uuid={} attribute={} attributePresent=false storedBasePresent={} storedBase={} baseValue=MISSING value=MISSING modifiers=MISSING",
                    phase,
                    ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()),
                    entity.getUUID(),
                    attributeName,
                    storedBasePresent,
                    storedBase);
            return;
        }

        StringBuilder modifiers = new StringBuilder();
        for (AttributeModifier modifier : instance.getModifiers())
        {
            if (modifiers.length() > 0)
            {
                modifiers.append("; ");
            }
            modifiers.append("{name=").append(modifier.getName())
                    .append(", id=").append(modifier.getId())
                    .append(", amount=").append(modifier.getAmount())
                    .append(", operation=").append(modifier.getOperation())
                    .append('}');
        }

        LOGGER.info("[DespairDiag] boss_attribute phase={} type={} uuid={} attribute={} attributePresent=true storedBasePresent={} storedBase={} baseValue={} value={} modifiers=[{}]",
                phase,
                ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()),
                entity.getUUID(),
                attributeName,
                storedBasePresent,
                storedBase,
                instance.getBaseValue(),
                instance.getValue(),
                modifiers);
    }
}