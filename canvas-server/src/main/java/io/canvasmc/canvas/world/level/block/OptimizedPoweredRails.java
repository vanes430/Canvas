package io.canvasmc.canvas.world.level.block;

import ca.spottedleaf.moonrise.common.util.TickThread;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

import static net.minecraft.world.level.block.Block.*;
import static net.minecraft.world.level.block.PoweredRailBlock.POWERED;
import static net.minecraft.world.level.block.PoweredRailBlock.SHAPE;

/**
 * Optimized powered-rail lane updates.
 *
 * <p>Backported from Winds-Studio/Leaf patch
 * {@code 0205-Rail-Optimization-optimized-PoweredRailBlock-logic.patch},
 * based on FxMorin's RailOptimization. Instead of every rail in a lane
 * recursively searching for a power source and queueing its own neighbour
 * updates, one rail walks the whole straight lane once, flips the states
 * that need flipping, and then replays the neighbour/shape updates in
 * reverse (far-end-first) order.</p>
 *
 * <p>Canvas adaptations: there is no Leaf/Purpur config here, so the
 * activation range is the vanilla {@code 8} and the optimisation is
 * unconditional. Block reads/writes that walk away from the originating
 * rail are guarded with Folia's tick-thread ownership check
 * ({@code isTickThreadFor(level, pos, 25)} plus {@code getBlockStateIfLoaded}),
 * mirroring the guard already present in
 * {@link PoweredRailBlock#isSameRailWithPower}; cross-region or unloaded
 * positions terminate a lane walk instead of being mutated from the wrong
 * region thread. Paper's {@code BlockRedstoneEvent} veto
 * ({@code callBinaryRedstoneChange}) is preserved for the originating rail
 * and for every lane rail that flips, so Bukkit plugins keep their vanilla
 * veto point.</p>
 */
public class OptimizedPoweredRails {

    private static final Direction[] EAST_WEST_DIR = new Direction[]{Direction.WEST, Direction.EAST};
    private static final Direction[] NORTH_SOUTH_DIR = new Direction[]{Direction.SOUTH, Direction.NORTH};

    private static final int UPDATE_FORCE_PLACE = UPDATE_MOVE_BY_PISTON | UPDATE_KNOWN_SHAPE | UPDATE_CLIENTS;

    // Canvas start - Folia/Purpur adaptations: vanilla range, Folia ownership guard radius (matches PoweredRailBlock#isSameRailWithPower)
    private static final int RAIL_ACTIVATION_RANGE = 8;
    private static final int TICK_THREAD_GUARD_RADIUS = 25;

    private static BlockState getBlockStateIfTickThread(final Level level, final BlockPos pos) {
        return !TickThread.isTickThreadFor(level, pos, TICK_THREAD_GUARD_RADIUS) ? null : level.getBlockStateIfLoaded(pos);
    }

    private static void neighborChanged(final Level level, final BlockPos pos, final Block block) {
        if (TickThread.isTickThreadFor(level, pos)) {
            level.neighborChanged(pos, block, null);
        }
    }
    // Canvas end - Folia/Purpur adaptations

    private static void giveShapeUpdate(Level level, BlockState state, BlockPos pos, BlockPos fromPos, Direction direction) {
        // Canvas start - Folia region threading: skip shape updates we do not own / that are not loaded
        BlockState oldState = getBlockStateIfTickThread(level, pos);
        if (oldState == null) {
            return;
        }
        // Canvas end - Folia region threading
        Block.updateOrDestroy(
            oldState,
            oldState.updateShape(level, level, pos, direction.getOpposite(), fromPos, state, level.getRandom()),
            level,
            pos,
            UPDATE_CLIENTS & -34,
            0
        );
    }

    public static void updateState(PoweredRailBlock self, BlockState state, Level level, BlockPos pos) {
        boolean shouldBePowered = level.hasNeighborSignal(pos) ||
            self.findPoweredRailSignal(level, pos, state, true, 0) ||
            self.findPoweredRailSignal(level, pos, state, false, 0);
        if (shouldBePowered != state.getValue(POWERED)) {
            // Paper start - Call BlockRedstoneEvent (Canvas adaptation: preserve the vanilla veto for the initiating rail)
            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, shouldBePowered)) {
                return;
            }
            // Paper end - Call BlockRedstoneEvent
            RailShape railShape = state.getValue(SHAPE);
            if (railShape.isSlope()) {
                level.setBlock(pos, state.setValue(POWERED, shouldBePowered), 3);
                level.updateNeighborsAtExceptFromFacing(pos.below(), self, Direction.UP, null);
                level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN, null); // isSlope
            } else if (shouldBePowered) {
                powerLane(self, level, pos, state, railShape);
            } else {
                dePowerLane(self, level, pos, state, railShape);
            }
        }
    }

    private static boolean findPoweredRailSignalFaster(PoweredRailBlock self, Level level, BlockPos pos,
                                                       boolean searchForward, int distance, RailShape shape,
                                                       Object2BooleanOpenHashMap<BlockPos> checkedPos) {
        // Canvas start - Folia region threading: do not read rails owned by another region / in unloaded chunks
        BlockState blockState = getBlockStateIfTickThread(level, pos);
        if (blockState == null) {
            return false;
        }
        // Canvas end - Folia region threading
        boolean speedCheck = checkedPos.containsKey(pos) && checkedPos.getBoolean(pos);
        if (speedCheck) {
            return level.hasNeighborSignal(pos) ||
                findPoweredRailSignalFaster(self, level, pos, blockState, searchForward, distance + 1, checkedPos);
        } else {
            if (blockState.is(self)) {
                RailShape railShape = blockState.getValue(SHAPE);
                if (shape == RailShape.EAST_WEST && (
                    railShape == RailShape.NORTH_SOUTH ||
                        railShape == RailShape.ASCENDING_NORTH ||
                        railShape == RailShape.ASCENDING_SOUTH
                ) || shape == RailShape.NORTH_SOUTH && (
                    railShape == RailShape.EAST_WEST ||
                        railShape == RailShape.ASCENDING_EAST ||
                        railShape == RailShape.ASCENDING_WEST
                )) {
                    return false;
                } else if (blockState.getValue(POWERED)) {
                    return level.hasNeighborSignal(pos) ||
                        findPoweredRailSignalFaster(self, level, pos, blockState, searchForward, distance + 1, checkedPos);
                } else {
                    return false;
                }
            }
            return false;
        }
    }

    private static boolean findPoweredRailSignalFaster(PoweredRailBlock self, Level level,
                                                       BlockPos pos, BlockState state, boolean searchForward, int distance,
                                                       Object2BooleanOpenHashMap<BlockPos> checkedPos) {
        if (distance >= RAIL_ACTIVATION_RANGE) // Canvas: vanilla range (upstream used Purpur's railActivationRange)
            return false;
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean flag = true;
        RailShape railShape = state.getValue(SHAPE);
        switch (railShape.ordinal()) {
            case 0 -> {
                if (searchForward) z++;
                else z--;
            }
            case 1 -> {
                if (searchForward) x--;
                else x++;
            }
            case 2 -> {
                if (searchForward) {
                    x--;
                } else {
                    x++;
                    y++;
                    flag = false;
                }
                railShape = RailShape.EAST_WEST;
            }
            case 3 -> {
                if (searchForward) {
                    x--;
                    y++;
                    flag = false;
                } else {
                    x++;
                }
                railShape = RailShape.EAST_WEST;
            }
            case 4 -> {
                if (searchForward) {
                    z++;
                } else {
                    z--;
                    y++;
                    flag = false;
                }
                railShape = RailShape.NORTH_SOUTH;
            }
            case 5 -> {
                if (searchForward) {
                    z++;
                    y++;
                    flag = false;
                } else {
                    z--;
                }
                railShape = RailShape.NORTH_SOUTH;
            }
        }
        return findPoweredRailSignalFaster(
            self, level, new BlockPos(x, y, z),
            searchForward, distance, railShape, checkedPos
        ) ||
            (flag && findPoweredRailSignalFaster(
                self, level, new BlockPos(x, y - 1, z),
                searchForward, distance, railShape, checkedPos
            ));
    }

    private static void powerLane(PoweredRailBlock self, Level level, BlockPos pos,
                                  BlockState mainState, RailShape railShape) {
        level.setBlock(pos, mainState.setValue(POWERED, true), UPDATE_FORCE_PLACE);
        Object2BooleanOpenHashMap<BlockPos> checkedPos = new Object2BooleanOpenHashMap<>();
        checkedPos.put(pos, true);
        int[] count = new int[2];
        if (railShape == RailShape.NORTH_SOUTH) { // Order: +z, -z
            for (int i = 0; i < NORTH_SOUTH_DIR.length; ++i) {
                setRailPositionsPower(self, level, pos, checkedPos, count, i, NORTH_SOUTH_DIR[i]);
            }
            updateRails(self, false, level, pos, mainState, count);
        } else if (railShape == RailShape.EAST_WEST) { // Order: -x, +x
            for (int i = 0; i < EAST_WEST_DIR.length; ++i) {
                setRailPositionsPower(self, level, pos, checkedPos, count, i, EAST_WEST_DIR[i]);
            }
            updateRails(self, true, level, pos, mainState, count);
        }
    }

    private static void dePowerLane(PoweredRailBlock self, Level level, BlockPos pos,
                                    BlockState mainState, RailShape railShape) {
        level.setBlock(pos, mainState.setValue(POWERED, false), UPDATE_FORCE_PLACE);
        int[] count = new int[2];
        if (railShape == RailShape.NORTH_SOUTH) { // Order: +z, -z
            for (int i = 0; i < NORTH_SOUTH_DIR.length; ++i) {
                setRailPositionsDePower(self, level, pos, count, i, NORTH_SOUTH_DIR[i]);
            }
            updateRails(self, false, level, pos, mainState, count);
        } else if (railShape == RailShape.EAST_WEST) { // Order: -x, +x
            for (int i = 0; i < EAST_WEST_DIR.length; ++i) {
                setRailPositionsDePower(self, level, pos, count, i, EAST_WEST_DIR[i]);
            }
            updateRails(self, true, level, pos, mainState, count);
        }
    }

    private static void setRailPositionsPower(PoweredRailBlock self, Level level, BlockPos pos,
                                              Object2BooleanOpenHashMap<BlockPos> checkedPos, int[] count, int i, Direction dir) {
        final int railPowerLimit = RAIL_ACTIVATION_RANGE; // Canvas: vanilla range (upstream used Purpur's railActivationRange)
        for (int z = 1; z < railPowerLimit; z++) {
            BlockPos newPos = pos.relative(dir, z);
            // Canvas start - Folia region threading: stop the lane at an unowned/unloaded position
            BlockState state = getBlockStateIfTickThread(level, newPos);
            // Canvas end - Folia region threading
            if (checkedPos.containsKey(newPos)) {
                if (!checkedPos.getBoolean(newPos))
                    break;
                count[i]++;
            } else if (state == null || !state.is(self) || state.getValue(POWERED) || !(level.hasNeighborSignal(newPos) ||
                findPoweredRailSignalFaster(self, level, newPos, state, true, 0, checkedPos) ||
                findPoweredRailSignalFaster(self, level, newPos, state, false, 0, checkedPos))) {
                checkedPos.put(newPos, false);
                break;
            } else {
                checkedPos.put(newPos, true);
                if (!state.getValue(POWERED)) {
                    // Paper start - Call BlockRedstoneEvent (Canvas adaptation: preserve the vanilla veto for lane rails)
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, newPos, true)) {
                        checkedPos.put(newPos, false);
                        break;
                    }
                    // Paper end - Call BlockRedstoneEvent
                    level.setBlock(newPos, state.setValue(POWERED, true), UPDATE_FORCE_PLACE);
                }
                count[i]++;
            }
        }
    }

    private static void setRailPositionsDePower(PoweredRailBlock self, Level level, BlockPos pos,
                                                int[] count, int i, Direction dir) {
        final int railPowerLimit = RAIL_ACTIVATION_RANGE; // Canvas: vanilla range (upstream used Purpur's railActivationRange)
        for (int z = 1; z < railPowerLimit; z++) {
            BlockPos newPos = pos.relative(dir, z);
            // Canvas start - Folia region threading: stop the lane at an unowned/unloaded position
            BlockState state = getBlockStateIfTickThread(level, newPos);
            // Canvas end - Folia region threading
            if (state == null || !state.is(self) || !state.getValue(POWERED) || level.hasNeighborSignal(newPos) ||
                self.findPoweredRailSignal(level, newPos, state, true, 0) ||
                self.findPoweredRailSignal(level, newPos, state, false, 0))
                break;
            if (state.getValue(POWERED)) {
                // Paper start - Call BlockRedstoneEvent (Canvas adaptation: preserve the vanilla veto for lane rails)
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, newPos, false)) {
                    break;
                }
                // Paper end - Call BlockRedstoneEvent
                level.setBlock(newPos, state.setValue(POWERED, false), UPDATE_FORCE_PLACE);
            }
            count[i]++;
        }
    }

    private static void shapeUpdateEnd(PoweredRailBlock self, Level level, BlockPos pos, BlockState mainState,
                                       int endPos, Direction direction, int currentPos, BlockPos blockPos) {
        if (currentPos == endPos) {
            BlockPos newPos = pos.relative(direction, currentPos + 1);
            giveShapeUpdate(level, mainState, newPos, pos, direction);
            // Canvas start - Folia region threading
            BlockState state = getBlockStateIfTickThread(level, blockPos);
            if (state != null && state.is(self) && state.getValue(SHAPE).isSlope()) giveShapeUpdate(level, mainState, newPos.above(), pos, direction);
            // Canvas end - Folia region threading
        }
    }

    private static void neighborUpdateEnd(PoweredRailBlock self, Level level, BlockPos pos, int endPos,
                                          Direction direction, Block block, int currentPos, BlockPos blockPos) {
        if (currentPos == endPos) {
            BlockPos newPos = pos.relative(direction, currentPos + 1);
            neighborChanged(level, newPos, block); // Canvas: Folia-guarded neighbour update
            // Canvas start - Folia region threading
            BlockState state = getBlockStateIfTickThread(level, blockPos);
            if (state != null && state.is(self) && state.getValue(SHAPE).isSlope()) neighborChanged(level, newPos.above(), block);
            // Canvas end - Folia region threading
        }
    }

    private static void updateRailsSectionEastWestShape(PoweredRailBlock self, Level level, BlockPos pos,
                                                        int c, BlockState mainState, Direction dir,
                                                        int[] count, int countAmt) {
        BlockPos pos1 = pos.relative(dir, c);
        if (c == 0 && count[1] == 0) giveShapeUpdate(level, mainState, pos1.relative(dir.getOpposite()), pos, dir.getOpposite());
        shapeUpdateEnd(self, level, pos, mainState, countAmt, dir, c, pos1);
        giveShapeUpdate(level, mainState, pos1.below(), pos, Direction.DOWN);
        giveShapeUpdate(level, mainState, pos1.above(), pos, Direction.UP);
        giveShapeUpdate(level, mainState, pos1.north(), pos, Direction.NORTH);
        giveShapeUpdate(level, mainState, pos1.south(), pos, Direction.SOUTH);
    }

    private static void updateRailsSectionNorthSouthShape(PoweredRailBlock self, Level level, BlockPos pos,
                                                          int c, BlockState mainState, Direction dir,
                                                          int[] count, int countAmt) {
        BlockPos pos1 = pos.relative(dir, c);
        giveShapeUpdate(level, mainState, pos1.west(), pos, Direction.WEST);
        giveShapeUpdate(level, mainState, pos1.east(), pos, Direction.EAST);
        giveShapeUpdate(level, mainState, pos1.below(), pos, Direction.DOWN);
        giveShapeUpdate(level, mainState, pos1.above(), pos, Direction.UP);
        shapeUpdateEnd(self, level, pos, mainState, countAmt, dir, c, pos1);
        if (c == 0 && count[1] == 0) giveShapeUpdate(level, mainState, pos1.relative(dir.getOpposite()), pos, dir.getOpposite());
    }

    private static void updateRails(PoweredRailBlock self, boolean eastWest, Level level,
                                    BlockPos pos, BlockState mainState, int[] count) {
        // Canvas: every level.neighborChanged(...) below goes through the Folia-guarded helper
        if (eastWest) {
            for (int i = 0; i < EAST_WEST_DIR.length; ++i) {
                int countAmt = count[i];
                if (i == 1 && countAmt == 0) continue;
                Direction dir = EAST_WEST_DIR[i];
                Block block = mainState.getBlock();
                for (int c = countAmt; c >= i; c--) {
                    BlockPos p = pos.relative(dir, c);
                    if (c == 0 && count[1] == 0) neighborChanged(level, p.relative(dir.getOpposite()), block);
                    neighborUpdateEnd(self, level, pos, countAmt, dir, block, c, p);
                    neighborChanged(level, p.below(), block);
                    neighborChanged(level, p.above(), block);
                    neighborChanged(level, p.north(), block);
                    neighborChanged(level, p.south(), block);
                    BlockPos pos2 = pos.relative(dir, c).below();
                    neighborChanged(level, pos2.below(), block);
                    neighborChanged(level, pos2.north(), block);
                    neighborChanged(level, pos2.south(), block);
                    if (c == countAmt) neighborChanged(level, pos.relative(dir, c + 1).below(), block);
                    if (c == 0 && count[1] == 0) neighborChanged(level, p.relative(dir.getOpposite()).below(), block);
                }
                for (int c = countAmt; c >= i; c--)
                    updateRailsSectionEastWestShape(self, level, pos, c, mainState, dir, count, countAmt);
            }
        } else {
            for (int i = 0; i < NORTH_SOUTH_DIR.length; ++i) {
                int countAmt = count[i];
                if (i == 1 && countAmt == 0) continue;
                Direction dir = NORTH_SOUTH_DIR[i];
                Block block = mainState.getBlock();
                for (int c = countAmt; c >= i; c--) {
                    BlockPos p = pos.relative(dir, c);
                    neighborChanged(level, p.west(), block);
                    neighborChanged(level, p.east(), block);
                    neighborChanged(level, p.below(), block);
                    neighborChanged(level, p.above(), block);
                    neighborUpdateEnd(self, level, pos, countAmt, dir, block, c, p);
                    if (c == 0 && count[1] == 0) neighborChanged(level, p.relative(dir.getOpposite()), block);
                    BlockPos pos2 = pos.relative(dir, c).below();
                    neighborChanged(level, pos2.west(), block);
                    neighborChanged(level, pos2.east(), block);
                    neighborChanged(level, pos2.below(), block);
                    if (c == countAmt) neighborChanged(level, pos.relative(dir, c + 1).below(), block);
                    if (c == 0 && count[1] == 0) neighborChanged(level, p.relative(dir.getOpposite()).below(), block);
                }
                for (int c = countAmt; c >= i; c--)
                    updateRailsSectionNorthSouthShape(self, level, pos, c, mainState, dir, count, countAmt);
            }
        }
    }
}
