package com.snowyrails.entity;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.registry.ModItems;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import java.util.EnumSet;

/**
 * The Yeti boss: 300 HP, custom red cracked bar, AoE 10 damage, boulder throws
 * (8 damage, x0.75 to the Yeti), no knockback, reward = T1 clothing.
 */
public class YetiEntity extends PathfinderMob {

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.literal("\u041b\u0415\u0414\u042f\u041d\u041e\u0419 \u0413\u0418\u0413\u0410\u041d\u0422"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    private int swipeCooldown;
    private int boulderCooldown;

    public YetiEntity(EntityType<? extends YetiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(2, new YetiCombatGoal());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty,
                              MobSpawnType spawnType, net.minecraft.world.entity.SpawnGroupData groupData,
                              CompoundTag tag) {
        super.finalizeSpawn(level, difficulty, spawnType, groupData, tag);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(SnowyRailsConfig.SERVER.yetiHp.get());
        this.setHealth(this.getMaxHealth());
        return groupData;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("health")) {
            // vanilla already restored health; keep config max
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(SnowyRailsConfig.SERVER.yetiHp.get());
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof BoulderEntity) {
            amount *= 0.75F;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {
        // immune to knockback
    }

    @Override
    protected void pushEntities() {
        // does not shove the world around
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    public void setCustomBossProgress(float progress) {
        this.bossEvent.setProgress(progress);
    }

    @Override
    protected void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel serverLevel) {
            TrainSavedData data = TrainSavedData.get(serverLevel);
            data.yetiDead = true;
            data.setDirty();
            // reward: T1 clothing
            for (int i = 0; i < 2; i++) {
                net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(
                        serverLevel, getX(), getY() + 0.5D, getZ(),
                        new ItemStack(ModItems.CLOTH_T1.get()));
                serverLevel.addFreshEntity(item);
            }
            serverLevel.playSound(null, blockPosition(), SoundEvents.RAID_HORN.get(),
                    SoundSource.NEUTRAL, 1.0F, 0.7F);
        }
    }

    private final class YetiCombatGoal extends Goal {

        YetiCombatGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return findTarget() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return findTarget() != null;
        }

        private Player findTarget() {
            Player best = null;
            double bestDist = 80.0D * 80.0D;
            for (Player player : level().getEntitiesOfClass(Player.class,
                    getBoundingBox().inflate(80.0D), p -> !p.isSpectator() && p.isAlive())) {
                double dist = distanceToSqr(player);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = player;
                }
            }
            return best;
        }

        @Override
        public void tick() {
            if (swipeCooldown > 0) {
                swipeCooldown--;
            }
            if (boulderCooldown > 0) {
                boulderCooldown--;
            }
            Player target = findTarget();
            if (target == null) {
                return;
            }
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dist = distanceToSqr(target);

            if (dist > 9.0D) {
                getNavigation().moveTo(target, 1.1D);
            }

            if (swipeCooldown == 0 && dist < (double) SnowyRailsConfig.SERVER.yetiAoeRange.get()
                    * SnowyRailsConfig.SERVER.yetiAoeRange.get()) {
                swipeCooldown = 60;
                float aoe = (float) SnowyRailsConfig.SERVER.yetiAoeDamage.get();
                for (Player player : level().getEntitiesOfClass(Player.class,
                        getBoundingBox().inflate(3.0D), p -> !p.isSpectator() && p.isAlive())) {
                    player.hurt(level().damageSources().mobAttack(YetiEntity.this), aoe);
                    player.push(0.6D, 0.35D, 0.6D);
                }
                level().playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_ATTACK,
                        SoundSource.HOSTILE, 1.2F, 0.6F);
            }

            if (boulderCooldown == 0 && dist > 64.0D && dist < 40.0D * 40.0D) {
                boulderCooldown = 80;
                BoulderEntity boulder = new BoulderEntity(com.snowyrails.registry.ModEntities.BOULDER.get(), level());
                boulder.setOwner(YetiEntity.this);
                boulder.setPos(getX(), getEyeY() - 0.3D, getZ());
                net.minecraft.world.phys.Vec3 delta = target.getEyePosition().subtract(boulder.position());
                boulder.setDeltaMovement(delta.normalize().scale(1.1D).add(0.0D, 0.25D, 0.0D));
                level().addFreshEntity(boulder);
                level().playSound(null, blockPosition(), SoundEvents.SNOWBALL_THROW,
                        SoundSource.HOSTILE, 1.0F, 0.7F);
            }
        }
    }
}
