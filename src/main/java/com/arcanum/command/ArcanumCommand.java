package com.arcanum.command;

import com.arcanum.mana.ManaStore;
import com.arcanum.event.TutorialHandler;
import com.arcanum.world.ManaWeather;
import com.arcanum.world.RiftTravel;
import com.arcanum.world.WorldTravel;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ArcanumCommand {
    private ArcanumCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("arcanum")
                .then(Commands.literal("guide").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    TutorialHandler.restart(player);
                    return 1;
                }))
                .then(Commands.literal("rift")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            boolean ok = RiftTravel.teleport(player);
                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                    ok ? "command.arcanum.rift.ok" : "command.arcanum.rift.fail"), true);
                            return ok ? 1 : 0;
                        }))
                .then(Commands.literal("tp")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("scarlet")
                                .executes(ctx -> travelWorld(ctx.getSource(), WorldTravel.TrialWorld.SCARLET)))
                        .then(Commands.literal("golden")
                                .executes(ctx -> travelWorld(ctx.getSource(), WorldTravel.TrialWorld.GOLDEN)))
                        .then(Commands.literal("magnet")
                                .executes(ctx -> travelWorld(ctx.getSource(), WorldTravel.TrialWorld.MAGNET))))
                .then(Commands.literal("weather")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("mana_rain")
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(5, 600))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                                            ManaWeather.start(player.serverLevel(), seconds * 20);
                                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.arcanum.weather.started", seconds), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("clear").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ManaWeather.stop(player.serverLevel());
                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                    "command.arcanum.weather.cleared"), true);
                            return 1;
                        })))
                .then(Commands.literal("mana")
                        .then(Commands.literal("get").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.arcanum.mana.get",
                                    ManaStore.getMana(player), ManaStore.getMaxMana(player)), false);
                            return 1;
                        }))
                        .then(Commands.literal("fill").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ManaStore.setMana(player, ManaStore.getMaxMana(player));
                            ManaStore.sync(player);
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.arcanum.mana.filled"), false);
                            return 1;
                        }))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 100000))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            ManaStore.setMana(player, amount);
                                            ManaStore.sync(player);
                                            ctx.getSource().sendSuccess(() -> Component.translatable("command.arcanum.mana.set", amount), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("max")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(10, 100000))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            ManaStore.setMaxMana(player, amount);
                                            ManaStore.sync(player);
                                            ctx.getSource().sendSuccess(() -> Component.translatable("command.arcanum.mana.max", amount), false);
                                            return 1;
                                        }))))
                .then(Commands.literal("skills")
                        .executes(ctx -> showSkills(ctx.getSource()))
                        .then(Commands.literal("points")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 100000))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            com.arcanum.upgrade.UpgradeStore.setPoints(player, amount);
                                            ctx.getSource().sendSuccess(() -> Component.translatable("command.arcanum.skills.points", amount), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("reset")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    com.arcanum.upgrade.UpgradeStore.reset(player);
                                    ctx.getSource().sendSuccess(() -> Component.translatable("command.arcanum.skills.reset"), true);
                                    return 1;
                                })))
        );
    }

    private static int showSkills(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int points = com.arcanum.upgrade.UpgradeStore.getPoints(player);
        int xp = com.arcanum.upgrade.UpgradeStore.getMasteryXp(player);
        int total = com.arcanum.upgrade.UpgradeStore.getMasteryTotal(player);
        source.sendSuccess(() -> Component.translatable("command.arcanum.skills.info", points, xp, total), false);
        source.sendSuccess(() -> Component.translatable("command.arcanum.skills.ranks",
                com.arcanum.upgrade.UpgradeStore.rank(player, com.arcanum.upgrade.UpgradeNode.MANA),
                com.arcanum.upgrade.UpgradeStore.rank(player, com.arcanum.upgrade.UpgradeNode.REGEN),
                com.arcanum.upgrade.UpgradeStore.rank(player, com.arcanum.upgrade.UpgradeNode.POWER),
                com.arcanum.upgrade.UpgradeStore.rank(player, com.arcanum.upgrade.UpgradeNode.MASTERY),
                com.arcanum.upgrade.UpgradeStore.rank(player, com.arcanum.upgrade.UpgradeNode.VISUAL)), false);
        return 1;
    }

    private static int travelWorld(CommandSourceStack source, WorldTravel.TrialWorld world)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean ok = WorldTravel.teleport(player, world);
        source.sendSuccess(() -> Component.translatable(ok ? "command.arcanum.tp.ok" : "command.arcanum.tp.fail"), true);
        return ok ? 1 : 0;
    }
}
