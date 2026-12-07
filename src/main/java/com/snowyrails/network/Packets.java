package com.snowyrails.network;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.block.LeverBlock;
import com.snowyrails.block.EngineBlock;
import com.snowyrails.cold.ColdSystem;
import com.snowyrails.item.GunItem;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.ClientTrainState;
import com.snowyrails.train.TrainLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** All S2C and C2S messages, server-authoritative. */
public final class Packets {

    private Packets() {}

    public static final String PROTOCOL = "1.0";

    // ============================================================ S2C

    public record TrainStatePacket(double exactX, float velocity, boolean assembled) {
        public static void enc(TrainStatePacket p, FriendlyByteBuf buf) {
            buf.writeDouble(p.exactX);
            buf.writeFloat(p.velocity);
            buf.writeBoolean(p.assembled);
        }

        public static TrainStatePacket dec(FriendlyByteBuf buf) {
            return new TrainStatePacket(buf.readDouble(), buf.readFloat(), buf.readBoolean());
        }

        public static void handle(TrainStatePacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ClientTrainState.applyTrain(p);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record EngineStatePacket(int fuel, float wear, boolean running) {
        public static void enc(EngineStatePacket p, FriendlyByteBuf buf) {
            buf.writeVarInt(p.fuel);
            buf.writeFloat(p.wear);
            buf.writeBoolean(p.running);
        }

        public static EngineStatePacket dec(FriendlyByteBuf buf) {
            return new EngineStatePacket(buf.readVarInt(), buf.readFloat(), buf.readBoolean());
        }

        public static void handle(EngineStatePacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientTrainState.applyEngine(p));
            ctx.get().setPacketHandled(true);
        }
    }

    public record ColdPacket(int remaining, int max, int frozen) {
        public static void enc(ColdPacket p, FriendlyByteBuf buf) {
            buf.writeVarInt(p.remaining);
            buf.writeVarInt(p.max);
            buf.writeVarInt(p.frozen);
        }

        public static ColdPacket dec(FriendlyByteBuf buf) {
            return new ColdPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(ColdPacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientTrainState.applyCold(p));
            ctx.get().setPacketHandled(true);
        }
    }

    /** id format: "<scene>|<durationTicks>|<lineIndex>" */
    public record StartCutscenePacket(String id, double trainX) {
        public static void enc(StartCutscenePacket p, FriendlyByteBuf buf) {
            buf.writeUtf(p.id);
            buf.writeDouble(p.trainX);
        }

        public static StartCutscenePacket dec(FriendlyByteBuf buf) {
            return new StartCutscenePacket(buf.readUtf(), buf.readDouble());
        }

        public static void handle(StartCutscenePacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                com.snowyrails.client.CutsceneClient.start(p);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record BossBarPacket(boolean visible, float progress, String name) {
        public static void enc(BossBarPacket p, FriendlyByteBuf buf) {
            buf.writeBoolean(p.visible);
            buf.writeFloat(p.progress);
            buf.writeUtf(p.name);
        }

        public static BossBarPacket dec(FriendlyByteBuf buf) {
            return new BossBarPacket(buf.readBoolean(), buf.readFloat(), buf.readUtf());
        }

        public static void handle(BossBarPacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientTrainState.applyBoss(p));
            ctx.get().setPacketHandled(true);
        }
    }

    public record TrainBlocksPacket(ListTag blocks) {
        public static void enc(TrainBlocksPacket p, FriendlyByteBuf buf) {
            CompoundTag wrap = new CompoundTag();
            wrap.put("l", p.blocks);
            buf.writeNbt(wrap);
        }

        public static TrainBlocksPacket dec(FriendlyByteBuf buf) {
            CompoundTag tag = buf.readNbt();
            ListTag list = new ListTag();
            if (tag != null && tag.contains("l", Tag.TAG_LIST)) {
                list = tag.getList("l", Tag.TAG_COMPOUND);
            }
            return new TrainBlocksPacket(list);
        }

        public static void handle(TrainBlocksPacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientTrainState.applyBlocks(p));
            ctx.get().setPacketHandled(true);
        }
    }

    // ============================================================ C2S

    public record ThrottlePacket(float delta) {
        public static void enc(ThrottlePacket p, FriendlyByteBuf buf) {
            buf.writeFloat(p.delta);
        }

        public static ThrottlePacket dec(FriendlyByteBuf buf) {
            return new ThrottlePacket(buf.readFloat());
        }

        public static void handle(ThrottlePacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null || !nearTrain(player)) {
                    return;
                }
                LeverBlock.applyLever(player, LeverBlock.Mode.THROTTLE, p.delta);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record BrakePacket(float delta) {
        public static void enc(BrakePacket p, FriendlyByteBuf buf) {
            buf.writeFloat(p.delta);
        }

        public static BrakePacket dec(FriendlyByteBuf buf) {
            return new BrakePacket(buf.readFloat());
        }

        public static void handle(BrakePacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null || !nearTrain(player)) {
                    return;
                }
                LeverBlock.applyLever(player, LeverBlock.Mode.BRAKE, p.delta);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record EngineActionPacket(int action) {
        public static final int FUEL = 1;
        public static final int REPAIR = 2;
        public static final int RESTART_HOLD = 3;

        public static void enc(EngineActionPacket p, FriendlyByteBuf buf) {
            buf.writeVarInt(p.action);
        }

        public static EngineActionPacket dec(FriendlyByteBuf buf) {
            return new EngineActionPacket(buf.readVarInt());
        }

        public static void handle(EngineActionPacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null || !nearTrain(player)) {
                    return;
                }
                EngineBlock.handleAction(player, p.action);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record TrainInteractPacket(int action, double lx, double ly, double lz) {
        public static void enc(TrainInteractPacket p, FriendlyByteBuf buf) {
            buf.writeVarInt(p.action);
            buf.writeDouble(p.lx);
            buf.writeDouble(p.ly);
            buf.writeDouble(p.lz);
        }

        public static TrainInteractPacket dec(FriendlyByteBuf buf) {
            return new TrainInteractPacket(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble());
        }

        public static void handle(TrainInteractPacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null || !nearTrain(player)) {
                    return;
                }
                ServerLevel level = player.serverLevel();
                TrainSavedData data = TrainSavedData.get(level);
                if (!data.trainAssembled) {
                    return;
                }
                switch (p.action) {
                    case TrainLayout.ACT_THROTTLE_UP -> LeverBlock.applyLever(player, LeverBlock.Mode.THROTTLE, 0.25F);
                    case TrainLayout.ACT_THROTTLE_DOWN -> LeverBlock.applyLever(player, LeverBlock.Mode.THROTTLE, -0.25F);
                    case TrainLayout.ACT_BRAKE_UP -> LeverBlock.applyLever(player, LeverBlock.Mode.BRAKE, 0.25F);
                    case TrainLayout.ACT_BRAKE_DOWN -> LeverBlock.applyLever(player, LeverBlock.Mode.BRAKE, -0.25F);
                    case TrainLayout.ACT_ENGINE -> {
                        data.engineHoldTicks++;
                        data.engineHoldHeld = true;
                        if (data.engineHoldTicks >= com.snowyrails.config.SnowyRailsConfig.SERVER.restartHoldTicks.get()) {
                            data.engineHoldTicks = 0;
                            com.snowyrails.engine.EngineSystem.tryRestart(level, data, player);
                        } else {
                            data.setDirty();
                        }
                    }
                    case TrainLayout.ACT_SOFA -> {
                        if (com.snowyrails.block.SofaBlock.isSitting(player)) {
                            com.snowyrails.block.SofaBlock.clearSit(player);
                            player.stopRiding();
                        } else {
                            Vec3 seat = new Vec3(data.exactTrainX + TrainLayout.SOFA_SEAT_LOCAL.x,
                                    TrainLayout.SOFA_SEAT_LOCAL.y + com.snowyrails.world.WorldGenMath.FLOOR_Y,
                                    TrainLayout.SOFA_SEAT_LOCAL.z);
                            net.minecraft.nbt.CompoundTag sit = new CompoundTag();
                            sit.putDouble("x", seat.x);
                            sit.putDouble("y", seat.y);
                            sit.putDouble("z", seat.z);
                            player.getPersistentData().put("snowyrails_sit", sit);
                            player.setPos(seat.x, seat.y, seat.z);
                            if (data.trainAssembled) {
                                var train = com.snowyrails.train.TrainAssembler.findEntity(level, data);
                                if (train != null) {
                                    player.startRiding(train, true);
                                }
                            }
                        }
                    }
                    default -> {
                    }
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record ShootPacket() {
        public static void enc(ShootPacket p, FriendlyByteBuf buf) {
        }

        public static ShootPacket dec(FriendlyByteBuf buf) {
            return new ShootPacket();
        }

        public static void handle(ShootPacket p, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!(stack.getItem() instanceof GunItem gun)) {
                    stack = player.getOffhandItem();
                    if (!(stack.getItem() instanceof GunItem offGun)) {
                        return;
                    }
                    fireGun(player, offGun);
                    return;
                }
                fireGun(player, gun);
            });
            ctx.get().setPacketHandled(true);
        }

        private static void fireGun(ServerPlayer player, GunItem gun) {
            ServerLevel level = player.serverLevel();
            net.minecraft.nbt.CompoundTag tag = player.getPersistentData();
            long last = tag.getLong("snowyrails_lastShot");
            if (level.getGameTime() - last < gun.getCooldownTicks()) {
                return;
            }
            if (!GunItem.hasAmmo(player)) {
                return;
            }
            tag.putLong("snowyrails_lastShot", level.getGameTime());
            GunItem.consumeAmmo(player);
            GunItem.playShot(level, player);

            Vec3 start = player.getEyePosition();
            Vec3 dir = player.getLookAngle();
            Vec3 end = start.add(dir.scale(64.0D));
            BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, player));
            double maxDist = 64.0D;
            if (blockHit.getType() != HitResult.Type.MISS) {
                maxDist = start.distanceTo(blockHit.getLocation());
            }
            AABB searchBox = player.getBoundingBox().expandTowards(dir.scale(maxDist)).inflate(1.0D);
            net.minecraft.world.entity.Entity best = null;
            double bestDist = maxDist;
            for (net.minecraft.world.entity.Entity entity : level.getEntities(player, searchBox,
                    e -> e.isAlive() && e != player && !(e instanceof net.minecraft.world.entity.player.Player))) {
                double dist = entity.getBoundingBox().clip(start, end).map(vec -> start.distanceTo(vec)).orElse(Double.MAX_VALUE);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = entity;
                }
            }
            if (best != null) {
                best.hurt(player.damageSources().playerAttack(player), (float) gun.getDamage());
            }
        }
    }

    // ============================================================ helpers

    private static boolean nearTrain(ServerPlayer player) {
        TrainSavedData data = TrainSavedData.get(player.serverLevel());
        double cx = data.exactTrainX + TrainLayout.LEN * 0.5D;
        double dx = player.getX() - cx;
        double dz = player.getZ();
        double dy = player.getY() - com.snowyrails.world.WorldGenMath.FLOOR_Y;
        return dx * dx + dy * dy + dz * dz < 64.0D * 64.0D;
    }

    public static void sendTrainState(ServerPlayer player, TrainSavedData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TrainStatePacket(data.exactTrainX, data.velocityBps, data.trainAssembled));
    }

    public static void sendEngineState(ServerPlayer player, TrainSavedData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new EngineStatePacket(data.fuelTicks, data.wearPercent, data.engineRunning));
    }

    public static void sendBlocks(ServerPlayer player, TrainSavedData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TrainBlocksPacket(data.savedTrainBlocks));
    }
}
