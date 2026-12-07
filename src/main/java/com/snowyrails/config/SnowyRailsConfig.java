package com.snowyrails.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** All gameplay numbers live here. Server values are authoritative. */
public final class SnowyRailsConfig {

    private SnowyRailsConfig() {}

    // ---------------- SERVER ----------------
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    public static final class Server {
        // Train motion
        public final ForgeConfigSpec.DoubleValue maxSpeed;        // blocks per second
        public final ForgeConfigSpec.DoubleValue accel;           // blocks per second squared
        public final ForgeConfigSpec.DoubleValue decel;
        public final ForgeConfigSpec.DoubleValue entityRadius;
        public final ForgeConfigSpec.IntValue stopHoldTicks;
        public final ForgeConfigSpec.DoubleValue clientSnapThreshold;
        public final ForgeConfigSpec.DoubleValue clientErrLerp;

        // Engine
        public final ForgeConfigSpec.IntValue coalFuelTicks;
        public final ForgeConfigSpec.DoubleValue idleFuelMult;
        public final ForgeConfigSpec.DoubleValue wearFullSeconds;
        public final ForgeConfigSpec.DoubleValue idleWearMult;
        public final ForgeConfigSpec.DoubleValue repairAmount;
        public final ForgeConfigSpec.IntValue restartHoldTicks;
        public final ForgeConfigSpec.IntValue hiddenDeathTicks;
        public final ForgeConfigSpec.IntValue maxFuelTicks;

        // Cold
        public final ForgeConfigSpec.IntValue baseColdSeconds;
        public final ForgeConfigSpec.IntValue tier1Seconds;
        public final ForgeConfigSpec.IntValue tier2Seconds;
        public final ForgeConfigSpec.IntValue tier3Seconds;
        public final ForgeConfigSpec.DoubleValue heatRegenMult;
        public final ForgeConfigSpec.IntValue freezeDamageInterval;

        // Cargo
        public final ForgeConfigSpec.DoubleValue cargoMaxHP;
        public final ForgeConfigSpec.DoubleValue cargoHitDamage;

        // Stations
        public final ForgeConfigSpec.IntValue sectorStepMin;
        public final ForgeConfigSpec.IntValue sectorStepMax;
        public final ForgeConfigSpec.IntValue tiersPerLevel;
        public final ForgeConfigSpec.IntValue hutDistMin;
        public final ForgeConfigSpec.IntValue hutDistMax;
        public final ForgeConfigSpec.IntValue khDistMin;
        public final ForgeConfigSpec.IntValue khDistMax;
        public final ForgeConfigSpec.IntValue cityDistMin;
        public final ForgeConfigSpec.IntValue cityDistMax;

        // Bandits
        public final ForgeConfigSpec.IntValue banditSpawnDistance;
        public final ForgeConfigSpec.IntValue l1CountMin, l1CountMax, l1Hp;
        public final ForgeConfigSpec.DoubleValue l1Dmg;
        public final ForgeConfigSpec.IntValue l2CountMin, l2CountMax, l2Hp, l2Ranged;
        public final ForgeConfigSpec.DoubleValue l2Dmg;
        public final ForgeConfigSpec.IntValue l3CountMin, l3CountMax, l3Hp, l3Armor;
        public final ForgeConfigSpec.DoubleValue l3DmgMin, l3DmgMax;
        public final ForgeConfigSpec.IntValue vandalMin, vandalMax, panelBreakEvery;
        public final ForgeConfigSpec.DoubleValue vandalWear;

        // Weapons
        public final ForgeConfigSpec.DoubleValue pistolDamage;
        public final ForgeConfigSpec.IntValue pistolCooldown;
        public final ForgeConfigSpec.DoubleValue rifleDamage;
        public final ForgeConfigSpec.IntValue rifleCooldown;
        public final ForgeConfigSpec.IntValue ammoStack;

        // Yeti
        public final ForgeConfigSpec.DoubleValue yetiHp;
        public final ForgeConfigSpec.IntValue yetiAoeRange;
        public final ForgeConfigSpec.DoubleValue yetiAoeDamage;
        public final ForgeConfigSpec.DoubleValue boulderDamage;
        public final ForgeConfigSpec.IntValue yetiStopField;

        // Cutscenes
        public final ForgeConfigSpec.IntValue deathMinSeconds;
        public final ForgeConfigSpec.IntValue deathMaxSeconds;

        // Reset
        public final ForgeConfigSpec.IntValue corridorHalfWidth;

        Server(ForgeConfigSpec.Builder b) {
            b.push("train");
            maxSpeed = b.comment("Max speed, blocks/sec").defineInRange("maxSpeed", 12.0D, 1.0D, 60.0D);
            accel = b.comment("Acceleration, blocks/sec^2").defineInRange("accel", 0.5D, 0.05D, 20.0D);
            decel = b.comment("Braking/deceleration, blocks/sec^2").defineInRange("decel", 0.5D, 0.05D, 20.0D);
            entityRadius = b.defineInRange("entityRadius", 34.0D, 8.0D, 128.0D);
            stopHoldTicks = b.comment("Ticks at zero speed before disassembly snap").defineInRange("stopHoldTicks", 8, 0, 100);
            clientSnapThreshold = b.comment("Client prediction error above which we snap").defineInRange("clientSnapThreshold", 8.0D, 1.0D, 64.0D);
            clientErrLerp = b.comment("Client prediction error smoothing factor").defineInRange("clientErrLerp", 0.14D, 0.01D, 1.0D);
            b.pop();

            b.push("engine");
            coalFuelTicks = b.comment("Fuel seconds*20 per coal lump (90s)").defineInRange("coalFuelTicks", 1800, 20, 72000);
            idleFuelMult = b.defineInRange("idleFuelMult", 0.35D, 0.0D, 1.0D);
            wearFullSeconds = b.comment("Seconds of movement for +100% wear").defineInRange("wearFullSeconds", 720.0D, 10.0D, 10000.0D);
            idleWearMult = b.defineInRange("idleWearMult", 0.25D, 0.0D, 1.0D);
            repairAmount = b.comment("Wear percent removed per iron ingot").defineInRange("repairAmount", 25.0D, 1.0D, 100.0D);
            restartHoldTicks = b.comment("Right-click hold to restart (4s)").defineInRange("restartHoldTicks", 80, 5, 400);
            hiddenDeathTicks = b.comment("Hidden 30s timer after engine dies").defineInRange("hiddenDeathTicks", 600, 20, 12000);
            maxFuelTicks = b.defineInRange("maxFuelTicks", 7200, 1800, 72000);
            b.pop();

            b.push("cold");
            baseColdSeconds = b.defineInRange("baseColdSeconds", 10, 1, 600);
            tier1Seconds = b.defineInRange("tier1Seconds", 30, 1, 3600);
            tier2Seconds = b.defineInRange("tier2Seconds", 60, 1, 3600);
            tier3Seconds = b.defineInRange("tier3Seconds", 300, 1, 7200);
            heatRegenMult = b.defineInRange("heatRegenMult", 4.0D, 1.0D, 100.0D);
            freezeDamageInterval = b.comment("Ticks between 1HP freeze damage").defineInRange("freezeDamageInterval", 40, 5, 400);
            b.pop();

            b.push("cargo");
            cargoMaxHP = b.defineInRange("cargoMaxHP", 100.0D, 10.0D, 10000.0D);
            cargoHitDamage = b.defineInRange("cargoHitDamage", 8.0D, 1.0D, 100.0D);
            b.pop();

            b.push("stations");
            sectorStepMin = b.defineInRange("sectorStepMin", 600, 100, 5000);
            sectorStepMax = b.defineInRange("sectorStepMax", 800, 100, 5000);
            tiersPerLevel = b.comment("Stations per level before the next one unlocks (4xL1, 4xL2, 4xL3)").defineInRange("tiersPerLevel", 4, 1, 16);
            hutDistMin = b.comment("L1 hut distance from track, blocks").defineInRange("hutDistMin", 15, 5, 60);
            hutDistMax = b.defineInRange("hutDistMax", 25, 6, 80);
            khDistMin = b.comment("L2 khrushchevka distance").defineInRange("khDistMin", 60, 20, 160);
            khDistMax = b.defineInRange("khDistMax", 90, 25, 200);
            cityDistMin = b.comment("L3 city distance").defineInRange("cityDistMin", 100, 40, 240);
            cityDistMax = b.defineInRange("cityDistMax", 140, 50, 280);
            b.pop();

            b.push("bandits");
            banditSpawnDistance = b.defineInRange("banditSpawnDistance", 60, 10, 256);
            l1CountMin = b.defineInRange("l1CountMin", 2, 1, 30);
            l1CountMax = b.defineInRange("l1CountMax", 3, 1, 30);
            l1Hp = b.defineInRange("l1Hp", 20, 1, 1000);
            l1Dmg = b.defineInRange("l1Dmg", 3.0D, 0.5D, 40.0D);
            l2CountMin = b.defineInRange("l2CountMin", 4, 1, 30);
            l2CountMax = b.defineInRange("l2CountMax", 5, 1, 30);
            l2Hp = b.defineInRange("l2Hp", 24, 1, 1000);
            l2Ranged = b.defineInRange("l2Ranged", 2, 0, 30);
            l2Dmg = b.defineInRange("l2Dmg", 4.0D, 0.5D, 40.0D);
            l3CountMin = b.defineInRange("l3CountMin", 6, 1, 40);
            l3CountMax = b.defineInRange("l3CountMax", 8, 1, 40);
            l3Hp = b.defineInRange("l3Hp", 30, 1, 1000);
            l3Armor = b.defineInRange("l3Armor", 6, 0, 30);
            l3DmgMin = b.defineInRange("l3DmgMin", 5.0D, 0.5D, 40.0D);
            l3DmgMax = b.defineInRange("l3DmgMax", 6.0D, 0.5D, 40.0D);
            vandalMin = b.defineInRange("vandalMin", 1, 0, 10);
            vandalMax = b.defineInRange("vandalMax", 2, 0, 10);
            vandalWear = b.comment("Wear percent added per vandal engine hit").defineInRange("vandalWear", 2.0D, 0.0D, 100.0D);
            panelBreakEvery = b.comment("Hits needed to break a hull panel").defineInRange("panelBreakEvery", 5, 1, 100);
            b.pop();

            b.push("weapons");
            pistolDamage = b.defineInRange("pistolDamage", 6.0D, 0.5D, 100.0D);
            pistolCooldown = b.comment("Ticks between pistol shots (4/sec)").defineInRange("pistolCooldown", 5, 1, 100);
            rifleDamage = b.defineInRange("rifleDamage", 12.0D, 0.5D, 100.0D);
            rifleCooldown = b.comment("Ticks between rifle shots (1/sec)").defineInRange("rifleCooldown", 20, 1, 200);
            ammoStack = b.defineInRange("ammoStack", 16, 1, 64);
            b.pop();

            b.push("yeti");
            yetiHp = b.defineInRange("yetiHp", 300.0D, 20.0D, 10000.0D);
            yetiAoeRange = b.defineInRange("yetiAoeRange", 3, 1, 16);
            yetiAoeDamage = b.defineInRange("yetiAoeDamage", 10.0D, 1.0D, 100.0D);
            boulderDamage = b.defineInRange("boulderDamage", 8.0D, 1.0D, 100.0D);
            yetiStopField = b.comment("Stop-field radius that halts the train while the yeti lives").defineInRange("yetiStopField", 40, 5, 200);
            b.pop();

            b.push("cutscene");
            deathMinSeconds = b.defineInRange("deathMinSeconds", 15, 5, 120);
            deathMaxSeconds = b.defineInRange("deathMaxSeconds", 20, 5, 120);
            b.pop();

            b.push("reset");
            corridorHalfWidth = b.defineInRange("corridorHalfWidth", 45, 10, 128);
            b.pop();
        }
    }

    // ---------------- CLIENT ----------------
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    public static final class Client {
        public final ForgeConfigSpec.DoubleValue vignetteMaxAlpha;
        public final ForgeConfigSpec.BooleanValue showColdBar;
        public final ForgeConfigSpec.IntValue crosshairType;
        public final ForgeConfigSpec.DoubleValue hudScale;
        public final ForgeConfigSpec.DoubleValue frostAlphaMax;
        public final ForgeConfigSpec.IntValue gaugeX;
        public final ForgeConfigSpec.IntValue gaugeY;

        Client(ForgeConfigSpec.Builder b) {
            b.push("hud");
            vignetteMaxAlpha = b.comment("Max alpha of the frost vignette").defineInRange("vignetteMaxAlpha", 0.85D, 0.0D, 1.0D);
            showColdBar = b.define("showColdBar", true);
            crosshairType = b.comment("0..6 crosshair style").defineInRange("crosshairType", 0, 0, 5);
            hudScale = b.defineInRange("hudScale", 1.0D, 0.5D, 2.0D);
            frostAlphaMax = b.defineInRange("frostAlphaMax", 0.85D, 0.0D, 1.0D);
            gaugeX = b.comment("Gauge X offset from the right edge").defineInRange("gaugeX", -108, -512, 0);
            gaugeY = b.comment("Gauge Y offset from the bottom edge").defineInRange("gaugeY", -54, -512, 0);
            b.pop();
        }
    }

    static {
        ForgeConfigSpec.Builder server = new ForgeConfigSpec.Builder();
        SERVER = new Server(server);
        SERVER_SPEC = server.build();

        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        CLIENT = new Client(client);
        CLIENT_SPEC = client.build();
    }
}
