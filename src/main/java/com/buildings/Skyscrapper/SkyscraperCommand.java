package com.buildings.Skyscrapper;

// import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

// import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SkyscraperCommand {

    private static final int FLOOR_HEIGHT = 6;

    // =========================
    // Command register
    // =========================
    public static void register() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    dispatcher.register(
                            Commands.literal("skyscraper")
                                    .requires(source -> source.hasPermission(2))
                                    .then(Commands.argument("size", IntegerArgumentType.integer(6, 50))
                                            .then(Commands.argument("floors", IntegerArgumentType.integer(1, 50))
                                                    .then(Commands.argument(
                                                            "block",
                                                            BlockStateArgument.block(registryAccess))
                                                            .executes(context -> {

                                                                ServerPlayer player = context.getSource()
                                                                        .getPlayerOrException();

                                                                ServerLevel world = (ServerLevel) player.level();

                                                                int size = IntegerArgumentType.getInteger(context,
                                                                        "size");
                                                                int floors = IntegerArgumentType.getInteger(context,
                                                                        "floors");

                                                                BlockState wallBlock = BlockStateArgument
                                                                        .getBlock(context, "block")
                                                                        .getState();

                                                                BlockPos origin = player.blockPosition().below();

                                                                buildSkyscraper(world, origin, size, floors, wallBlock);

                                                                context.getSource().sendSuccess(
                                                                        () -> Component.literal(
                                                                                "Skyscraper con ventanas construido (" +
                                                                                        size + "x" + size +
                                                                                        ", pisos=" + floors + ")"),
                                                                        false);

                                                                return 1;
                                                            })))));
                });
    }

    // =========================
    // Building creation
    // =========================
    private static void buildSkyscraper(
            ServerLevel world,
            BlockPos origin,
            int size,
            int floors,
            BlockState wallBlock) {

        int half = size / 2;

        // Window horizontal range
        int windowStart = -half + 1;
        int windowEnd = half - 2;

        for (int floor = 0; floor < floors; floor++) {

            int baseY = floor * FLOOR_HEIGHT;

            // Floor
            fillLayer(world, origin, half, baseY, wallBlock);

            // Ceiling
            fillLayer(world, origin, half, baseY + FLOOR_HEIGHT - 1, wallBlock);

            // Wall + interior
            for (int y = 1; y < FLOOR_HEIGHT - 1; y++) {

                // Vertical centered window (2 blocks)
                boolean isWindowHeight = (y == 2 || y == 3);

                for (int x = -half; x < half; x++) {
                    for (int z = -half; z < half; z++) {

                        BlockPos pos = origin.offset(x, baseY + y, z);

                        boolean wallX = x == -half || x == half - 1;
                        boolean wallZ = z == -half || z == half - 1;
                        boolean isWall = wallX || wallZ;

                        if (!isWall) {
                            world.setBlockAndUpdate(
                                    pos,
                                    Blocks.AIR.defaultBlockState());
                            continue;
                        }

                        // Avoid corners
                        boolean isCorner = (wallX && wallZ);

                        if (isCorner) {
                            world.setBlockAndUpdate(pos, wallBlock);
                            continue;
                        }

                        boolean inWindowWidth = (wallX && z >= windowStart && z <= windowEnd) ||
                                (wallZ && x >= windowStart && x <= windowEnd);

                        if (isWindowHeight && inWindowWidth) {
                            world.setBlockAndUpdate(
                                    pos,
                                    Blocks.GLASS.defaultBlockState());
                        } else {
                            world.setBlockAndUpdate(pos, wallBlock);
                        }
                    }
                }
            }
        }
    }

    private static void fillLayer(
            ServerLevel world,
            BlockPos origin,
            int half,
            int yOffset,
            BlockState block) {
        for (int x = -half; x < half; x++) {
            for (int z = -half; z < half; z++) {
                BlockPos pos = origin.offset(x, yOffset, z);
                world.setBlockAndUpdate(pos, block);
            }
        }
    }
}
