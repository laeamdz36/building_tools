package com.buildings.TunnelCaves;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;

public class BuildTunnel {

    // com.mojang.brigadier.Command, is a functional interface
    // throws, CommandSyntaxException
    // generic type S, defines the type of the command source

    public static void register() {
        CommandRegistrationCallback.EVENT
                .register((dispatcher, registryAccess, enviroment) -> registerCommand(dispatcher));
    }

    private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("tunnel")
                        .then(
                                Commands.argument("length", LongArgumentType.longArg(1))
                                        .executes(context -> {
                                            ServerPlayer player = context.getSource().getPlayerOrException();
                                            long length = LongArgumentType.getLong(context, "length");

                                            createTunnel(player, length);
                                            return Command.SINGLE_SUCCESS;
                                        })));
    }

    private static void createTunnel(ServerPlayer player, long length) {
        ServerLevel world = (ServerLevel) player.level();
        Direction direction = player.getDirection();

        BlockPos start = player.blockPosition().relative(direction);

        for (int i = 0; i < length; i++) {
            BlockPos current = start.relative(direction, i);

            for (int w = -1; w <= 1; w++) {
                for (int h = -1; h <= 1; h++) {
                    BlockPos target;

                    if (direction == Direction.NORTH || direction == Direction.SOUTH) {
                        target = current.offset(w, h, 0);
                    } else {
                        target = current.offset(0, h, w);
                    }
                    world.setBlockAndUpdate(
                            target,
                            Blocks.CAVE_AIR.defaultBlockState());
                }
            }
        }
    }
}
