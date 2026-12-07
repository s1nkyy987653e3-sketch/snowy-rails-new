package com.snowyrails.registry;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.block.GaugeBlock;
import com.snowyrails.blockentity.AuroraCargoBlockEntity;
import com.snowyrails.blockentity.GaugeBlockEntity;
import com.snowyrails.blockentity.LampBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {

    private ModBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SnowyRailsMod.MODID);

    public static final RegistryObject<BlockEntityType<GaugeBlockEntity>> GAUGE =
            BLOCK_ENTITIES.register("gauge", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new GaugeBlockEntity(pos, state, GaugeBlock.Kind.FUEL),
                    ModBlocks.GAUGE_FUEL.get(), ModBlocks.GAUGE_WEAR.get()).build(null));

    public static final RegistryObject<BlockEntityType<LampBlockEntity>> LAMP =
            BLOCK_ENTITIES.register("lamp", () -> BlockEntityType.Builder.of(
                    LampBlockEntity::new,
                    ModBlocks.WALL_LAMP.get(), ModBlocks.STRING_LIGHTS.get()).build(null));

    public static final RegistryObject<BlockEntityType<AuroraCargoBlockEntity>> AURORA =
            BLOCK_ENTITIES.register("aurora", () -> BlockEntityType.Builder.of(
                    AuroraCargoBlockEntity::new,
                    ModBlocks.AURORA_CARGO.get()).build(null));
}
