package com.buildings.TunnelCaves;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;

public class BuildTunnel {

    // com.mojang.brigadier.Command, is a functional interface
    // throws, CommandSyntaxException
    // generic type S, defines the type of the command source

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("buildTunnel")
                    .then(Commands.argument("long", LongArgumentType.longArg(1, 100))
                            .executes(context -> {
                                ServerPlayer player = context.getSource().getPlayer();
                                long theLong = LongArgumentType.getLong(context, "long");
                                // get the front of the player
                                return Command.SINGLE_SUCCESS;

                            })));
        });

    };

    public static void createTunnerl(ServerPlayer player, long length) {
        Direction direction = player.getDirection();
        // BlockPos startPos = player.blockPosition().offset(length, direction);
    };
}
