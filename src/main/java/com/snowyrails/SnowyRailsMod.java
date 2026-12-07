package com.snowyrails;

import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.registry.ModBiomes;
import com.snowyrails.registry.ModBlockEntities;
import com.snowyrails.registry.ModBlocks;
import com.snowyrails.registry.ModChunkGenerators;
import com.snowyrails.registry.ModEntities;
import com.snowyrails.registry.ModItems;
import com.snowyrails.registry.ModSounds;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(SnowyRailsMod.MODID)
public class SnowyRailsMod {

    public static final String MODID = "snowyrails";

    public SnowyRailsMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SnowyRailsConfig.SERVER_SPEC);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SnowyRailsConfig.CLIENT_SPEC);
        }

        ModBlocks.BLOCKS.register();
        ModBlockEntities.BLOCK_ENTITIES.register();
        ModItems.ITEMS.register();
        ModEntities.ENTITY_TYPES.register();
        ModSounds.SOUND_EVENTS.register();
        ModBiomes.BIOMES.register();
        ModChunkGenerators.CHUNK_GENERATORS.register();

        MinecraftForge.EVENT_BUS.register(this);
    }
}
