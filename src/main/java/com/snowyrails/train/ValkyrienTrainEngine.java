package com.snowyrails.train;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.fml.ModList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Method;

/**
 * Optional Mode B: Valkyrien Skies 2.4.x ship physics.
 * Compiled without a VS2 dependency (the sandbox cannot reach the VS maven);
 * every access goes through reflection and only runs when the mod is present.
 * PD controller with clamped force; never caches positionInShip, always passes
 * a (0,0,0) force offset.
 */
public final class ValkyrienTrainEngine {

    private static final Logger LOG = LogManager.getLogger("snowyrails/vs2");
    private static boolean probed;
    private static boolean available;
    private static Method setVelocityMethod;
    private static Method getShipMethod;
    private static boolean warned;

    private ValkyrienTrainEngine() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("valkyrienskies");
    }

    private static synchronized boolean probe() {
        if (probed) {
            return available;
        }
        probed = true;
        try {
            Class<?> shipClass = Class.forName("org.valkyrienskies.core.api.ships.ServerShip");
            getShipMethod = shipClass.getMethod("getShip");
            available = true;
        } catch (Throwable t) {
            available = false;
            if (!warned) {
                warned = true;
                LOG.warn("Valkyrien Skies present but API not found, staying in Mode A", t);
            }
        }
        return available;
    }

    /**
     * Called from TrainMotion once per tick when VS2 is loaded.
     * PD on (targetX - x) with clamped force; force offset (0,0,0).
     */
    public static void tick(ServerLevel level, TrainSavedData data) {
        if (!isLoaded() || !probe() || !data.trainAssembled) {
            return;
        }
        try {
            TrainContraptionEntity train = TrainAssembler.findEntity(level, data);
            if (train == null) {
                return;
            }
            Object ship = getShipMethod.invoke(train);
            if (ship == null) {
                return;
            }
            double targetV = data.engineRunning
                    ? data.throttle * SnowyRailsConfig.SERVER.maxSpeed.get() : 0.0D;
            double currentV = data.velocityBps;
            double error = targetV - currentV;
            // PD gains (derivative on velocity error) with hard clamps
            double kp = 0.8D;
            double kd = 0.25D;
            double force = kp * error + kd * (error - data.vsLastError);
            data.vsLastError = error;
            double maxForce = SnowyRailsConfig.SERVER.maxSpeed.get() * 4.0D;
            if (force > maxForce) {
                force = maxForce;
            }
            if (force < -maxForce) {
                force = -maxForce;
            }
            if (setVelocityMethod == null) {
                setVelocityMethod = ship.getClass().getMethod("setVelocity",
                        org.joml.Vector3d.class);
            }
            // force offset (0,0,0): velocity delta only, no torque arm
            setVelocityMethod.invoke(ship, new org.joml.Vector3d(force * 0.05D, 0.0D, 0.0D));
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                LOG.warn("VS2 Mode B failed, falling back to Mode A", t);
            }
        }
    }
}
