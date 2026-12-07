package com.snowyrails.savedata;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * All persistent run state: train, engine, progress, cargo, stations, cutscenes and cold.
 */
public class TrainSavedData extends SavedData {

    // ---- train ----
    public double exactTrainX = WorldGenMath.START_X;
    public BlockPos trainOrigin = new BlockPos(WorldGenMath.START_X, WorldGenMath.FLOOR_Y, 0);
    public float velocityBps;
    public float throttle;
    public float brake;
    public boolean trainAssembled;
    public UUID entityUUID;
    public ListTag savedTrainBlocks = new ListTag();
    public int stopHoldTicks;

    // ---- engine ----
    public int fuelTicks;
    public double fuelAccum;
    public float wearPercent;
    public boolean engineRunning;
    public int hiddenDeathTicks;
    public boolean engineEverRun;
    public int engineHoldTicks;

    // ---- progress / run ----
    public boolean hasT1;
    public boolean hasT2;
    public boolean hasT3;
    public int stationsVisited;
    public float cargoHP;
    public boolean yetiDead;
    public boolean depotReached;
    public double lastMaxDistanceX;
    public long runSeedOffset;
    public int[] stationPlan;
    public ListTag spawnedStations = new ListTag();
    public boolean lobbySpawnSet;
    public int panelHitCounter;
    public boolean lossQueued;   // cargo destroyed -> instant loss
    public boolean deathQueued;  // hidden timer expired -> death cutscene
    public boolean finalQueued;  // reached the depot -> final cutscene

    // ---- active cutscene ----
    public String activeCutscene = "";
    public int cutsceneTick;
    public int cutsceneDuration;
    public int cutsceneLine;
    public boolean cutsceneActors;
    public boolean resetPending;
    public int deathCount;
    public int enginePanel;
    public boolean engineHoldHeld; // transient: a hold packet arrived this tick
    public transient double vsLastError; // VS2 PD controller state

    // ---- per-player cold (seconds*20 remaining) ----
    public Map<UUID, Float> coldTicks = new HashMap<>();

    public TrainSavedData() {
        this.cargoHP = SnowyRailsConfig.SERVER.cargoMaxHP.get().floatValue();
        int perTier = SnowyRailsConfig.SERVER.tiersPerLevel.get();
        this.stationPlan = new int[perTier * 3 + 2];
        for (int i = 0; i < this.stationPlan.length; i++) {
            this.stationPlan[i] = WorldGenMath.basePlan(i, perTier);
        }
    }

    public static TrainSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TrainSavedData::load, TrainSavedData::new, "snowyrails_train");
    }

    /** Gated effective level of a sector for the current clothing progress. */
    public int effectiveLevel(int sector) {
        int planned = sector < stationPlan.length ? stationPlan[sector] : WorldGenMath.basePlan(sector,
                SnowyRailsConfig.SERVER.tiersPerLevel.get());
        return WorldGenMath.gateLevel(planned, hasT2, hasT3);
    }

    public boolean isSpawnedStation(int sector) {
        for (int i = 0; i < spawnedStations.size(); i++) {
            if (spawnedStations.getInt(i) == sector) {
                return true;
            }
        }
        return false;
    }

    public void markStationSpawned(int sector) {
        if (!isSpawnedStation(sector)) {
            spawnedStations.add(net.minecraft.nbt.IntTag.valueOf(sector));
            setDirty();
        }
    }

    public float coldOf(UUID id) {
        return coldTicks.getOrDefault(id, maxCold());
    }

    public void setCold(UUID id, float value) {
        coldTicks.put(id, value);
    }

    public float maxCold() {
        return SnowyRailsConfig.SERVER.baseColdSeconds.get() * 20.0F;
    }

    public void resetProgress() {
        stationsVisited = 0;
        spawnedStations = new ListTag();
        hasT1 = false;
        hasT2 = false;
        hasT3 = false;
        coldTicks.clear();
        yetiDead = false;
        depotReached = false;
        cargoHP = SnowyRailsConfig.SERVER.cargoMaxHP.get().floatValue();
        lossQueued = false;
        deathQueued = false;
        finalQueued = false;
        activeCutscene = "";
        cutsceneTick = 0;
        cutsceneDuration = 0;
        panelHitCounter = 0;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putDouble("exactTrainX", exactTrainX);
        tag.putInt("originX", trainOrigin.getX());
        tag.putInt("originY", trainOrigin.getY());
        tag.putInt("originZ", trainOrigin.getZ());
        tag.putFloat("velocity", velocityBps);
        tag.putFloat("throttle", throttle);
        tag.putFloat("brake", brake);
        tag.putBoolean("assembled", trainAssembled);
        if (entityUUID != null) {
            tag.putUUID("entityUUID", entityUUID);
        }
        tag.put("trainBlocks", savedTrainBlocks);
        tag.putInt("stopHold", stopHoldTicks);

        tag.putInt("fuelTicks", fuelTicks);
        tag.putDouble("fuelAccum", fuelAccum);
        tag.putFloat("wear", wearPercent);
        tag.putBoolean("engineRunning", engineRunning);
        tag.putInt("hiddenDeath", hiddenDeathTicks);
        tag.putBoolean("engineEverRun", engineEverRun);
        tag.putInt("engineHold", engineHoldTicks);

        tag.putBoolean("hasT1", hasT1);
        tag.putBoolean("hasT2", hasT2);
        tag.putBoolean("hasT3", hasT3);
        tag.putInt("stationsVisited", stationsVisited);
        tag.putFloat("cargoHP", cargoHP);
        tag.putBoolean("yetiDead", yetiDead);
        tag.putBoolean("depotReached", depotReached);
        tag.putDouble("lastMaxDistanceX", lastMaxDistanceX);
        tag.putLong("runSeedOffset", runSeedOffset);
        tag.putIntArray("stationPlan", stationPlan);
        tag.put("spawnedStations", spawnedStations);
        tag.putBoolean("lobbySpawnSet", lobbySpawnSet);
        tag.putInt("panelHits", panelHitCounter);
        tag.putBoolean("lossQueued", lossQueued);
        tag.putBoolean("deathQueued", deathQueued);
        tag.putBoolean("finalQueued", finalQueued);

        tag.putString("activeCutscene", activeCutscene);
        tag.putInt("cutsceneTick", cutsceneTick);
        tag.putInt("cutsceneDuration", cutsceneDuration);
        tag.putInt("cutsceneLine", cutsceneLine);
        tag.putBoolean("cutsceneActors", cutsceneActors);
        tag.putBoolean("resetPending", resetPending);
        tag.putInt("deathCount", deathCount);
        tag.putInt("enginePanel", enginePanel);

        CompoundTag cold = new CompoundTag();
        for (Map.Entry<UUID, Float> e : coldTicks.entrySet()) {
            cold.putFloat(e.getKey().toString(), e.getValue());
        }
        tag.put("cold", cold);
        return tag;
    }

    public static TrainSavedData load(CompoundTag tag) {
        TrainSavedData d = new TrainSavedData();
        d.exactTrainX = tag.getDouble("exactTrainX");
        d.trainOrigin = new BlockPos(tag.getInt("originX"), tag.getInt("originY"), tag.getInt("originZ"));
        d.velocityBps = tag.getFloat("velocity");
        d.throttle = tag.getFloat("throttle");
        d.brake = tag.getFloat("brake");
        d.trainAssembled = tag.getBoolean("assembled");
        if (tag.hasUUID("entityUUID")) {
            d.entityUUID = tag.getUUID("entityUUID");
        }
        d.savedTrainBlocks = tag.getList("trainBlocks", Tag.TAG_COMPOUND);
        d.stopHoldTicks = tag.getInt("stopHold");

        d.fuelTicks = tag.getInt("fuelTicks");
        d.fuelAccum = tag.getDouble("fuelAccum");
        d.wearPercent = tag.getFloat("wear");
        d.engineRunning = tag.getBoolean("engineRunning");
        d.hiddenDeathTicks = tag.getInt("hiddenDeath");
        d.engineEverRun = tag.getBoolean("engineEverRun");
        d.engineHoldTicks = tag.getInt("engineHold");

        d.hasT1 = tag.getBoolean("hasT1");
        d.hasT2 = tag.getBoolean("hasT2");
        d.hasT3 = tag.getBoolean("hasT3");
        d.stationsVisited = tag.getInt("stationsVisited");
        d.cargoHP = tag.contains("cargoHP") ? tag.getFloat("cargoHP")
                : SnowyRailsConfig.SERVER.cargoMaxHP.get().floatValue();
        d.yetiDead = tag.getBoolean("yetiDead");
        d.depotReached = tag.getBoolean("depotReached");
        d.lastMaxDistanceX = tag.getDouble("lastMaxDistanceX");
        d.runSeedOffset = tag.getLong("runSeedOffset");
        if (tag.contains("stationPlan")) {
            d.stationPlan = tag.getIntArray("stationPlan");
        }
        d.spawnedStations = tag.getList("spawnedStations", Tag.TAG_INT);
        d.lobbySpawnSet = tag.getBoolean("lobbySpawnSet");
        d.panelHitCounter = tag.getInt("panelHits");
        d.lossQueued = tag.getBoolean("lossQueued");
        d.deathQueued = tag.getBoolean("deathQueued");
        d.finalQueued = tag.getBoolean("finalQueued");

        d.activeCutscene = tag.getString("activeCutscene");
        d.cutsceneTick = tag.getInt("cutsceneTick");
        d.cutsceneDuration = tag.getInt("cutsceneDuration");
        d.cutsceneLine = tag.getInt("cutsceneLine");
        d.cutsceneActors = tag.getBoolean("cutsceneActors");
        d.resetPending = tag.getBoolean("resetPending");
        d.deathCount = tag.getInt("deathCount");
        d.enginePanel = tag.getInt("enginePanel");

        if (tag.contains("cold")) {
            CompoundTag cold = tag.getCompound("cold");
            for (String key : cold.getAllKeys()) {
                try {
                    d.coldTicks.put(UUID.fromString(key), cold.getFloat(key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return d;
    }
}
