package com.snowyrails.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** First aid kit: restores 8 health with a 2 second cooldown. */
public class MedkitItem extends Item {

    public MedkitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            if (!player.getCooldowns().isOnCooldown(this) && player.getHealth() < player.getMaxHealth()) {
                player.getCooldowns().addCooldown(this, 40);
            }
            return InteractionResultHolder.success(stack);
        }
        CompoundTag tag = player.getPersistentData();
        long last = tag.getLong("snowyrails_medkit");
        if (level.getGameTime() - last < 40) {
            return InteractionResultHolder.fail(stack);
        }
        if (player.getHealth() < player.getMaxHealth()) {
            tag.putLong("snowyrails_medkit", level.getGameTime());
            player.heal(8.0F);
            stack.shrink(1);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.2F);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }
}
