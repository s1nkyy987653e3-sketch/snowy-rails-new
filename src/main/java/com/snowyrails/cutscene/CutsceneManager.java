package com.snowyrails.cutscene;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import com.snowyrails.registry.ModSounds;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import com.snowyrails.world.StationBuilder;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

/**
 * Server cutscene director: death orbit, final depot scene, instant cargo loss.
 * The camera never teleports players in the vanilla sense - the server sets their
 * position each tick along a Catmull-Rom path; the client freezes input only.
 */
public final class CutsceneManager {

    public static final int DEATH_MIN_S = 15;
    public static final int DEATH_MAX_S = 20;

    private CutsceneManager() {}

    public static boolean isActive(TrainSavedData data) {
        return data != null && !data.activeCutscene.isEmpty();
    }

    public static void tick(ServerLevel level, TrainSavedData data) {
        if (data.activeCutscene.isEmpty()) {
            if (data.deathQueued) {
                startDeath(level, data);
            } else if (data.finalQueued && !data.depotReached) {
                startFinal(level, data);
            } else if (data.lossQueued) {
                handleLoss(level, data);
            }
            return;
        }

        data.cutsceneTick++;
        String scene = data.activeCutscene;
        double t = Math.min(1.0D, (double) data.cutsceneTick / Math.max(1, data.cutsceneDuration));
        Vec3 cam = CutscenePaths.camera(scene, data.exactTrainX, gateX(data, 13), t);
        for (ServerPlayer player : level.players()) {
            player.setPos(cam.x, cam.y, cam.z);
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
        }

        int subtitleAt = (int) (data.cutsceneDuration * 0.65D);
        int droneAt = (int) (data.cutsceneDuration * 0.35D);
        if (data.cutsceneTick == droneAt || data.cutsceneTick == 1) {
            for (ServerPlayer player : level.players()) {
                level.playSound(player, player.blockPosition(), ModSounds.CUTSCENE_DRONE.get(),
                        SoundSource.MASTER, 0.9F, 1.0F);
            }
        }
        if (data.cutsceneTick == subtitleAt) {
            for (ServerPlayer player : level.players()) {
                level.playSound(player, player.blockPosition(), ModSounds.NARRATOR_CHIME.get(),
                        SoundSource.MASTER, 1.0F, 1.0F);
            }
        }

        if ("final".equals(scene)) {
            tickFinalActors(level, data, t);
        }

        if (data.cutsceneTick >= data.cutsceneDuration) {
            finish(level, data);
        }
        data.setDirty();
    }

    private static void startDeath(ServerLevel level, TrainSavedData data) {
        data.deathQueued = false;
        data.lossQueued = false;
        data.activeCutscene = "death";
        data.cutsceneTick = 0;
        RandomSource random = RandomSource.create(data.runSeedOffset * 31L + data.deathCount);
        int minS = com.snowyrails.config.SnowyRailsConfig.SERVER.deathMinSeconds.get();
        int maxS = com.snowyrails.config.SnowyRailsConfig.SERVER.deathMaxSeconds.get();
        int seconds = minS + random.nextInt(Math.max(1, maxS - minS + 1));
        data.cutsceneDuration = seconds * 20;
        data.cutsceneLine = random.nextInt(8);
        data.cutsceneActors = false;
        data.setDirty();
        String id = "death|" + data.cutsceneDuration + "|" + data.cutsceneLine + "|0";
        send(level, data, id);
    }

    private static void startFinal(ServerLevel level, TrainSavedData data) {
        data.finalQueued = false;
        data.activeCutscene = "final";
        data.cutsceneTick = 0;
        data.cutsceneDuration = 20 * 20;
        data.cutsceneLine = 0;
        data.cutsceneActors = false;
        data.velocityBps = 0.0F;
        data.throttle = 0.0F;
        data.setDirty();
        String id = "final|" + data.cutsceneDuration + "|" + data.cutsceneLine + "|" + gateX(data, 13);
        send(level, data, id);
        spawnFinalActors(level, data);
    }

    private static void send(ServerLevel level, TrainSavedData data, String id) {
        Packets.StartCutscenePacket packet = new Packets.StartCutscenePacket(id, data.exactTrainX);
        for (ServerPlayer player : level.players()) {
            ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }

    private static void finish(ServerLevel level, TrainSavedData data) {
        String scene = data.activeCutscene;
        data.activeCutscene = "";
        data.cutsceneTick = 0;
        if ("death".equals(scene)) {
            data.deathCount++;
            data.resetPending = true;
            prepareDeath(level, data);
        } else if ("final".equals(scene)) {
            data.depotReached = true;
        }
        data.setDirty();
    }

    /** Instant cargo loss: no scene, immediate end of the run. */
    private static void handleLoss(ServerLevel level, TrainSavedData data) {
        data.lossQueued = false;
        data.deathCount++;
        data.resetPending = true;
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.literal("\u0421\u0415\u0420\u0414\u0426\u0415 \u0410\u0412\u0420\u041e\u0420\u042b \u0423\u041d\u0418\u0427\u0422\u041e\u0416\u0415\u041d\u041e"), false);
        }
        prepareDeath(level, data);
        data.setDirty();
    }

    private static void prepareDeath(ServerLevel level, TrainSavedData data) {
        BlockPos lobby = StationBuilder.lobbySpawn();
        for (ServerPlayer player : level.players()) {
            player.setRespawnPosition(level.dimension(), lobby, 0.0F, 0.0F, false);
            player.hurt(level.damageSources().generic(), 1000.0F);
        }
    }

    // ============================================================ final scene actors

    /** Depot gate X for the current seed/offset (matches worldgen). */
    public static long gateX(TrainSavedData data, int sector) {
        return com.snowyrails.world.WorldGenMath.stationX(
                com.snowyrails.world.WorldGenContext.worldSeed(), sector, data.runSeedOffset);
    }

    private static void spawnFinalActors(ServerLevel level, TrainSavedData data) {
        if (data.cutsceneActors) {
            return;
        }
        data.cutsceneActors = true;
        double cargoX = data.exactTrainX + TrainLayout.CARGO_PARTS.get(0).x + 0.5D;
        for (int i = 0; i < 3; i++) {
            var survivor = com.snowyrails.registry.ModEntities.SURVIVOR.get().create(level);
            if (survivor != null) {
                survivor.setPos(cargoX + i * 1.2D, WorldGenMath.FLOOR_Y, (i - 1) * 0.8D);
                survivor.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(cargoX, 66, 0)),
                        MobSpawnType.EVENT, null, null);
                level.addFreshEntity(survivor);
            }
        }
        // survivors head for the hangar: handled each tick
    }

    private static void tickFinalActors(ServerLevel level, TrainSavedData data, double t) {
        double gx = gateX(data, 13);
        Vec3 hangarCenter = new Vec3(gx + 35.0D, WorldGenMath.FLOOR_Y, 0.0D);
        for (var survivor : level.getEntitiesOfClass(com.snowyrails.entity.SurvivorEntity.class,
                new net.minecraft.world.phys.AABB(gx - 40, 60, -30, gx + 80, 80, 30))) {
            Vec3 target = hangarCenter;
            Vec3 pos = survivor.position();
            Vec3 delta = target.subtract(pos);
            if (delta.horizontalDistanceSqr() > 1.0D) {
                Vec3 step = delta.normalize().scale(0.06D);
                survivor.setPos(pos.x + step.x, pos.y, pos.z + step.z);
                survivor.yBodyRot = (float) (Math.toDegrees(Math.atan2(-step.x, step.z)));
            }
        }
        // the cat jumps toward the light
        for (var cat : level.getEntitiesOfClass(com.snowyrails.entity.BlackCatEntity.class,
                new net.minecraft.world.phys.AABB(gx - 60, 55, -25, gx + 80, 80, 25))) {
            Vec3 lightPos = new Vec3(gx + 44.0D, WorldGenMath.FLOOR_Y, -8.0D);
            Vec3 pos = cat.position();
            Vec3 delta = lightPos.subtract(pos);
            if (delta.horizontalDistanceSqr() > 1.5D) {
                Vec3 step = delta.normalize().scale(0.12D);
                double arc = Math.sin(Math.min(Math.PI, t * Math.PI)) * 0.35D;
                cat.setPos(pos.x + step.x, pos.y + step.y * 0.2D + arc * 0.1D, pos.z + step.z);
                cat.yBodyRot = (float) (Math.toDegrees(Math.atan2(-step.x, step.z)));
            }
        }
    }
}
