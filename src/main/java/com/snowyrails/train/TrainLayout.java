package com.snowyrails.train;

import com.snowyrails.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The 4-car train: 48 blocks long, 3 wide (z -1..+1), floor at Y=66.
 * Car1 = cab (levers, gauges, engine), car2 = cargo + Heart of Aurora,
 * car3 = kitchen/sofa/black cat, car4 = two bunks.
 * Shared by the generator (parked start train), the assembler and the client raycast.
 */
public final class TrainLayout {

    private TrainLayout() {}

    public static final int LEN = 48;        // dx 0..47
    public static final int HEIGHT = 5;      // dy 0..4 (floor, 2 wall rows, ceiling, snow roof)
    public static final int[] DOOR_DX = {5, 17, 29, 41};

    // Interactive local blocks (cabinet panels)
    public static final int[] THROTTLE_POS = {3, 1, -1};
    public static final int[] BRAKE_POS = {4, 1, -1};
    public static final int[] ENGINE_POS = {10, 1, 0};
    public static final int[] SOFA_MIN = {29, 0, 0};
    public static final int[] SOFA_MAX = {32, 1, 2}; // exclusive max (sofa occupies dz=1 row)

    /** The 2x2x2 Heart of Aurora cargo cells (dx, dy, dz) local to the train. */
    public static final java.util.List<Vec3> CARGO_PARTS = java.util.List.of(
            new Vec3(17, 0, 0), new Vec3(17, 0, 1), new Vec3(17, 1, 0), new Vec3(17, 1, 1),
            new Vec3(18, 0, 0), new Vec3(18, 0, 1), new Vec3(18, 1, 0), new Vec3(18, 1, 1));

    /** Seat and cat offsets relative to the train origin (exactTrainX, 66, 0). */
    public static final Vec3 SOFA_SEAT_LOCAL = new Vec3(30.5D, 0.60D, 0.55D);
    public static final Vec3 CAT_LOCAL = new Vec3(30.5D, 0.55D, 0.78D);
    public static final double STAND_FLOOR_OFFSET = 1.0D; // feet on top of the floor row

    /** Virtual interact panel ids for TrainInteractPacket. */
    public static final int ACT_THROTTLE_UP = 0;
    public static final int ACT_THROTTLE_DOWN = 1;
    public static final int ACT_BRAKE_UP = 2;
    public static final int ACT_BRAKE_DOWN = 3;
    public static final int ACT_ENGINE = 4;
    public static final int ACT_SOFA = 5;

    public record Placed(int dx, int dy, int dz, BlockState state) {}

    private static List<Placed> blocksCache;

    /** Cached train block list (built lazily, after registries are filled). */
    public static List<Placed> blocks() {
        if (blocksCache == null) {
            blocksCache = buildBlocks();
        }
        return blocksCache;
    }

    public static boolean isDoor(int dx) {
        for (int d : DOOR_DX) {
            if (d == dx) {
                return true;
            }
        }
        return false;
    }

    private static boolean inAurora(int dx, int dy, int dz) {
        return (dx == 17 || dx == 18) && (dy == 0 || dy == 1) && (dz == 0 || dz == 1);
    }

    /** Builds the full parked-train block list in local coordinates. */
    public static List<Placed> buildBlocks() {
        List<Placed> list = new ArrayList<>();
        BlockState metalFloor = ModBlocks.METAL_FLOOR.get().defaultBlockState();
        BlockState woodFloor = ModBlocks.WOOD_FLOOR.get().defaultBlockState();
        BlockState metalWall = ModBlocks.METAL_WALL.get().defaultBlockState();
        BlockState metalWin = ModBlocks.METAL_WALL_WINDOW.get().defaultBlockState();
        BlockState woodWall = ModBlocks.WOOD_WALL.get().defaultBlockState();
        BlockState frostWin = ModBlocks.FROST_WINDOW.get().defaultBlockState();
        BlockState metalCeil = ModBlocks.METAL_CEILING.get().defaultBlockState();
        BlockState woodCeil = ModBlocks.WOOD_CEILING.get().defaultBlockState();
        BlockState roof = ModBlocks.ROOF_SNOW.get().defaultBlockState();
        BlockState carEnd = ModBlocks.CAR_END.get().defaultBlockState();
        BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();

        for (int dx = 0; dx < LEN; dx++) {
            boolean cabOrCargo = dx < 24;
            for (int dz = -1; dz <= 1; dz++) {
                if (!inAurora(dx, 0, dz)) {
                    place(list, dx, 0, dz, cabOrCargo ? metalFloor : woodFloor);
                }
                place(list, dx, 1, dz, cabOrCargo ? metalWall : woodWall);
                place(list, dx, 2, dz, cabOrCargo ? metalWall : woodWall);
                place(list, dx, 3, dz, cabOrCargo ? metalCeil : woodCeil);
                place(list, dx, 4, dz, roof);
            }
        }

        // Interior walkway: the z=0 column is open air at head height
        for (int dx = 1; dx < LEN - 1; dx++) {
            place(list, dx, 1, 0, air);
            place(list, dx, 2, 0, air);
        }

        // End walls
        for (int dz = -1; dz <= 1; dz++) {
            place(list, 0, 1, dz, carEnd);
            place(list, 0, 2, dz, carEnd);
            place(list, LEN - 1, 1, dz, carEnd);
            place(list, LEN - 1, 2, dz, carEnd);
        }

        // Side walls: alternating windows; door columns stay open
        for (int dx = 1; dx < LEN - 1; dx++) {
            boolean cabOrCargo = dx < 24;
            for (int dz : new int[]{-1, 1}) {
                if (isDoor(dx)) {
                    place(list, dx, 1, dz, air);
                    place(list, dx, 2, dz, air);
                } else if (Math.floorMod(dx, 2) == 0) {
                    place(list, dx, 1, dz, cabOrCargo ? metalWin : frostWin);
                }
            }
        }

        // ---- cab (car 1) ----
        place(list, 3, 1, -1, ModBlocks.THROTTLE_LEVER.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        place(list, 4, 1, -1, ModBlocks.BRAKE_LEVER.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        place(list, 6, 1, -1, ModBlocks.GAUGE_FUEL.get().defaultBlockState());
        place(list, 7, 1, -1, ModBlocks.GAUGE_WEAR.get().defaultBlockState());
        place(list, 9, 1, -1, ModBlocks.ENGINE_HATCH.get().defaultBlockState());
        place(list, 10, 1, 0, ModBlocks.ENGINE_BLOCK.get().defaultBlockState());
        place(list, 4, 0, 0, ModBlocks.DRIVER_SEAT.get().defaultBlockState());
        place(list, 2, 2, 1, ModBlocks.POSTER.get().defaultBlockState());
        place(list, 11, 1, 1, ModBlocks.COAT_RACK.get().defaultBlockState());

        // ---- cargo (car 2) ----
        place(list, 13, 0, -1, ModBlocks.CARGO_CRATE.get().defaultBlockState());
        place(list, 13, 1, -1, ModBlocks.CARGO_CRATE.get().defaultBlockState());
        place(list, 14, 0, -1, ModBlocks.CARGO_CRATE.get().defaultBlockState());
        place(list, 22, 0, -1, ModBlocks.CARGO_CRATE.get().defaultBlockState());
        place(list, 22, 1, -1, ModBlocks.CARGO_CRATE.get().defaultBlockState());
        place(list, 20, 1, 1, ModBlocks.CARGO_SHELF.get().defaultBlockState());
        place(list, 21, 1, 1, ModBlocks.CARGO_SHELF.get().defaultBlockState());
        BlockState aurora = ModBlocks.AURORA_CARGO.get().defaultBlockState();
        for (int dx = 17; dx <= 18; dx++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dz = 0; dz <= 1; dz++) {
                    place(list, dx, dy, dz, aurora);
                }
            }
        }

        // ---- kitchen / sofa (car 3) ----
        place(list, 25, 0, -1, ModBlocks.KITCHEN_COUNTER.get().defaultBlockState());
        place(list, 26, 0, -1, ModBlocks.KITCHEN_COUNTER.get().defaultBlockState());
        place(list, 27, 0, -1, ModBlocks.KITCHEN_STOVE.get().defaultBlockState());
        place(list, 25, 1, -1, ModBlocks.THERMOS.get().defaultBlockState());
        place(list, 26, 1, -1, ModBlocks.BREAD_BOARD.get().defaultBlockState());
        place(list, 29, 0, 1, ModBlocks.SOFA.get().defaultBlockState());
        place(list, 30, 0, 1, ModBlocks.SOFA.get().defaultBlockState());
        place(list, 31, 0, 1, ModBlocks.SOFA.get().defaultBlockState());
        place(list, 30, 0, 0, ModBlocks.TABLE.get().defaultBlockState());
        place(list, 31, 0, 0, ModBlocks.TABLE.get().defaultBlockState());
        place(list, 33, 0, 1, ModBlocks.NIGHTSTAND.get().defaultBlockState());
        place(list, 24, 1, 1, ModBlocks.BOOKSHELF.get().defaultBlockState());
        place(list, 34, 1, 1, ModBlocks.PIPE.get().defaultBlockState());
        place(list, 34, 2, 1, ModBlocks.PIPE.get().defaultBlockState());

        // ---- bunks (car 4) ----
        place(list, 38, 0, -1, ModBlocks.TRAIN_BED.get().defaultBlockState());
        place(list, 39, 0, -1, ModBlocks.TRAIN_BED.get().defaultBlockState());
        place(list, 43, 0, 1, ModBlocks.TRAIN_BED.get().defaultBlockState());
        place(list, 44, 0, 1, ModBlocks.TRAIN_BED.get().defaultBlockState());
        place(list, 41, 0, 0, ModBlocks.NIGHTSTAND.get().defaultBlockState());
        place(list, 37, 1, 1, ModBlocks.RADIATOR.get().defaultBlockState());
        place(list, 46, 1, -1, ModBlocks.COAT_RACK.get().defaultBlockState());

        // ---- engine-powered lamps ----
        place(list, 9, 2, 1, ModBlocks.WALL_LAMP.get().defaultBlockState());
        place(list, 20, 2, -1, ModBlocks.WALL_LAMP.get().defaultBlockState());
        place(list, 32, 2, 1, ModBlocks.WALL_LAMP.get().defaultBlockState());
        place(list, 44, 2, -1, ModBlocks.WALL_LAMP.get().defaultBlockState());
        place(list, 4, 2, 0, ModBlocks.STRING_LIGHTS.get().defaultBlockState());
        place(list, 16, 2, 0, ModBlocks.STRING_LIGHTS.get().defaultBlockState());
        place(list, 28, 2, 0, ModBlocks.STRING_LIGHTS.get().defaultBlockState());
        place(list, 40, 2, 0, ModBlocks.STRING_LIGHTS.get().defaultBlockState());

        return list;
    }

    private static void place(List<Placed> list, int dx, int dy, int dz, BlockState state) {
        list.removeIf(p -> p.dx() == dx && p.dy() == dy && p.dz() == dz);
        list.add(new Placed(dx, dy, dz, state));
    }

    /** True if the local column is an open doorway (players may pass the Z walls here). */
    public static boolean nearDoor(double dxRel) {
        for (int d : DOOR_DX) {
            if (Math.abs(dxRel - (d + 0.5D)) < 1.0D) {
                return true;
            }
        }
        return false;
    }
}
