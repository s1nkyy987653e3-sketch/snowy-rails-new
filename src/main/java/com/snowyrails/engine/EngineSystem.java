package com.snowyrails.engine;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.registry.ModSounds;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainAssembler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Server-side engine: fuel burn (idle = x0.35 rate), wear growth (+100% per 720s
 * moving, idle x0.25), hidden 30s death timer after a fuel/wear stall, 4s restart hold.
 * Fuel keeps draining while parked - only the engine can stop it.
 */
public final class EngineSystem {

    private EngineSystem() {}

    /** Server tick, once per world tick. */
    public static void tick(ServerLevel level, TrainSavedData data) {
        if (data.engineRunning) {
            boolean moving = Math.abs(data.velocityBps) > 0.01F;
            double rate = moving ? 1.0D : SnowyRailsConfig.SERVER.idleFuelMult.get();
            data.fuelAccum += rate;
            while (data.fuelAccum >= 1.0D && data.fuelTicks > 0) {
                data.fuelTicks--;
                data.fuelAccum -= 1.0D;
            }
            if (data.fuelTicks <= 0) {
                data.fuelAccum = 0.0D;
                stall(level, data);
            } else {
                double wearPerSecond = 100.0D / SnowyRailsConfig.SERVER.wearFullSeconds.get();
                double wearRate = moving ? wearPerSecond : wearPerSecond * SnowyRailsConfig.SERVER.idleWearMult.get();
                data.wearPercent += (float) (wearRate / 20.0D);
                if (data.wearPercent >= 100.0F) {
                    data.wearPercent = 100.0F;
                    stall(level, data);
                } else {
                    data.setDirty();
                }
            }
        } else if (data.engineEverRun) {
            data.hiddenDeathTicks--;
            if (data.hiddenDeathTicks <= 0 && !data.deathQueued) {
                data.deathQueued = true;
                data.setDirty();
            } else {
                data.setDirty();
            }
        }
        // restart hold naturally decays when the client stops spamming packets
        if (data.engineHoldTicks > 0 && !data.engineHoldHeld) {
            data.engineHoldTicks = Math.max(0, data.engineHoldTicks - 1);
        }
        data.engineHoldHeld = false;
    }

    private static void stall(ServerLevel level, TrainSavedData data) {
        data.engineRunning = false;
        data.throttle = 0.0F;
        data.fuelTicks = 0;
        data.fuelAccum = 0.0D;
        data.hiddenDeathTicks = SnowyRailsConfig.SERVER.hiddenDeathTicks.get();
        data.setDirty();
        level.playSound(null, BlockPos.containing(data.exactTrainX, 66, 0),
                ModSounds.ENGINE_STOP.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    /** Server-side: start the engine (4s hold completed, fuel present, wear ok). */
    public static boolean tryRestart(ServerLevel level, TrainSavedData data, ServerPlayer player) {
        if (data.engineRunning) {
            return false;
        }
        if (data.fuelTicks <= 0 || data.wearPercent >= 100.0F) {
            return false;
        }
        data.engineRunning = true;
        data.engineEverRun = true;
        data.hiddenDeathTicks = 0;
        data.engineHoldTicks = 0;
        data.setDirty();
        level.playSound(null, player.blockPosition(), ModSounds.ENGINE_START.get(),
                SoundSource.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    /** Vandals: +vandalWear% engine wear, panel break every panelBreakEvery hits. */
    public static void vandalHit(ServerLevel level, TrainSavedData data) {
        data.wearPercent = Math.min(100.0F,
                data.wearPercent + (float) (double) SnowyRailsConfig.SERVER.vandalWear.get());
        data.panelHitCounter++;
        if (data.panelHitCounter % SnowyRailsConfig.SERVER.panelBreakEvery.get() == 0) {
            data.enginePanel = (data.enginePanel + 1) & 3;
            level.playSound(null, BlockPos.containing(data.exactTrainX, 66, 0),
                    ModSounds.ENGINE_STOP.get(), SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
        data.setDirty();
        syncEngine(level, data);
    }

    /** Alias used by EngineBlock. */
    public static void syncEngine(ServerLevel level, TrainSavedData data) {
        sync(level, data);
    }

    public static void sync(ServerLevel level, TrainSavedData data) {
        for (ServerPlayer player : level.players()) {
            com.snowyrails.network.Packets.sendEngineState(player, data);
        }
    }

    /** Start the parked train once the throttle moves (called by LeverBlock). */
    public static void tryAssemble(ServerLevel level, TrainSavedData data) {
        if (!data.trainAssembled && data.throttle > 0.0F) {
            TrainAssembler.assemble(level, data);
        }
    }
}
