package com.snowyrails.event;

import com.snowyrails.cold.ColdSystem;
import com.snowyrails.cutscene.CutsceneManager;
import com.snowyrails.engine.EngineSystem;
import com.snowyrails.savedata.TrainSavedData;
import com.snowyrails.train.TrainContraptionEntity;
import com.snowyrails.train.TrainMotion;
import com.snowyrails.world.ResetManager;
import com.snowyrails.world.StationDirector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = com.snowyrails.SnowyRailsMod.MODID)
public final class CommonEvents {

    private CommonEvents() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        TrainSavedData data = TrainSavedData.get(level);
        EngineSystem.tick(level, data);
        TrainMotion.tick(level, data);
        ColdSystem.tick(level, data);
        StationDirector.tick(level, data);
        CutsceneManager.tick(level, data);
        if (level.getGameTime() % 10 == 0) {
            EngineSystem.sync(level, data);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.level() instanceof ServerLevel level
                && event.isWasDeath()) {
            ResetManager.onRespawn(level, player);
        }
    }

    @SubscribeEvent
    public static void onMount(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof TrainContraptionEntity train) {
            train.forgetRider(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.getVehicle() instanceof TrainContraptionEntity train) {
                train.forgetRider(player);
            }
            if (player.level() instanceof ServerLevel level) {
                TrainSavedData data = TrainSavedData.get(level);
                player.setRespawnPosition(level.dimension(),
                        com.snowyrails.world.StationBuilder.lobbySpawn(), 0.0F, 0.0F, false);
                data.setDirty();
            }
        }
    }
}
