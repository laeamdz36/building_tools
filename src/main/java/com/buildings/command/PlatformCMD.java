package com.buildings.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.level.block.Blocks;

public class PlatformCMD {

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    registerCommand(dispatcher);
                });
    }

    private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("platform")
                        .requires(source -> source.hasPermission(2)) // OP
                        .then(Commands.argument("size", IntegerArgumentType.integer(1, 50))
                                .executes(context -> {

                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    // ServerLevel world = player.serverLevel();
                                    ServerLevel world = (ServerLevel) player.level();

                                    int size = IntegerArgumentType.getInteger(context, "size");
                                    int half = size / 2;

                                    BlockPos center = player.blockPosition().below();

                                    for (int x = -half; x < half; x++) {
                                        for (int z = -half; z < half; z++) {
                                            BlockPos pos = center.offset(x, 0, z);
                                            world.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                                        }
                                    }

                                    context.getSource().sendSuccess(
                                            () -> Component.literal(
                                                    "Platform of " + size + " x " + size + " created"),
                                            false);

                                    return 1;
                                })));
    }
}
