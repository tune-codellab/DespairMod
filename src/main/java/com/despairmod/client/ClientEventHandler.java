package com.despairmod.client;

import com.despairmod.MobTargetList;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "despairmod", value = Dist.CLIENT)
public final class ClientEventHandler
{
    private ClientEventHandler()
    {
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event)
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null)
        {
            return;
        }

        // GLFW.GLFW_PRESS の瞬間に判定
        if (event.getAction() == org.lwjgl.glfw.GLFW.GLFW_PRESS && ModKeyMappings.OPEN_ENHANCEMENT_SCREEN.matches(event.getKey(), event.getScanCode()))
        {
            if (mc.screen instanceof PlayerEnhancementScreen)
            {
                mc.screen.onClose();
            }
            else if (mc.screen == null)
            {
                mc.setScreen(new PlayerEnhancementScreen());
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event)
    {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player)
        {
            return; // プレイヤーの見た目はそのまま
        }

        // 通常モブまたはボス判定
        if (!MobTargetList.isTarget(entity) && !com.despairmod.BossTargetChecker.isBoss(entity))
        {
            return;
        }

        if (entity.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING))
        {
            return;
        }

        // 発光エリートMobは光り輝く演出を維持するため、彩度低下（暗色化）の対象外とする
        if (entity.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING))
        {
            return;
        }

        int stage = ClientStageData.getClientStage();
        if (stage > 0)
        {
            // Stage 1〜10 に応じて彩度・明度を低下 (1.0 -> 0.50)
            float factor = 1.0f - (Math.min(10, stage) * 0.05f);
            RenderSystem.setShaderColor(factor, factor, factor, 1.0f);
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event)
    {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player)
        {
            return;
        }

        if (!MobTargetList.isTarget(entity) && !com.despairmod.BossTargetChecker.isBoss(entity))
        {
            return;
        }

        if (entity.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING))
        {
            return;
        }

        int stage = ClientStageData.getClientStage();
        if (stage > 0)
        {
            // レンダラーのバッファが残っている場合は先に描画を完了（フラッシュ）させてから色を戻す
            if (event.getMultiBufferSource() instanceof net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource)
            {
                bufferSource.endBatch();
            }

            // 色味を元に戻す
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
