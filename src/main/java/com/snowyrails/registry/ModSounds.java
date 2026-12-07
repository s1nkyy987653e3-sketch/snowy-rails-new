package com.snowyrails.registry;

import com.snowyrails.SnowyRailsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {

    private ModSounds() {}

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENT, SnowyRailsMod.MODID);

    public static final RegistryObject<SoundEvent> CUTSCENE_DRONE = register("cutscene_drone");
    public static final RegistryObject<SoundEvent> NARRATOR_CHIME = register("narrator_chime");
    public static final RegistryObject<SoundEvent> ENGINE_START = register("engine_start");
    public static final RegistryObject<SoundEvent> ENGINE_STOP = register("engine_stop");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(SnowyRailsMod.MODID, name)));
    }
}
