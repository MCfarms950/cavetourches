
package com.example.cavetorches;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.Items;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TorchPlacer {
    public static final int DEFAULT_RADIUS = 32;
    public static final int MIN_RADIUS = 4;
    public static final int MAX_RADIUS = 128;

    private static final int MIN_TORCH_SPACING = 5;
    private static final int MAX_TORCHES = 96;

    private TorchPlacer() {}

    public static boolean placeTorches(CommandSourceStack source, int radius) {
        final ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            source.sendFailure(Component.literal(
                    "Only players can run /cavetorches."
            ));
            return false;
        }

        ServerLevel level = player.level();
        BlockPos origin = player.blockPosition();

        // Controleer het aantal beschikbare fakkels in Survival.
        boolean creative = player.isCreative();
        int availableTorches = countTorches(player);

        if (!creative && availableTorches == 0) {
            source.sendFailure(Component.literal(
                    "You don't have any torches in your inventory!"
            ));
            return false;
        }

        // Bepaal het maximale aantal te plaatsen fakkels.
        int torchLimit = creative
                ? MAX_TORCHES
                : Math.min(MAX_TORCHES, availableTorches);

        List<BlockPos> candidates = findCaveFloors(level, origin, radius);
        shuffle(candidates, level.getRandom());

        List<BlockPos> placed = new ArrayList<>();

        for (BlockPos pos : candidates) {
            if (placed.size() >= torchLimit) break;
            if (tooCloseToPlaced(pos, placed)) continue;
            if (torchNearby(level, pos)) continue;

            BlockState torch = Blocks.TORCH.defaultBlockState();

            if (torch.canSurvive(level, pos)
                    && level.setBlock(pos, torch, 3, 512)) {

                placed.add(pos);

                // Verbruik één fakkel in Survival.
                if (!creative) {
                    consumeOneTorch(player);
                }
            }
        }

        if (placed.isEmpty()) {
            source.sendFailure(Component.literal(
                    "No dark cave floors found within "
                    + radius + " blocks."
            ));
            return false;
        }

        int count = placed.size();

        source.sendSuccess(() -> Component.literal(
                "Placed " + count + " torch(es) in caves within "
                + radius + " blocks of you."
        ), false);

        return true;
    }

    // Tel alle fakkels in de inventaris.
    private static int countTorches(ServerPlayer player) {
        int count = 0;

        for (int slot = 0;
             slot < player.getInventory().getContainerSize();
             slot++) {

            var stack = player.getInventory().getItem(slot);

            if (stack.is(Items.TORCH)) {
                count += stack.getCount();
            }
        }

        return count;
    }

    // Verwijder precies één fakkel uit de inventaris.
    private static void consumeOneTorch(ServerPlayer player) {
        for (int slot = 0;
             slot < player.getInventory().getContainerSize();
             slot++) {

            var stack = player.getInventory().getItem(slot);

            if (stack.is(Items.TORCH)) {
                stack.shrink(1);
                player.getInventory().setChanged();
                return;
            }
        }
    }

    private static List<BlockPos> findCaveFloors(
            Level level, BlockPos origin, int radius) {

        List<BlockPos> result = new ArrayList<>();
        int radiusSquared = radius * radius;

        int minY = Math.max(
                level.getMinY(), origin.getY() - radius
        );
        int maxY = Math.min(
                level.getMaxY() - 1, origin.getY() + radius / 2
        );

        BlockPos min = origin.offset(
                -radius, minY - origin.getY(), -radius
        );
        BlockPos max = origin.offset(
                radius, maxY - origin.getY(), radius
        );

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            int dx = pos.getX() - origin.getX();
            int dy = pos.getY() - origin.getY();
            int dz = pos.getZ() - origin.getZ();

            if (dx * dx + dy * dy + dz * dz > radiusSquared) continue;
            if (isCaveFloor(level, pos)) result.add(pos.immutable());
        }

        return result;
    }

    private static boolean isCaveFloor(Level level, BlockPos pos) {
        BlockState at = level.getBlockState(pos);

        if (!at.isAir() || !at.getFluidState().isEmpty()) {
            return false;
        }

        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        FluidState belowFluid = below.getFluidState();

        if (below.isAir() || !belowFluid.isEmpty()) {
            return false;
        }

        BlockState above = level.getBlockState(pos.above());

        return above.isSolidRender() || above.isAir();
    }

    private static boolean torchNearby(Level level, BlockPos pos) {
        BlockPos min = pos.offset(-5, -1, -5);
        BlockPos max = pos.offset(5, 1, 5);

        for (BlockPos check : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(check);

            if (state.is(Blocks.TORCH)
                    || state.is(Blocks.WALL_TORCH)) {
                return true;
            }
        }

        return false;
    }

    private static boolean tooCloseToPlaced(
            BlockPos pos, List<BlockPos> placed) {

        for (BlockPos other : placed) {
            if (other.distSqr(pos)
                    < MIN_TORCH_SPACING * MIN_TORCH_SPACING) {
                return true;
            }
        }

        return false;
    }

    private static void shuffle(
            List<BlockPos> positions, RandomSource random) {

        for (int i = positions.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Collections.swap(positions, i, j);
        }
    }
}
