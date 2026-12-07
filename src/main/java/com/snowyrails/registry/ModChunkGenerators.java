package com.snowyrails.registry;

import com.mojang.serialization.Codec;
import com.snowyrails.SnowyRailsMod;
import com.snowyrails.world.SnowyChunkGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModChunkGenerators {

    private ModChunkGenerators() {}

    public static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, SnowyRailsMod.MODID);

    public static final RegistryObject<Codec<SnowyChunkGenerator>> SNOWY =
            CHUNK_GENERATORS.register("snowy", () -> SnowyChunkGenerator.CODEC);
}
