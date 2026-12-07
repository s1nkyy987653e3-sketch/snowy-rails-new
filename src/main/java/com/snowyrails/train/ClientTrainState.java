package com.snowyrails.train;

import com.snowyrails.network.Packets;

/**
 * Client-side mirror of the authoritative train state (fed by TrainStatePacket).
 * Also holds the synced engine values used by the 3D gauges and lamp substitution.
 */
public final class ClientTrainState {

    private ClientTrainState() {}

    public static volatile boolean assembled;
    public static volatile double exactX;
    public static volatile boolean cutsceneActive;
    public static volatile String cutsceneId = "";
    public static volatile int cutsceneDuration;
    public static volatile int cutsceneTick;
    public static volatile int cutsceneLine;
    public static volatile double cutsceneTrainX;
    public static volatile double cutsceneGateX;
    public static volatile float velocity;
    public static volatile float throttle;
    public static volatile float brake;

    public static volatile int fuelTicks;
    public static volatile float wearPercent;
    public static volatile boolean engineRunning;
    public static volatile boolean engineEverRun;

    public static volatile float cargoHP;
    public static volatile float cargoMaxHP = 100.0F;

    public static volatile boolean yetiBarVisible;
    public static volatile float yetiBarProgress;
    public static volatile String yetiBarName = "";

    /** Parsed snapshot of the assembled train (TrainBlocksPacket), versioned for cheap checks. */
    public static volatile java.util.List<TrainLayout.Placed> syncedBlocks = java.util.List.of();
    public static volatile int blocksVersion;

    public static volatile TrainInteract.Panel crosshairPanel = TrainInteract.Panel.NONE;

    public static volatile int coldRemaining;
    public static volatile int coldMax = 200;
    public static volatile int frozenTicks;

    public static void applyTrain(Packets.TrainStatePacket p) {
        assembled = p.assembled();
        exactX = p.exactX();
        velocity = p.velocity();
    }

    public static void applyEngine(Packets.EngineStatePacket p) {
        fuelTicks = p.fuel();
        wearPercent = p.wear();
        engineRunning = p.running();
    }

    public static void applyBlocks(Packets.TrainBlocksPacket p) {
        java.util.List<TrainLayout.Placed> parsed = new java.util.ArrayList<>();
        for (net.minecraft.nbt.CompoundTag entry : p.blocks()) {
            net.minecraft.world.level.block.state.BlockState st = net.minecraft.nbt.NbtUtils.readBlockState(
                    net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), entry.getCompound("state"));
            if (st.isAir()) {
                continue;
            }
            parsed.add(new TrainLayout.Placed(entry.getInt("dx"), entry.getInt("dy"), entry.getInt("dz"), st));
        }
        syncedBlocks = parsed;
        blocksVersion++;
    }

    public static void applyCold(Packets.ColdPacket p) {
        coldRemaining = p.remaining();
        coldMax = p.max();
        frozenTicks = p.frozen();
    }

    public static void applyBoss(Packets.BossBarPacket p) {
        yetiBarVisible = p.visible();
        yetiBarProgress = p.progress();
        yetiBarName = p.name();
    }

    public static void endCutscene() {
        cutsceneActive = false;
        cutsceneId = "";
        cutsceneTick = 0;
    }

    /** Fuel fraction 0..1 for the amber manometer. */
    public static float fuelFraction() {
        return Math.max(0.0F, Math.min(1.0F,
                fuelTicks / (float) com.snowyrails.config.SnowyRailsConfig.SERVER.maxFuelTicks.get()));
    }

    /** Wear fraction 0..1 for the frosted manometer. */
    public static float wearFraction() {
        return Math.max(0.0F, Math.min(1.0F, wearPercent / 100.0F));
    }
}
