package com.snowyrails.network;

import com.snowyrails.SnowyRailsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {

    private ModNetwork() {}

    public static SimpleChannel CHANNEL;

    public static void init() {
        if (CHANNEL != null) {
            return;
        }
        CHANNEL = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(SnowyRailsMod.MODID, "main"),
                () -> Packets.PROTOCOL,
                remote -> remote.equals(Packets.PROTOCOL),
                remote -> remote.equals(Packets.PROTOCOL));

        int id = 0;
        CHANNEL.registerMessage(id++, Packets.TrainStatePacket.class,
                Packets.TrainStatePacket::enc, Packets.TrainStatePacket::dec, Packets.TrainStatePacket::handle);
        CHANNEL.registerMessage(id++, Packets.EngineStatePacket.class,
                Packets.EngineStatePacket::enc, Packets.EngineStatePacket::dec, Packets.EngineStatePacket::handle);
        CHANNEL.registerMessage(id++, Packets.ColdPacket.class,
                Packets.ColdPacket::enc, Packets.ColdPacket::dec, Packets.ColdPacket::handle);
        CHANNEL.registerMessage(id++, Packets.StartCutscenePacket.class,
                Packets.StartCutscenePacket::enc, Packets.StartCutscenePacket::dec, Packets.StartCutscenePacket::handle);
        CHANNEL.registerMessage(id++, Packets.BossBarPacket.class,
                Packets.BossBarPacket::enc, Packets.BossBarPacket::dec, Packets.BossBarPacket::handle);
        CHANNEL.registerMessage(id++, Packets.TrainBlocksPacket.class,
                Packets.TrainBlocksPacket::enc, Packets.TrainBlocksPacket::dec, Packets.TrainBlocksPacket::handle);
        CHANNEL.registerMessage(id++, Packets.ThrottlePacket.class,
                Packets.ThrottlePacket::enc, Packets.ThrottlePacket::dec, Packets.ThrottlePacket::handle);
        CHANNEL.registerMessage(id++, Packets.BrakePacket.class,
                Packets.BrakePacket::enc, Packets.BrakePacket::dec, Packets.BrakePacket::handle);
        CHANNEL.registerMessage(id++, Packets.EngineActionPacket.class,
                Packets.EngineActionPacket::enc, Packets.EngineActionPacket::dec, Packets.EngineActionPacket::handle);
        CHANNEL.registerMessage(id++, Packets.TrainInteractPacket.class,
                Packets.TrainInteractPacket::enc, Packets.TrainInteractPacket::dec, Packets.TrainInteractPacket::handle);
        CHANNEL.registerMessage(id++, Packets.ShootPacket.class,
                Packets.ShootPacket::enc, Packets.ShootPacket::dec, Packets.ShootPacket::handle);
    }
}
