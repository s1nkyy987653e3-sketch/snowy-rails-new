package com.snowyrails.item;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Hitscan firearm. Right click fires a server-side raycast (ShootPacket).
 * pistol = 6 damage / 4 shots per second, rifle = 12 damage / 1 shot per second.
 */
public class GunItem extends Item {

    private final boolean pistol;

    public GunItem(boolean pistol, Properties properties) {
        super(properties);
        this.pistol = pistol;
    }

    public boolean isPistol() {
        return pistol;
    }

    public int getCooldownTicks() {
        return pistol ? SnowyRailsConfig.SERVER.pistolCooldown.get() : SnowyRailsConfig.SERVER.rifleCooldown.get();
    }

    public double getDamage() {
        return pistol ? SnowyRailsConfig.SERVER.pistolDamage.get() : SnowyRailsConfig.SERVER.rifleDamage.get();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            if (!player.getCooldowns().isOnCooldown(this) && hasAmmo(player)) {
                ModNetwork.CHANNEL.sendToServer(new Packets.ShootPacket());
                player.getCooldowns().addCooldown(this, getCooldownTicks());
            }
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    public static boolean hasAmmo(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(com.snowyrails.registry.ModItems.AMMO.get())) {
                return true;
            }
        }
        return false;
    }

    public static void consumeAmmo(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(com.snowyrails.registry.ModItems.AMMO.get())) {
                stack.shrink(1);
                return;
            }
        }
    }

    public static void playShot(Level level, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.7F, 0.6F);
    }
}
