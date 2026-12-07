package com.snowyrails.world;

import com.snowyrails.registry.ModBlocks;
import com.snowyrails.train.TrainLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pure, deterministic structure functions used from fillFromNoise.
 * Every function returns the desired state for a world position, or null when the
 * position belongs to no structure (caller keeps whatever is already there).
 */
public final class StationBuilder {

    private StationBuilder() {}

    private static BlockState block(net.minecraft.world.level.block.Block block) {
        return block.defaultBlockState();
    }

    // ---------------------------------------------------------------- lobby
    public static final int LOBBY_MIN_X = WorldGenMath.START_X - 6;
    public static final int LOBBY_MAX_X = WorldGenMath.START_X + 6;
    public static final int LOBBY_MIN_Z = WorldGenMath.LOBBY_Z - 5;
    public static final int LOBBY_MAX_Z = WorldGenMath.LOBBY_Z + 5;

    public static BlockPos lobbySpawn() {
        return new BlockPos(WorldGenMath.START_X, WorldGenMath.PLAIN_Y + 1, WorldGenMath.LOBBY_Z);
    }

    public static BlockState lobbyAt(int wx, int wy, int wz) {
        if (wx < LOBBY_MIN_X || wx > LOBBY_MAX_X || wz < LOBBY_MIN_Z || wz > LOBBY_MAX_Z || wy < WorldGenMath.PLAIN_Y || wy > 68) {
            return null;
        }
        boolean edgeX = wx == LOBBY_MIN_X || wx == LOBBY_MAX_X;
        boolean edgeZ = wz == LOBBY_MIN_Z || wz == LOBBY_MAX_Z;
        boolean floorRow = wy == WorldGenMath.PLAIN_Y;
        boolean roofRow = wy == 68;

        if (floorRow) {
            return block(ModBlocks.HUT_FLOOR.get());
        }
        if (roofRow) {
            return block(ModBlocks.HUT_ROOF.get());
        }
        if (edgeX || edgeZ) {
            // doorway on the east side facing the tracks
            if (wx == LOBBY_MAX_X && wy <= 65 && Math.abs(wz - WorldGenMath.LOBBY_Z) <= 1) {
                return Blocks.AIR.defaultBlockState();
            }
            boolean window = wy == 66 && Math.floorMod(wx + wz, 2) == 0;
            return window ? block(ModBlocks.HUT_WINDOW.get()) : block(ModBlocks.HUT_WALL.get());
        }
        // interior
        if (wy == 64 && wx == LOBBY_MIN_X + 2 && wz == WorldGenMath.LOBBY_Z - 3) {
            return block(ModBlocks.WAITING_BENCH.get());
        }
        if (wy == 64 && wx == LOBBY_MIN_X + 4 && wz == WorldGenMath.LOBBY_Z - 3) {
            return block(ModBlocks.WAITING_BENCH.get());
        }
        if (wy == 67 && wx == WorldGenMath.START_X && wz == WorldGenMath.LOBBY_Z) {
            return block(ModBlocks.DEPOT_LAMP.get());
        }
        if (wy == 64 && wx == WorldGenMath.START_X + 4 && wz == WorldGenMath.LOBBY_Z + 3) {
            return block(ModBlocks.STATION_SIGN.get());
        }
        return Blocks.AIR.defaultBlockState();
    }

    // ---------------------------------------------------------------- L1 hut
    public static BlockState hutAt(int cx, int cz, int wx, int wy, int wz) {
        int dx = wx - cx;
        int dz = wz - cz;
        if (Math.abs(dx) > 4 || Math.abs(dz) > 3 || wy < WorldGenMath.PLAIN_Y || wy > 67) {
            return null;
        }
        boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 3;
        if (wy == WorldGenMath.PLAIN_Y) {
            return block(ModBlocks.HUT_FLOOR.get());
        }
        if (wy == 67) {
            return block(ModBlocks.HUT_ROOF.get());
        }
        if (edge) {
            // doorway on the +X side
            if (dx == 4 && wy <= 65 && Math.abs(dz) <= 1) {
                return Blocks.AIR.defaultBlockState();
            }
            boolean window = wy == 65 && Math.floorMod(wx * 3 + wz, 2) == 0;
            return window ? block(ModBlocks.HUT_WINDOW.get()) : block(ModBlocks.HUT_WALL.get());
        }
        // interior furniture (y64 = on the floor slab)
        if (wy == 64) {
            if (dx == -2 && dz == 0) {
                return Blocks.CHEST.defaultBlockState();
            }
            if (dx == -2 && dz == -2) {
                return block(ModBlocks.COAL_PILE.get());
            }
            if (dx == 2 && dz == 2) {
                return Blocks.BARREL.defaultBlockState();
            }
            if (dx == 2 && dz == -2) {
                return block(ModBlocks.CARGO_CRATE.get());
            }
        }
        if (wy == 65 && dx == 0 && dz == -3 + 1) {
            return block(ModBlocks.RADIATOR.get());
        }
        return Blocks.AIR.defaultBlockState();
    }

    // ---------------------------------------------------------------- L2/L3 khrushchevka
    /** 5 floors: slabs at y63+3k, shell walls, partitions with 2-block deep doorways. */
    public static BlockState khAt(int cx, int cz, long variant, int wx, int wy, int wz) {
        int dx = wx - cx;
        int dz = wz - cz;
        if (Math.abs(dx) > 7 || Math.abs(dz) > 5 || wy < WorldGenMath.PLAIN_Y || wy > 78) {
            return null;
        }
        boolean edge = Math.abs(dx) == 7 || Math.abs(dz) == 5;

        // roof
        if (wy == 78) {
            return block(ModBlocks.KH_ROOF.get());
        }
        // floor slabs
        int slab = wy - WorldGenMath.PLAIN_Y;
        boolean slabRow = slab % 3 == 0 && wy <= 75;
        if (slabRow && !edge) {
            return block(ModBlocks.KH_FLOOR.get());
        }
        if (edge) {
            if (slabRow) {
                return block(ModBlocks.KH_WALL.get()); // foundation under walls
            }
            // ground floor doorway on +X side
            if (dx == 7 && (wy == 64 || wy == 65) && Math.abs(dz) <= 1) {
                return Blocks.AIR.defaultBlockState();
            }
            boolean windowRow = (wy - 65) % 3 == 0;
            boolean windowPattern = Math.floorMod(wx * 5 + wz * 3, 3) == 0;
            if (windowRow && windowPattern && !(dx == 7 && Math.abs(dz) <= 1)) {
                return block(ModBlocks.KH_WALL_WINDOW.get());
            }
            return block(ModBlocks.KH_WALL.get());
        }

        // interior
        int floorIndex = (wy - WorldGenMath.PLAIN_Y) / 3;
        int rowInFloor = (wy - WorldGenMath.PLAIN_Y) % 3; // 0 = slab, 1..2 = wall rows

        // partition wall with a 3-wide, 1-deep doorway (opens 1 block into both rooms)
        if (dx == 0 && rowInFloor != 0) {
            boolean doorRow = rowInFloor == 1 || rowInFloor == 2;
            if (doorRow && Math.abs(dz) <= 1) {
                return Blocks.AIR.defaultBlockState();
            }
            return block(ModBlocks.KH_WALL.get());
        }

        if (rowInFloor == 0) {
            // furniture on the slab
            if (Math.abs(dx) == 4 && Math.abs(dz) == 3) {
                if ((dx + dz + (int) (variant & 1)) % 2 == 0) {
                    return Blocks.CHEST.defaultBlockState();
                }
                return block(ModBlocks.CARGO_CRATE.get());
            }
            if (Math.abs(dx) == 5 && dz == -4 && floorIndex % 2 == 0) {
                return Blocks.BARREL.defaultBlockState();
            }
            if (Math.abs(dx) == 3 && dz == 4 && floorIndex == 4) {
                return block(ModBlocks.COAL_PILE.get());
            }
            return Blocks.AIR.defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }

    // ---------------------------------------------------------------- L3 city (2-3 khs)
    public static BlockState cityAt(int cx, int cz, long variant, int wx, int wy, int wz) {
        BlockState s = khAt(cx, cz, variant, wx, wy, wz);
        if (s != null) {
            return s;
        }
        int sign = (variant & 1) == 0 ? 1 : -1;
        s = khAt(cx + 30, cz + sign * 14, variant ^ 0x51DEL, wx, wy, wz);
        if (s != null) {
            return s;
        }
        if (((variant >>> 3) & 1) == 0) {
            return khAt(cx + 14, cz - sign * 20, variant ^ 0xA11CEL, wx, wy, wz);
        }
        return null;
    }

    // ---------------------------------------------------------------- yeti yard
    public static BlockState yetiYardAt(int yetiX, long variant, int wx, int wy, int wz) {
        if (Math.abs(wx - yetiX) > 45 || Math.abs(wz) > 26 || wy < WorldGenMath.PLAIN_Y || wy > 84) {
            return null;
        }
        // sparse ice pillars around the arena
        for (int i = 0; i < 10; i++) {
            long h = WorldGenMath.hash2(i, 7, variant);
            int px = yetiX - 40 + WorldGenMath.floorMod(h, 80);
            int pz = WorldGenMath.floorMod(h >>> 8, 2) == 0 ? -18 - WorldGenMath.floorMod(h >>> 12, 6)
                    : 18 + WorldGenMath.floorMod(h >>> 12, 6);
            if (wx == px && wz == pz) {
                int height = 6 + WorldGenMath.floorMod(h >>> 16, 6);
                if (wy >= 64 && wy < 64 + height) {
                    return block(ModBlocks.ICE_PILLAR.get());
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- depot
    public static final int DEPOT_HALF_LEN = 30;   // x: -30 .. +29 relative to gate
    public static final int DEPOT_LEN = 60;
    public static final int DEPOT_HALF_Z = 20;
    public static final int DEPOT_ROOF_Y = 86;

    public static boolean inDepot(int gateX, int wx, int wz) {
        return wx >= gateX && wx < gateX + DEPOT_LEN && Math.abs(wz) <= DEPOT_HALF_Z;
    }

    public static BlockState depotAt(int gateX, int wx, int wy, int wz) {
        if (!inDepot(gateX, wx, wz) || wy < WorldGenMath.PLAIN_Y || wy > DEPOT_ROOF_Y) {
            return null;
        }
        int dx = wx - gateX;
        boolean westWall = dx == 0;
        boolean eastWall = dx == DEPOT_LEN - 1;
        boolean sideWall = Math.abs(wz) == DEPOT_HALF_Z;
        boolean floorRow = wy == WorldGenMath.PLAIN_Y;
        boolean roofRow = wy == DEPOT_ROOF_Y;

        if (floorRow) {
            return block(ModBlocks.WOOD_FLOOR.get());
        }
        if (roofRow) {
            return block(ModBlocks.DEPOT_ROOF.get());
        }
        if (westWall) {
            // open gate for the train
            if (Math.abs(wz) <= 7 && wy <= 82) {
                return Blocks.AIR.defaultBlockState();
            }
            if (Math.abs(wz) == 8 && wy <= 80) {
                return block(ModBlocks.DEPOT_GATE.get());
            }
            return block(ModBlocks.DEPOT_WALL.get());
        }
        if (eastWall || sideWall) {
            return block(ModBlocks.DEPOT_WALL.get());
        }
        // interior beams and warm lamps
        if (Math.abs(wz) == 15 && Math.floorMod(dx, 10) == 0 && wy <= 84) {
            return block(ModBlocks.DEPOT_BEAM.get());
        }
        if (wy == 84 && Math.floorMod(dx, 8) == 4 && Math.abs(wz) == 10) {
            return block(ModBlocks.DEPOT_LAMP.get());
        }
        return Blocks.AIR.defaultBlockState();
    }

    // ---------------------------------------------------------------- helpers for the generator
    /** Places the parked start train; returns state or null. */
    public static BlockState trainAt(int startX, int wx, int wy, int wz) {
        int dx = wx - startX;
        if (dx < 0 || dx >= TrainLayout.LEN || wy < WorldGenMath.FLOOR_Y
                || wy >= WorldGenMath.FLOOR_Y + TrainLayout.HEIGHT || wz < -1 || wz > 1) {
            return null;
        }
        for (TrainLayout.Placed p : TrainLayout.blocks()) {
            if (p.dx() == dx && p.dy() == wy - WorldGenMath.FLOOR_Y && p.dz() == wz) {
                return p.state();
            }
        }
        return null;
    }
}
