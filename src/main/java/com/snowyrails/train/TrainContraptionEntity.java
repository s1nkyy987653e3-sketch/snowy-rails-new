package com.snowyrails.train;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The whole train as one moving entity (noPhysics, noCulling, never colliding).
 * Server position = exactTrainX from SavedData; the client smooths its own render X
 * with the predicted/error formula so 60-240 FPS stays jitter free.
 */
public class TrainContraptionEntity extends Entity {

    private final Map<UUID, double[]> riderOffsets = new HashMap<>();

    private double clientRenderX;
    private double prevClientRenderX;
    private boolean clientInit;

    public TrainContraptionEntity(EntityType<?> type, Level level) {
        super(type, level);
        commonInit();
    }

    public TrainContraptionEntity(ServerLevel level, TrainSavedData data) {
        this(com.snowyrails.registry.ModEntities.TRAIN.get(), level);
        setPos(data.exactTrainX, data.trainOrigin.getY(), data.trainOrigin.getZ());
    }

    private void commonInit() {
        this.noPhysics = true;
        this.noCulling = true;
        this.blocksBuilding = false;
        this.setNoGravity(true);
        if (level() != null) {
            level().increaseMaxEntityRadius(SnowyRailsConfig.SERVER.entityRadius.get());
        }
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (level() != null) {
            level().increaseMaxEntityRadius(SnowyRailsConfig.SERVER.entityRadius.get());
        }
        if (level().isClientSide) {
            clientTick();
        }
    }

    private void clientTick() {
        prevClientRenderX = clientRenderX;
        if (!clientInit) {
            clientRenderX = getX();
            prevClientRenderX = getX();
            clientInit = true;
            return;
        }
        double snap = SnowyRailsConfig.SERVER.clientSnapThreshold.get();
        double lerp = SnowyRailsConfig.SERVER.clientErrLerp.get();
        double predicted = getX() + ClientTrainState.velocity * 0.05D;
        double err = ClientTrainState.exactX - predicted;
        clientRenderX = Math.abs(err) > snap ? ClientTrainState.exactX : predicted + err * lerp;
    }

    /** Smoothed render X (client) or the authoritative X (server). */
    public double renderX(float partialTick) {
        if (level().isClientSide && clientInit) {
            return prevClientRenderX + (clientRenderX - prevClientRenderX) * partialTick;
        }
        return getX();
    }

    /** The spec keeps prevX = xo for the standing-player shift. */
    public double prevRenderX() {
        return level().isClientSide && clientInit ? prevClientRenderX : xo;
    }

    public double currentRenderX() {
        return level().isClientSide && clientInit ? clientRenderX : getX();
    }

    // ------------------------------------------------------------- riders

    @Override
    protected void positionRider(Entity rider, MoveFunction move) {
        double baseX = level().isClientSide ? currentRenderX() : getX();
        double baseY = getY();
        double baseZ = getZ();
        double[] off = riderOffsets.get(rider.getUUID());
        if (off == null) {
            off = new double[]{rider.getX() - baseX, rider.getY() - baseY, rider.getZ() - baseZ};
            riderOffsets.put(rider.getUUID(), off);
        }
        move.accept(rider, baseX + off[0], baseY + off[1], baseZ + off[2]);
    }

    /** Drops a stale seat offset (called when a passenger dismounts). */
    public void forgetRider(Entity rider) {
        riderOffsets.remove(rider.getUUID());
    }

    // ------------------------------------------------------------- collision / interaction rules

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true; // the crosshair raycasts the cabinet panels
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return true;
    }

    // ------------------------------------------------------------- networking

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return true;
    }

    public Vec3 localToWorld(double lx, double ly, double lz) {
        return new Vec3(currentRenderX() + lx, getY() + ly, getZ() + lz);
    }
}
