package com.snowyrails.entity;

import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import com.snowyrails.train.TrainContraptionEntity;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The black cat. Rides the assembled train in a sitting pose; when the train is
 * parked it walks back to the sofa and sits there. Never despawns.
 */
public class BlackCatEntity extends Animal {

    private static final EntityDataAccessor<Boolean> SITTING =
            SynchedEntityData.defineId(BlackCatEntity.class, EntityDataSerializers.BOOLEAN);

    public BlackCatEntity(EntityType<? extends BlackCatEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SITTING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D));
    }

    public boolean isSitting() {
        return this.entityData.get(SITTING);
    }

    private void setSitting(boolean sit) {
        this.entityData.set(SITTING, sit);
        if (sit) {
            this.setPose(Pose.SITTING);
        } else if (this.getPose() == Pose.SITTING) {
            this.setPose(Pose.STANDING);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.getVehicle() instanceof TrainContraptionEntity) {
            setSitting(true);
            return;
        }
        double sofaX = sofaWorldX();
        double dx = this.getX() - sofaX;
        double dz = this.getZ() - TrainLayout.SOFA_SEAT_LOCAL.z;
        double distSq = dx * dx + dz * dz;
        boolean trainParked = !TrainSavedData.get((ServerLevel) this.level()).trainAssembled;
        if (trainParked) {
            if (distSq < 1.2D) {
                setSitting(true);
                this.getNavigation().stop();
                this.setPos(sofaX, WorldGenMath.FLOOR_Y + 0.05D, TrainLayout.SOFA_SEAT_LOCAL.z);
            } else {
                setSitting(false);
                if (distSq < 16.0D * 16.0D) {
                    this.getNavigation().moveTo(sofaX, WorldGenMath.FLOOR_Y, TrainLayout.SOFA_SEAT_LOCAL.z, 1.1D);
                } else if (distSq > 40.0D * 40.0D) {
                    // lost far away: reappear by the sofa (only while parked)
                    this.teleportTo(sofaX, WorldGenMath.FLOOR_Y + 0.05D, TrainLayout.SOFA_SEAT_LOCAL.z);
                }
            }
        } else {
            setSitting(true);
        }
    }

    private double sofaWorldX() {
        var data = TrainSavedData.get((ServerLevel) this.level());
        return data.exactTrainX + TrainLayout.SOFA_SEAT_LOCAL.x;
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    protected boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("sitting", isSitting());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("sitting")) {
            setSitting(true);
        }
    }
}
