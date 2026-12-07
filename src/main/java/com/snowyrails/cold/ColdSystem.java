package com.snowyrails.cold;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.cutscene.CutsceneManager;
import com.snowyrails.item.ClothItem;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainLayout;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * Frostbite. Outside = not inside the train AABB AND canSeeSky. Survival time is
 * the clothing tier value; at zero the vanilla freeze accumulates and 1 damage
 * lands every 2s. Cold only heals (regen x4) in the heat zone - inside the train,
 * parked or moving. HUD shows only the snowflake glyph.
 */
public final class ColdSystem {

    private ColdSystem() {}

    public static void tick(ServerLevel level, TrainSavedData data) {
        if (CutsceneManager.isActive(data)) {
            return;
        }
        double maxCold = SnowyRailsConfig.SERVER.baseColdSeconds.get() * 20.0D;
        AABB trainBox = trainBox(data);
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator()) {
                continue;
            }
            BlockPos pos = player.blockPosition();
            boolean inTrain = data.trainAssembled && trainBox.contains(player.position());
            boolean outside = !inTrain && level.canSeeSky(pos);
            float tierMax = computeMaxCold(player);
            float current = player.getPersistentData().getFloat("snowyrails_cold");
            float appliedMax = player.getPersistentData().getFloat("snowyrails_coldmax");
            if (Math.abs(appliedMax - tierMax) > 0.01F) {
                // clothing changed: carry the headroom over
                if (tierMax > appliedMax) {
                    current = Math.min(tierMax, current + (tierMax - appliedMax));
                } else {
                    current = Math.min(current, tierMax);
                }
                player.getPersistentData().putFloat("snowyrails_coldmax", tierMax);
            }
            int frozen = player.getTicksFrozen();

            if (outside) {
                current -= 1.0F;
                if (current <= 0.0F) {
                    current = 0.0F;
                    frozen++;
                    int interval = (int) Math.round(SnowyRailsConfig.SERVER.freezeDamageInterval.get() * 20.0D);
                    if (frozen % interval == 0) {
                        player.hurt(level.damageSources().generic(), 1.0F);
                    }
                } else if (frozen > 0) {
                    frozen = Math.max(0, frozen - 2);
                }
            } else {
                // heat zone: regen x4 and melt frost
                current = Math.min(tierMax, current + SnowyRailsConfig.SERVER.heatRegenMult.get());
                frozen = Math.max(0, frozen - 4);
            }

            CompoundTag tag = player.getPersistentData();
            tag.putFloat("snowyrails_cold", current);
            player.setTicksFrozen(frozen);

            if (level.getGameTime() % 10 == 0) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Packets.ColdPacket(
                                Math.round(current), Math.round(tierMax), frozen));
            }
        }
    }

    /** Tier value in seconds for this player's worn clothing. */
    public static float computeMaxCold(ServerPlayer player) {
        int coatTier = 0;
        boolean hat = false;
        ItemStack chest = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        ItemStack head = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
        if (chest.getItem() instanceof ClothItem coat) {
            coatTier = coat.getTier();
        }
        if (head.getItem() instanceof ClothItem hatItem && hatItem.getTier() == 0) {
            hat = true;
        }
        int effective = 0;
        if (coatTier >= 1) {
            effective = hat ? coatTier : coatTier - 1;
        }
        var cfg = SnowyRailsConfig.SERVER;
        return switch (effective) {
            case 1 -> (float) (cfg.tier1Seconds.get() * 20.0D);
            case 2 -> (float) (cfg.tier2Seconds.get() * 20.0D);
            case 3 -> (float) (cfg.tier3Seconds.get() * 20.0D);
            default -> (float) (cfg.baseColdSeconds.get() * 20.0D);
        };
    }

    /** Has the player found at least clothing of the given tier (inventory scan)? */
    public static boolean hasTier(ServerPlayer player, int tier) {
        if (tier <= 0) {
            return true;
        }
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof ClothItem cloth) {
                if (cloth.getTier() == tier) {
                    return true;
                }
                // a higher tier coat also proves the lower tier has been found
                if (cloth.getTier() > tier) {
                    return true;
                }
            }
        }
        return false;
    }

    public static AABB trainBox(TrainSavedData data) {
        return new AABB(data.exactTrainX, WorldGenMath.FLOOR_Y - 0.1D, -1.0D,
                data.exactTrainX + TrainLayout.LEN, WorldGenMath.FLOOR_Y + TrainLayout.HEIGHT, 1.0D);
    }
}
