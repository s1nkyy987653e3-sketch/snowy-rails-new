package com.snowyrails.registry;

import com.snowyrails.SnowyRailsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Perpetual snowstorm biome: precipitation snow, temperature -0.8, constant snowfall. */
public final class ModBiomes {

    private ModBiomes() {}

    public static final DeferredRegister<Biome> BIOMES =
            DeferredRegister.create(Registries.BIOME, SnowyRailsMod.MODID);

    public static final RegistryObject<Biome> SNOWY_WASTES = BIOMES.register("snowy_wastes", () ->
            new Biome.BiomeBuilder()
                    .precipitation(Biome.Precipitation.SNOW)
                    .temperature(-0.8F)
                    .downfall(1.0F)
                    .specialEffects(new BiomeSpecialEffects.Builder()
                            .fogColor(0x7da0b8)
                            .waterColor(0x3f5a72)
                            .waterFogColor(0x274457)
                            .skyColor(0x1b2632)
                            .ambientMoodSound(net.minecraft.world.level.biome.AmbientMoodSettings.LEGACY_CAVE_MOOD)
                            .build())
                    .mobSpawnSettings(new MobSpawnSettings.Builder()
                            .build())
                    .generationSettings(new BiomeGenerationSettings.Builder()
                            .build())
                    .build());
}
