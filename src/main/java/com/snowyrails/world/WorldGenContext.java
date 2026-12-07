package com.snowyrails.world;

import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.server.level.ServerLevel;

/**
 * Set while the server level loads (before spawn chunks generate) so the chunk generator
 * can read the world seed and the run state from worker threads.
 */
public final class WorldGenContext {

    private WorldGenContext() {}

    private static volatile long worldSeed;
    private static volatile ServerLevel overworld;
    private static volatile TrainSavedData data;
    private static volatile boolean ready;

    public static void init(ServerLevel level) {
        overworld = level;
        worldSeed = level.getSeed();
        data = TrainSavedData.get(level);
        ready = true;
    }

    /** Refresh the cached SavedData reference (it can be reloaded). */
    public static void refresh(ServerLevel level) {
        if (overworld != level) {
            init(level);
        } else {
            data = TrainSavedData.get(level);
        }
    }

    public static boolean isReady() {
        return ready;
    }

    public static long worldSeed() {
        return worldSeed;
    }

    public static ServerLevel overworld() {
        return overworld;
    }

    public static TrainSavedData data() {
        return data;
    }

    public static void clear() {
        ready = false;
        overworld = null;
        data = null;
    }
}
