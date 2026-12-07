package com.snowyrails.block;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.engine.EngineSystem;
import com.snowyrails.network.ModNetwork;
import com.snowyrails.network.Packets;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The locomotive engine. Fuel with coal, repair with iron ingots, hold right click to restart.
 * There is NO off button. The hidden 30s timer runs while the engine is dead.
 */
public class EngineBlock extends Block {

    public EngineBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isCoal = stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
        boolean isIron = stack.is(Items.IRON_INGOT);

        if (level.isClientSide) {
            if (isCoal) {
                ModNetwork.CHANNEL.sendToServer(new Packets.EngineActionPacket(Packets.EngineActionPacket.FUEL));
            } else if (isIron) {
                ModNetwork.CHANNEL.sendToServer(new Packets.EngineActionPacket(Packets.EngineActionPacket.REPAIR));
            }
            return InteractionResult.SUCCESS;
        }

        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.CONSUME;
        }
        TrainSavedData data = TrainSavedData.get(sp.serverLevel());

        if (isCoal) {
            if (data.fuelTicks < SnowyRailsConfig.SERVER.maxFuelTicks.get()) {
                data.fuelTicks = Math.min(SnowyRailsConfig.SERVER.maxFuelTicks.get(),
                        data.fuelTicks + SnowyRailsConfig.SERVER.coalFuelTicks.get());
                stack.shrink(1);
                level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 0.6F, 0.8F);
                sp.sendSystemMessage(Component.translatable("msg.snowyrails.coal_added", data.fuelTicks / 20), true);
                data.setDirty();
                EngineSystem.syncEngine(level, data);
            }
            return InteractionResult.CONSUME;
        }
        if (isIron) {
            if (data.wearPercent > 0.0F) {
                data.wearPercent = (float) Math.max(0.0D, data.wearPercent - SnowyRailsConfig.SERVER.repairAmount.get());
                stack.shrink(1);
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, 1.4F);
                sp.sendSystemMessage(Component.translatable("msg.snowyrails.engine_repaired", Math.round(data.wearPercent)), true);
                data.setDirty();
                EngineSystem.syncEngine(level, data);
            }
            return InteractionResult.CONSUME;
        }

        // Empty hand: report state, never revealing the hidden timer.
        if (data.engineRunning) {
            sp.sendSystemMessage(Component.translatable("msg.snowyrails.engine_running",
                    data.fuelTicks / 20, Math.round(data.wearPercent)), true);
        } else {
            sp.sendSystemMessage(Component.translatable("msg.snowyrails.engine_stopped",
                    data.fuelTicks / 20, Math.round(data.wearPercent)), true);
        }
        return InteractionResult.CONSUME;
    }

    /** Applies FUEL / REPAIR / RESTART actions coming from EngineActionPacket. */
    public static void handleAction(ServerPlayer player, int action) {
        Level level = player.serverLevel();
        TrainSavedData data = TrainSavedData.get(level);
        switch (action) {
            case Packets.EngineActionPacket.FUEL -> {
                if (hasCoal(player) && data.fuelTicks < SnowyRailsConfig.SERVER.maxFuelTicks.get()) {
                    data.fuelTicks = Math.min(SnowyRailsConfig.SERVER.maxFuelTicks.get(),
                            data.fuelTicks + SnowyRailsConfig.SERVER.coalFuelTicks.get());
                    shrinkOne(player, Items.COAL, Items.CHARCOAL);
                    level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 0.6F, 0.8F);
                    player.sendSystemMessage(Component.translatable("msg.snowyrails.coal_added", data.fuelTicks / 20), true);
                    data.setDirty();
                    EngineSystem.syncEngine(level, data);
                }
            }
            case Packets.EngineActionPacket.REPAIR -> {
                if (player.getMainHandItem().is(Items.IRON_INGOT) || player.getOffhandItem().is(Items.IRON_INGOT)) {
                    if (data.wearPercent > 0.0F) {
                        data.wearPercent = (float) Math.max(0.0D,
                                data.wearPercent - SnowyRailsConfig.SERVER.repairAmount.get());
                        shrinkOne(player, Items.IRON_INGOT);
                        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, 1.4F);
                        player.sendSystemMessage(Component.translatable("msg.snowyrails.engine_repaired", Math.round(data.wearPercent)), true);
                        data.setDirty();
                        EngineSystem.syncEngine(level, data);
                    }
                }
            }
            case Packets.EngineActionPacket.RESTART_HOLD -> {
                data.engineHoldTicks++;
                data.engineHoldHeld = true;
                if (data.engineHoldTicks >= SnowyRailsConfig.SERVER.restartHoldTicks.get()) {
                    data.engineHoldTicks = 0;
                    EngineSystem.tryRestart(level, data, player);
                } else {
                    data.setDirty();
                }
            }
            default -> {
            }
        }
    }

    private static boolean hasCoal(Player player) {
        return player.getMainHandItem().is(Items.COAL) || player.getMainHandItem().is(Items.CHARCOAL)
                || player.getOffhandItem().is(Items.COAL) || player.getOffhandItem().is(Items.CHARCOAL);
    }

    private static void shrinkOne(Player player, net.minecraft.world.item.Item... items) {
        for (net.minecraft.world.item.Item item : items) {
            if (player.getMainHandItem().is(item)) {
                player.getMainHandItem().shrink(1);
                return;
            }
            if (player.getOffhandItem().is(item)) {
                player.getOffhandItem().shrink(1);
                return;
            }
        }
    }
}
