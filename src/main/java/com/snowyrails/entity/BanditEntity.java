package com.snowyrails.entity;

import com.snowyrails.cargo.CargoSystem;
import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.engine.EngineSystem;
import com.snowyrails.registry.ModSounds;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import java.util.EnumSet;

/**
 * Bandits attack the engine, the players and the cargo.
 * L1 20hp/3dmg, L2 24hp/4dmg (ranged at distance), L3 30hp/armor6/6dmg.
 * Vandals: +2% engine wear per hit, panel break every 5 hits, plus a cargo hit.
 */
public class BanditEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> LEVEL =
            SynchedEntityData.defineId(BanditEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> VANDAL =
            SynchedEntityData.defineId(BanditEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RANGED =
            SynchedEntityData.defineId(BanditEntity.class, EntityDataSerializers.BOOLEAN);

    private int attackCooldown;
    private int shotCooldown;
    private int vandalCooldown;

    public BanditEntity(EntityType<? extends BanditEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LEVEL, 1);
        this.entityData.define(VANDAL, false);
        this.entityData.define(RANGED, false);
    }

    public int getStationLevel() {
        return this.entityData.get(LEVEL);
    }

    public void setStationLevel(int level) {
        this.entityData.set(LEVEL, level);
    }

    public boolean isVandal() {
        return this.entityData.get(VANDAL);
    }

    public void setVandal(boolean vandal) {
        this.entityData.set(VANDAL, vandal);
    }

    public boolean isRanged() {
        return this.entityData.get(RANGED);
    }

    public void setRanged(boolean ranged) {
        this.entityData.set(RANGED, ranged);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(2, new BanditCombatGoal());
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty,
                              MobSpawnType spawnType, net.minecraft.world.entity.SpawnGroupData groupData,
                              CompoundTag tag) {
        super.finalizeSpawn(level, difficulty, spawnType, groupData, tag);
        applyStats();
        return groupData;
    }

    private void applyStats() {
        int lvl = getStationLevel();
        var cfg = SnowyRailsConfig.SERVER;
        double maxHp = switch (lvl) {
            case 3 -> cfg.l3Hp.get();
            case 2 -> cfg.l2Hp.get();
            default -> cfg.l1Hp.get();
        };
        this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
                .setBaseValue(maxHp);
        double dmg = switch (lvl) {
            case 3 -> cfg.l3DmgMin.get();
            case 2 -> cfg.l2Dmg.get();
            default -> cfg.l1Dmg.get();
        };
        this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                .setBaseValue(dmg);
        if (lvl == 3) {
            this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)
                    .setBaseValue(cfg.l3Armor.get());
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("stationLevel")) {
            this.entityData.set(LEVEL, tag.getInt("stationLevel"));
        }
        this.entityData.set(VANDAL, tag.getBoolean("vandal"));
        this.entityData.set(RANGED, tag.getBoolean("ranged"));
        applyStats();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("stationLevel", getStationLevel());
        tag.putBoolean("vandal", isVandal());
        tag.putBoolean("ranged", isRanged());
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    private final class BanditCombatGoal extends Goal {

        BanditCombatGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null || findPlayer() != null || isVandal();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        private Player findPlayer() {
            Player best = null;
            double bestDist = 64.0D;
            for (Player player : level().getEntitiesOfClass(Player.class,
                    getBoundingBox().inflate(64.0D), p -> !p.isSpectator() && p.isAlive())) {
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
            if (attackCooldown > 0) {
                attackCooldown--;
            }
            if (shotCooldown > 0) {
                shotCooldown--;
            }
            if (vandalCooldown > 0) {
                vandalCooldown--;
            }

            Player player = findPlayer();
            boolean ranged = isRanged();

            if (isVandal() && vandalCooldown == 0) {
                // hunt the engine block and rip it apart
                TrainSavedData data = TrainSavedData.get((ServerLevel) level());
                double engineX = data.exactTrainX + TrainLayout.ENGINE_POS[0];
                double engineZ = TrainLayout.ENGINE_POS[2];
                double dx = engineX - getX();
                double dz = engineZ - getZ();
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 2.5D) {
                    getNavigation().moveTo(engineX, 66.0D, engineZ, 1.25D);
                } else {
                    EngineSystem.vandalHit((ServerLevel) level(), data);
                    CargoSystem.hitCargo((ServerLevel) level(), data);
                    vandalCooldown = 40;
                    level().playSound(null, blockPosition(), ModSounds.ENGINE_STOP.get(),
                            SoundSource.NEUTRAL, 1.0F, 0.8F);
                }
                return;
            }

            if (player == null) {
                return;
            }
            double dist = distanceToSqr(player);
            getLookControl().setLookAt(player, 30.0F, 30.0F);

            if (ranged && dist > 36.0D && dist < 900.0D) {
                // stand off and shoot
                getNavigation().moveTo(player, 0.9D);
                if (shotCooldown == 0) {
                    shotCooldown = 40;
                    float dmg = SnowyRailsConfig.SERVER.l2Dmg.get().floatValue();
                    player.hurt(level().damageSources().mobAttack(BanditEntity.this), dmg);
                    level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH,
                            SoundSource.NEUTRAL, 0.5F, 1.4F);
                }
                return;
            }

            if (dist > 6.25D) {
                getNavigation().moveTo(player, 1.2D);
            } else if (attackCooldown == 0) {
                attackCooldown = 40;
                int lvl = getStationLevel();
                float dmg;
                if (lvl == 3) {
                    var c = SnowyRailsConfig.SERVER;
                    dmg = (float) (c.l3DmgMin.get()
                            + (c.l3DmgMax.get() - c.l3DmgMin.get()) * Math.random());
                } else if (lvl == 2) {
                    dmg = SnowyRailsConfig.SERVER.l2Dmg.get().floatValue();
                } else {
                    dmg = SnowyRailsConfig.SERVER.l1Dmg.get().floatValue();
                }
                player.hurt(level().damageSources().mobAttack(BanditEntity.this), dmg);
                doHurtAnimation(player);
            }
        }
    }
}
