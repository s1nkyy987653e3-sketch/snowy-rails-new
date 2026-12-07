package com.snowyrails.event;

import com.snowyrails.SnowyRailsMod;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = SnowyRailsMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModBusEvents {

    private ModBusEvents() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(com.snowyrails.network.ModNetwork::init);
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(com.snowyrails.registry.ModEntities.BANDIT.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 20.0D)
                        .add(Attributes.ATTACK_DAMAGE, 3.0D)
                        .add(Attributes.ARMOR, 0.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.28D)
                        .add(Attributes.FOLLOW_RANGE, 64.0D)
                        .build());
        event.put(com.snowyrails.registry.ModEntities.YETI.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 300.0D)
                        .add(Attributes.ATTACK_DAMAGE, 10.0D)
                        .add(Attributes.MOVEMENT_SPEED, 0.24D)
                        .add(Attributes.FOLLOW_RANGE, 80.0D)
                        .build());
        event.put(com.snowyrails.registry.ModEntities.SURVIVOR.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MOVEMENT_SPEED, 0.25D)
                        .add(Attributes.FOLLOW_RANGE, 12.0D)
                        .build());
        event.put(com.snowyrails.registry.ModEntities.BLACK_CAT.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MOVEMENT_SPEED, 0.3D)
                        .add(Attributes.FOLLOW_RANGE, 16.0D)
                        .build());
    }
}
