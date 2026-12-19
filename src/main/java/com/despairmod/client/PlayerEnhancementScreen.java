package com.despairmod.client;

import com.despairmod.PlayerEnhancementData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.lwjgl.glfw.GLFW;

public class PlayerEnhancementScreen extends Screen
{
    private static final int GUI_WIDTH = 300;
    private static final int GUI_HEIGHT = 220;

    public PlayerEnhancementScreen()
    {
        super(Component.translatable("gui.despairmod.enhancement_title"));
    }

    @Override
    protected void init()
    {
        super.init();
        // 画面を開いた瞬間にサーバーへ最新の強化データをリクエスト
        com.despairmod.network.ModMessages.sendToServer(new com.despairmod.network.RequestSyncEnhancementsC2SPacket());
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || ModKeyMappings.OPEN_ENHANCEMENT_SCREEN.matches(keyCode, scanCode))
        {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        this.renderBackground(graphics);

        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;

        // 背景ウィンドウ枠（半透明黒背景 + 枠線）
        graphics.fill(left, top, left + GUI_WIDTH, top + GUI_HEIGHT, 0xEE101010);
        graphics.fill(left, top, left + GUI_WIDTH, top + 1, 0xFF555555);
        graphics.fill(left, top + GUI_HEIGHT - 1, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF555555);
        graphics.fill(left, top, left + 1, top + GUI_HEIGHT, 0xFF555555);
        graphics.fill(left + GUI_WIDTH - 1, top, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF555555);

        // タイトル
        Component titleComp = Component.translatable("gui.despairmod.enhancement_title")
                .withStyle(ChatFormatting.GOLD)
                .withStyle(ChatFormatting.BOLD);
        graphics.drawCenteredString(this.font, titleComp, this.width / 2, top + 10, 0xFFFFFF);

        int countA = ClientEnhancementData.getCountA();
        int countB = ClientEnhancementData.getCountB();
        int countC = ClientEnhancementData.getCountC();
        int countD = ClientEnhancementData.getCountD();

        int currentY = top + 28;

        // セットA
        double attackBonus = countA * 0.3;
        double attackPercent = countA * 30.0; // 素手攻撃力1.0に対する増加率 (+30% / 回)
        double miningBonus = countA * 0.1;
        renderSetBlock(graphics, left + 12, currentY,
                Component.translatable("gui.despairmod.set_a_title"), countA, 0xFFAA00,
                Component.translatable("gui.despairmod.set_a_details",
                        String.format("%.1f", attackBonus), String.format("%.0f", attackPercent),
                        String.format("%.1f", miningBonus)));

        currentY += 44;

        // セットB
        double armorBonus = countB * 0.5;
        double toughnessBonus = countB * 0.1;
        renderSetBlock(graphics, left + 12, currentY,
                Component.translatable("gui.despairmod.set_b_title"), countB, 0x55FFFF,
                Component.translatable("gui.despairmod.set_b_details",
                        String.format("%.1f", armorBonus), String.format("%.1f", toughnessBonus)));

        currentY += 44;

        // セットC
        double speedBonus = countC * 0.1;
        double jumpBonus = countC * 0.003;
        Component speedNotice = countC >= 1000
                ? Component.translatable("gui.despairmod.speed_cap_notice")
                : Component.empty();
        Component jumpNotice = countC >= 1000
                ? Component.translatable("gui.despairmod.jump_cap_notice")
                : Component.empty();
        renderSetBlock(graphics, left + 12, currentY,
                Component.translatable("gui.despairmod.set_c_title"), countC, 0x55FF55,
                Component.translatable("gui.despairmod.set_c_details",
                        String.format("%.1f", speedBonus), speedNotice,
                        String.format("%.3f", jumpBonus), jumpNotice));

        currentY += 44;

        // セットD
        double hpBonus = countD * 1.0;
        double hearts = countD * 0.5;
        double regenBonus = countD * 0.01;
        renderSetBlock(graphics, left + 12, currentY,
                Component.translatable("gui.despairmod.set_d_title"), countD, 0xFF5555,
                Component.translatable("gui.despairmod.set_d_details",
                        String.format("%.1f", hpBonus), String.format("%.1f", hearts),
                        String.format("%.2f", regenBonus)));

        // 操作説明
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.despairmod.close_hint").withStyle(ChatFormatting.GRAY),
                this.width / 2, top + GUI_HEIGHT - 16, 0x888888);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSetBlock(GuiGraphics graphics, int x, int y, Component setName, int count, int color, Component details)
    {
        double progress = (double) count / PlayerEnhancementData.MAX_COUNT;
        int remaining = Math.max(0, PlayerEnhancementData.MAX_COUNT - count);

        // ヘッダー部
        MutableComponent header = Component.translatable("gui.despairmod.progress",
                setName.copy().withStyle(ChatFormatting.BOLD), count, PlayerEnhancementData.MAX_COUNT,
                String.format("%.1f", progress * 100.0));
        header.append(" ").append(Component.translatable("gui.despairmod.progress_remaining", remaining)
                .withStyle(ChatFormatting.DARK_GRAY));
        graphics.drawString(this.font, header, x, y, color, false);

        // 進行度バー（幅276px, 高さ4px）
        int barWidth = 276;
        int barHeight = 4;
        int barY = y + 12;
        graphics.fill(x, barY, x + barWidth, barY + barHeight, 0xFF333333);
        int filledWidth = (int) Math.round(barWidth * Math.min(1.0, progress));
        if (filledWidth > 0)
        {
            graphics.fill(x, barY, x + filledWidth, barY + barHeight, 0xFF000000 | color);
        }

        // 詳細ステータス
        graphics.drawString(this.font, details.copy().withStyle(ChatFormatting.GRAY), x + 2, y + 20, 0xDDDDDD, false);
    }
}
