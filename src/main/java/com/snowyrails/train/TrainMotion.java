package com.snowyrails.train;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.cold.ColdSystem;
import com.snowyrails.entity.YetiEntity;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Two-mode motion core - Mode A. The train's world position is exactTrainX, updated
 * analytically from velocity; the entity only follows it. Players standing in the
 * corridor are shifted with the world, never via connection.teleport().
 */
public final class TrainMotion {

    private TrainMotion() {}

    public static void tick(ServerLevel level, TrainSavedData data) {
        if (com.snowyrails.cutscene.CutsceneManager.isActive(data)) {
            return; // cutscenes own the world state
        }

        if (!data.trainAssembled) {
            if (data.throttle > 0.0F) {
                TrainAssembler.assemble(level, data);
            }
            return;
        }

        float maxSpeed = SnowyRailsConfig.SERVER.maxSpeed.get();
        float target = data.engineRunning ? data.throttle * maxSpeed : 0.0F;

        // Yeti stop field: freeze in place while the Yeti blocks the route
        if (target != 0.0F && yetiBlocksRoute(level, data)) {
            target = 0.0F;
        }

        float brake = Mth.clamp(data.brake, 0.0F, 1.0F);
        target *= (1.0F - brake);

        float accel = (target > data.velocityBps
                ? SnowyRailsConfig.SERVER.accel.get()
                : SnowyRailsConfig.SERVER.decel.get()) * 0.05F;
        float dv = target - data.velocityBps;
        if (Math.abs(dv) > accel) {
            dv = Math.signum(dv) * accel;
        }
        data.velocityBps += dv;
        if (Math.abs(target) < 0.005F && Math.abs(data.velocityBps) < 0.02F) {
            data.velocityBps = 0.0F;
        }

        data.exactTrainX += data.velocityBps * 0.05F;
        if (data.exactTrainX > data.lastMaxDistanceX) {
            data.lastMaxDistanceX = data.exactTrainX;
        }

        TrainContraptionEntity train = TrainAssembler.findEntity(level, data);
        if (train != null) {
            train.setPos(data.exactTrainX, WorldGenMath.FLOOR_Y, 0.0D);
            train.setDeltaMovement(Vec3.ZERO);
        }

        shiftStandingPlayers(level, data);

        // 8-tick stop hold then disassemble (park)
        if (Math.abs(data.velocityBps) < 1.0E-4F) {
            data.stopHoldTicks++;
            if (data.stopHoldTicks >= SnowyRailsConfig.SERVER.stopHoldTicks.get()
                    && (data.throttle <= 0.01F || !data.engineRunning)) {
                TrainAssembler.disassemble(level, data, false);
            }
        } else {
            data.stopHoldTicks = 0;
        }

        data.setDirty();

        Packets.TrainStatePacket packet = new Packets.TrainStatePacket(
                data.exactTrainX, data.velocityBps, data.trainAssembled);
        for (ServerPlayer player : level.players()) {
            ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }

    private static boolean yetiBlocksRoute(ServerLevel level, TrainSavedData data) {
        AABB routeBox = new AABB(data.exactTrainX - SnowyRailsConfig.SERVER.yetiStopField.get(),
                60, -20,
                data.exactTrainX + TrainLayout.LEN + SnowyRailsConfig.SERVER.yetiStopField.get(),
                80, 20);
        for (YetiEntity yeti : level.getEntitiesOfClass(YetiEntity.class, routeBox, e -> e.isAlive())) {
            return true;
        }
        return false;
    }

    /** World-consistent corridor shift: anyone on the train footprint moves with it. */
    private static void shiftStandingPlayers(ServerLevel level, TrainSavedData data) {
        double shift = data.velocityBps * 0.05D;
        if (Math.abs(shift) < 1.0E-4D) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isPassenger()) {
                continue;
            }
            double relX = player.getX() - data.exactTrainX;
            double relZ = player.getZ();
            if (relX < 0.2D || relX > TrainLayout.LEN - 0.2D || Math.abs(relZ) > 1.55D) {
                continue;
            }
            if (player.getY() < WorldGenMath.FLOOR_Y - 2.0D) {
                continue;
            }
            double nx = player.getX() + shift;
            double nRelX = nx - data.exactTrainX;
            boolean nearDoor = false;
            for (int door : TrainLayout.DOOR_DX) {
                if (Math.abs(nRelX - door) < 1.6D) {
                    nearDoor = true;
                    break;
                }
            }
            double nz = player.getZ();
            if (!nearDoor && Math.abs(nz) > 0.95D) {
                nz = Math.signum(nz) * 0.95D;
            }
            nRelX = Mth.clamp((float) nRelX, 0.4F, TrainLayout.LEN - 0.4F);
            player.setPos(data.exactTrainX + nRelX, player.getY(), nz);
            player.resetFallDistance();
            player.setOnGround(true);
        }
    }
}
