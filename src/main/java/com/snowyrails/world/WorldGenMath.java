package com.snowyrails.world;

import com.snowyrails.config.SnowyRailsConfig;

/**
 * Deterministic, shared world-generation math.
 * Repeating elements MUST use Math.floorMod, never %.
 */
public final class WorldGenMath {

    private WorldGenMath() {}

    public static final int START_X = 0;
    public static final int PLAIN_Y = 63;       // snow plain
    public static final int EMBANK_TOP_Y = 64;  // gravel embankment top
    public static final int RAIL_Y = 65;        // rails / sleepers
    public static final int FLOOR_Y = 66;       // train floor
    public static final int LOBBY_Z = -18;      // start lobby offset (abs condition)
    public static final int LAMP_SPACING = 24;

    /** Stable 64-bit hash of two coordinates plus a seed. */
    public static long hash2(long wx, long wz, long seed) {
        long h = seed ^ (wx * 0x9E3779B97F4A7C15L) ^ (wz * 0xC2B2AE3D27D4EB4FL);
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return h;
    }

    public static int floorMod(long v, int m) {
        return Math.floorMod((int) (v % Integer.MAX_VALUE), m);
    }

    public static int floorMod(long v, int min, int maxExclusive) {
        int span = Math.max(1, maxExclusive - min);
        return min + floorMod(v, span);
    }

    public static long sectorSeed(long worldSeed, int sector, long runSeedOffset) {
        return worldSeed ^ (sector * 0x9E3779B97F4A7C15L) ^ (runSeedOffset * 0xC2B2AE3D27D4EB4FL);
    }

    /** Length of a sector (distance to the next one). */
    public static int sectorLength(long worldSeed, int sector, long runSeedOffset) {
        int min = SnowyRailsConfig.SERVER.sectorStepMin.get();
        int max = SnowyRailsConfig.SERVER.sectorStepMax.get() + 1;
        return floorMod(hash2(sector, 0x5EEDL, sectorSeed(worldSeed, sector, runSeedOffset)), min, max);
    }

    /** World X where sector `sector` begins. */
    public static int sectorStartX(long worldSeed, int sector, long runSeedOffset) {
        int x = START_X;
        for (int i = 0; i < sector; i++) {
            x += sectorLength(worldSeed, i, runSeedOffset);
        }
        return x;
    }

    /** Base plan level for a sector: 4xL1 -> 4xL2 -> 4xL3 -> YETI -> DEPOT. */
    public static int basePlan(int sector, int perTier) {
        int tiers = Math.max(1, perTier);
        int stations = tiers * 3;
        if (sector < tiers) return 1;
        if (sector < tiers * 2) return 2;
        if (sector < stations) return 3;
        if (sector == stations) return 4;   // Yeti
        return 5;                            // Depot
    }

    /** Gate L2 behind T2 clothing and L3 behind T3. */
    public static int gateLevel(int planned, boolean hasT2, boolean hasT3) {
        if (planned >= 5) return planned; // depot always
        if (planned >= 4) return planned; // yeti arena always
        if (planned == 3) return hasT3 ? 3 : (hasT2 ? 2 : 1);
        if (planned == 2) return hasT2 ? 2 : 1;
        return 1;
    }

    /** X of the station building anchor inside its sector. */
    public static int stationX(long worldSeed, int sector, long runSeedOffset) {
        int start = sectorStartX(worldSeed, sector, runSeedOffset);
        long s = sectorSeed(worldSeed, sector, runSeedOffset);
        return start + 150 + floorMod(hash2(sector, 0x51A7L, s), 400);
    }

    /** Signed Z of a station for its level (distance from the tracks). */
    public static int stationZ(long worldSeed, int sector, int level, long runSeedOffset) {
        long s = sectorSeed(worldSeed, sector, runSeedOffset);
        int min;
        int max;
        if (level <= 1) {
            min = SnowyRailsConfig.SERVER.hutDistMin.get();
            max = SnowyRailsConfig.SERVER.hutDistMax.get() + 1;
        } else if (level == 2) {
            min = SnowyRailsConfig.SERVER.khDistMin.get();
            max = SnowyRailsConfig.SERVER.khDistMax.get() + 1;
        } else {
            min = SnowyRailsConfig.SERVER.cityDistMin.get();
            max = SnowyRailsConfig.SERVER.cityDistMax.get() + 1;
        }
        int dist = floorMod(hash2(sector, 0x2107L, s), min, max);
        int sign = floorMod(hash2(sector, 0x51DEl, s), 2) == 0 ? -1 : 1;
        return sign * dist;
    }

    /** Lamp post X positions every LAMP_SPACING blocks. */
    public static boolean isLampPostX(int wx) {
        return Math.floorMod(wx - START_X, LAMP_SPACING) == 0;
    }

    /** True if this X/Z column belongs to the railway corridor. */
    public static boolean onTrack(int wz) {
        return wz >= -3 && wz <= 3;
    }

    /** Y of the floor the standing passengers rest on. */
    public static int standFloorY() {
        return FLOOR_Y + 1;
    }
}
