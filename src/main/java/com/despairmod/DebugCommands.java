package com.despairmod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class DebugCommands
{
    private static final int REQUIRED_PERMISSION_LEVEL = 2;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(
            Commands.literal("despairmod")
                .requires(source -> source.hasPermission(REQUIRED_PERMISSION_LEVEL))
                .then(Commands.literal("debug")
                    .then(Commands.literal("info")
                        .executes(DebugCommands::executeInfo))
                    .then(Commands.literal("grow")
                        .executes(DebugCommands::executeGrow))
                    .then(Commands.literal("stage")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0, 10))
                            .executes(DebugCommands::executeStage)))
                    .then(Commands.literal("reset")
                        .executes(DebugCommands::executeResetWithoutConfirm)
                        .then(Commands.literal("confirm")
                            .executes(DebugCommands::executeResetConfirmed)))
                    .then(Commands.literal("player")
                        .executes(DebugCommands::executePlayerInfo)
                        .then(Commands.literal("reset")
                            .executes(DebugCommands::executePlayerReset)))
                )
        );
    }

    private static int executeInfo(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        MinecraftServer server = source.getServer();
        ServerLevel overworld = server.overworld();
        StageData stageData = StageData.get(overworld);

        long currentGameTime = overworld.getGameTime();
        int stage = stageData.getStage();

        Component growthState;
        Component nextStageText;
        Component remainingTickText;
        Component remainingDaysText;
        Component nextGrowthTickText;

        if (!stageData.isGrowthStarted())
        {
            growthState = Component.translatable("commands.despairmod.debug.info.not_started");
            nextStageText = Component.literal(String.valueOf(stage + 1));
            remainingTickText = Component.translatable("commands.despairmod.debug.info.not_started");
            remainingDaysText = Component.translatable("commands.despairmod.debug.info.not_started");
            nextGrowthTickText = Component.literal("-");
        }
        else if (stageData.isMaxStage())
        {
            growthState = Component.translatable("commands.despairmod.debug.info.stopped");
            nextStageText = Component.translatable("commands.despairmod.debug.info.next_stage_capped");
            remainingTickText = Component.translatable("commands.despairmod.debug.info.stopped");
            remainingDaysText = Component.translatable("commands.despairmod.debug.info.stopped");
            nextGrowthTickText = Component.literal("-");
        }
        else
        {
            growthState = Component.translatable("commands.despairmod.debug.info.active");
            nextStageText = Component.literal(String.valueOf(stage + 1));
            long remainingTick = Math.max(0L, stageData.getNextGrowthTick() - currentGameTime);
            remainingTickText = Component.literal(String.valueOf(remainingTick));
            double remainingDays = remainingTick / 24000.0;
            remainingDaysText = Component.literal(String.format("%.1f", remainingDays));
            nextGrowthTickText = Component.literal(String.valueOf(stageData.getNextGrowthTick()));
        }

        MutableComponent message = Component.translatable("commands.despairmod.debug.info.title");
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.stage", stage));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.growth", growthState));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.next_stage", nextStageText));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.until_growth", remainingTickText));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.remaining_days", remainingDaysText));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.next_growth_tick", nextGrowthTickText));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.info.footer"));
        source.sendSuccess(() -> message, false);

        return 1;
    }

    private static int executeGrow(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        MinecraftServer server = source.getServer();
        ServerLevel overworld = server.overworld();
        StageData stageData = StageData.get(overworld);

        if (!stageData.isGrowthStarted())
        {
            source.sendFailure(Component.translatable("commands.despairmod.debug.grow.not_started"));
            return 0;
        }

        if (stageData.isMaxStage())
        {
            source.sendFailure(Component.translatable("commands.despairmod.debug.grow.stage_max"));
            return 0;
        }

        long currentGameTime = overworld.getGameTime();
        boolean increased = stageData.increaseStage(currentGameTime);

        if (increased)
        {
            DespairRemnantItem.announceStageChange(server, stageData.getStage());
            source.sendSuccess(() -> Component.translatable("commands.despairmod.debug.grow.succeeded", stageData.getStage()), false);
        }
        else
        {
            source.sendFailure(Component.translatable("commands.despairmod.debug.grow.failed"));
        }

        return 1;
    }

    private static int executeStage(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        int newStage = IntegerArgumentType.getInteger(ctx, "value");

        MinecraftServer server = source.getServer();
        ServerLevel overworld = server.overworld();
        StageData stageData = StageData.get(overworld);

        long currentGameTime = overworld.getGameTime();
        stageData.setStageDebug(newStage, currentGameTime);

        source.sendSuccess(() -> Component.translatable("commands.despairmod.debug.stage.succeeded", newStage), false);
        return 1;
    }

    private static int executeResetWithoutConfirm(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        source.sendFailure(Component.translatable("commands.despairmod.debug.reset.confirm_required"));
        return 0;
    }

    private static int executeResetConfirmed(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        MinecraftServer server = source.getServer();
        ServerLevel overworld = server.overworld();
        StageData stageData = StageData.get(overworld);

        stageData.resetAll();

        StageResetEvent.postSafely(stageData.getResetGeneration());

        source.sendSuccess(() -> Component.translatable("commands.despairmod.debug.reset.succeeded"), false);
        return 1;
    }

    private static int executePlayerInfo(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null)
        {
            source.sendFailure(Component.translatable("commands.despairmod.debug.player_only"));
            return 0;
        }

        int countA = PlayerEnhancementData.getCountA(player);
        int countB = PlayerEnhancementData.getCountB(player);
        int countC = PlayerEnhancementData.getCountC(player);
        int countD = PlayerEnhancementData.getCountD(player);

        MutableComponent message = Component.translatable("commands.despairmod.debug.player.info.title");
        message.append("\n").append(Component.translatable("commands.despairmod.debug.player.info.set_a",
                countA, String.format("%.1f", countA * 0.3), String.format("%.1f", countA * 0.1)));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.player.info.set_b",
                countB, String.format("%.1f", countB * 0.5), String.format("%.1f", countB * 0.1)));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.player.info.set_c",
                countC, String.format("%.1f", Math.min(countC * 0.1, 100.0)),
                String.format("%.3f", Math.min(countC * 0.003, 1.75))));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.player.info.set_d",
                countD, String.format("%.1f", countD * 1.0), String.format("%.2f", countD * 0.01)));
        message.append("\n").append(Component.translatable("commands.despairmod.debug.player.info.footer"));
        source.sendSuccess(() -> message, false);

        return 1;
    }

    private static int executePlayerReset(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx)
    {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null)
        {
            source.sendFailure(Component.translatable("commands.despairmod.debug.player_only"));
            return 0;
        }

        PlayerEnhancementData.resetAll(player);
        source.sendSuccess(() -> Component.translatable("commands.despairmod.debug.player.reset.succeeded"), false);
        return 1;
    }
}