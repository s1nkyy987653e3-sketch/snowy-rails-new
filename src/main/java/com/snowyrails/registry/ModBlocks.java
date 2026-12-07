package com.snowyrails.registry;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.block.AuroraCargoBlock;
import com.snowyrails.block.EngineBlock;
import com.snowyrails.block.GaugeBlock;
import com.snowyrails.block.LeverBlock;
import com.snowyrails.block.PoweredLampBlock;
import com.snowyrails.block.SofaBlock;
import com.snowyrails.block.TrainBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Exactly 58 blocks: the train roster (structure, cab, cargo, kitchen, beds) plus the
 * frozen world (huts, khrushchevkas, depot, lamps, decor).
 */
public final class ModBlocks {

    private ModBlocks() {}

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SnowyRailsMod.MODID);

    // ---- helpers ----
    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F).sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties cloth() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.RED).strength(0.8F).sound(SoundType.WOOL);
    }

    private static BlockBehaviour.Properties plain(String ignored) {
        return BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.STONE);
    }

    private static RegistryObject<Block> reg(String name, BlockBehaviour.Properties props) {
        return BLOCKS.register(name, () -> new Block(props));
    }

    // ================= 1-7 train structure =================
    public static final RegistryObject<Block> METAL_FLOOR = reg("metal_floor", metal().strength(3.0F));
    public static final RegistryObject<Block> METAL_WALL = reg("metal_wall", metal().strength(3.0F));
    public static final RegistryObject<Block> METAL_WALL_WINDOW = reg("metal_wall_window",
            metal().strength(2.0F).noOcclusion());
    public static final RegistryObject<Block> METAL_CEILING = reg("metal_ceiling", metal().strength(2.0F));
    public static final RegistryObject<Block> ROOF_SNOW = reg("roof_snow",
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.8F).sound(SoundType.SNOW));
    public static final RegistryObject<Block> TRAIN_DOOR = reg("train_door", metal().strength(2.0F));
    public static final RegistryObject<Block> CAR_END = reg("car_end", metal().strength(3.5F));

    // ================= 8-18 interior =================
    public static final RegistryObject<Block> WOOD_FLOOR = reg("wood_floor", wood().strength(2.0F));
    public static final RegistryObject<Block> WOOD_WALL = reg("wood_wall", wood().strength(2.0F));
    public static final RegistryObject<Block> WOOD_CEILING = reg("wood_ceiling", wood().strength(1.5F));
    public static final RegistryObject<Block> FROST_WINDOW = reg("frost_window",
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.4F).sound(SoundType.GLASS).noOcclusion());
    public static final RegistryObject<Block> PIPE = reg("pipe", metal().strength(2.0F));
    public static final RegistryObject<Block> WALL_LAMP = BLOCKS.register("wall_lamp",
            () -> new PoweredLampBlock(true, 14, metal().strength(1.0F).lightLevel(s -> s.getValue(PoweredLampBlock.LIT) ? 14 : 0)));
    public static final RegistryObject<Block> STRING_LIGHTS = BLOCKS.register("string_lights",
            () -> new PoweredLampBlock(true, 8, wood().strength(0.3F).noCollission().lightLevel(s -> s.getValue(PoweredLampBlock.LIT) ? 8 : 0)));
    public static final RegistryObject<Block> BOOKSHELF = reg("bookshelf", wood().strength(1.5F));
    public static final RegistryObject<Block> POSTER = reg("poster", wood().strength(0.6F));
    public static final RegistryObject<Block> COAT_RACK = reg("coat_rack", wood().strength(1.0F));
    public static final RegistryObject<Block> RADIATOR = reg("radiator", metal().strength(2.0F));

    // ================= 19-25 cab =================
    public static final RegistryObject<Block> DRIVER_SEAT = reg("driver_seat", cloth());
    public static final RegistryObject<Block> THROTTLE_LEVER = BLOCKS.register("throttle_lever",
            () -> new LeverBlock(LeverBlock.Mode.THROTTLE, metal().strength(1.5F)));
    public static final RegistryObject<Block> BRAKE_LEVER = BLOCKS.register("brake_lever",
            () -> new LeverBlock(LeverBlock.Mode.BRAKE, metal().strength(1.5F)));
    public static final RegistryObject<Block> GAUGE_FUEL = BLOCKS.register("gauge_fuel",
            () -> new GaugeBlock(GaugeBlock.Kind.FUEL, metal().strength(1.0F)
                    .lightLevel(s -> s.getValue(GaugeBlock.LIT) ? 5 : 0)));
    public static final RegistryObject<Block> GAUGE_WEAR = BLOCKS.register("gauge_wear",
            () -> new GaugeBlock(GaugeBlock.Kind.WEAR, metal().strength(1.0F)
                    .lightLevel(s -> s.getValue(GaugeBlock.LIT) ? 4 : 0)));
    public static final RegistryObject<Block> ENGINE_BLOCK = BLOCKS.register("engine_block",
            () -> new EngineBlock(metal().strength(4.0F).lightLevel(s -> 6)));
    public static final RegistryObject<Block> ENGINE_HATCH = reg("engine_hatch", metal().strength(3.0F));

    // ================= 26-28 cargo =================
    public static final RegistryObject<Block> CARGO_CRATE = reg("cargo_crate", wood().strength(2.0F));
    public static final RegistryObject<Block> AURORA_CARGO = BLOCKS.register("aurora_cargo",
            () -> new AuroraCargoBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(-1.0F).sound(SoundType.METAL).lightLevel(s -> 7).noOcclusion()));
    public static final RegistryObject<Block> CARGO_SHELF = reg("cargo_shelf", metal().strength(2.0F));

    // ================= 29-34 kitchen / sofa =================
    public static final RegistryObject<Block> SOFA = BLOCKS.register("sofa", () -> new SofaBlock(cloth()));
    public static final RegistryObject<Block> KITCHEN_COUNTER = reg("kitchen_counter", metal().strength(2.0F));
    public static final RegistryObject<Block> KITCHEN_STOVE = reg("kitchen_stove", metal().strength(2.5F).lightLevel(s -> 8));
    public static final RegistryObject<Block> TABLE = reg("table", wood().strength(1.5F));
    public static final RegistryObject<Block> THERMOS = reg("thermos", metal().strength(0.8F));
    public static final RegistryObject<Block> BREAD_BOARD = reg("bread_board", wood().strength(1.0F));

    // ================= 35-36 beds =================
    public static final RegistryObject<Block> TRAIN_BED = BLOCKS.register("train_bed",
            () -> new TrainBedBlock(cloth().strength(0.8F)));
    public static final RegistryObject<Block> NIGHTSTAND = reg("nightstand", wood().strength(1.5F));

    // ================= 37 world lamp =================
    public static final RegistryObject<Block> LAMP_POST = reg("lamp_post",
            metal().strength(2.0F).lightLevel(s -> 13).noOcclusion());

    // ================= 38-42 L1 huts =================
    public static final RegistryObject<Block> HUT_WALL = reg("hut_wall", wood().strength(2.0F));
    public static final RegistryObject<Block> HUT_ROOF = reg("hut_roof", wood().strength(1.5F));
    public static final RegistryObject<Block> HUT_FLOOR = reg("hut_floor", wood().strength(1.5F));
    public static final RegistryObject<Block> HUT_WINDOW = reg("hut_window",
            wood().strength(1.0F).noOcclusion());
    public static final RegistryObject<Block> HUT_DOOR = reg("hut_door", wood().strength(1.5F));

    // ================= 43-48 L2 khrushchevkas =================
    public static final RegistryObject<Block> KH_WALL = reg("kh_wall", plain("kh").strength(2.5F));
    public static final RegistryObject<Block> KH_WALL_WINDOW = reg("kh_wall_window",
            plain("khw").strength(1.5F).noOcclusion());
    public static final RegistryObject<Block> KH_FLOOR = reg("kh_floor", plain("khf").strength(2.0F));
    public static final RegistryObject<Block> KH_CEILING = reg("kh_ceiling", plain("khc").strength(1.5F));
    public static final RegistryObject<Block> KH_ROOF = reg("kh_roof", plain("khr").strength(2.0F));
    public static final RegistryObject<Block> KH_DOOR = reg("kh_door", wood().strength(1.5F));

    // ================= 49-54 depot =================
    public static final RegistryObject<Block> DEPOT_WALL = reg("depot_wall", wood().strength(2.5F));
    public static final RegistryObject<Block> DEPOT_BEAM = reg("depot_beam", wood().strength(3.0F));
    public static final RegistryObject<Block> DEPOT_ROOF = reg("depot_roof", wood().strength(2.0F));
    public static final RegistryObject<Block> DEPOT_GATE = reg("depot_gate", wood().strength(4.0F));
    public static final RegistryObject<Block> DEPOT_LAMP = reg("depot_lamp",
            metal().strength(1.0F).lightLevel(s -> 14).noOcclusion());
    public static final RegistryObject<Block> STATION_SIGN = reg("station_sign", wood().strength(1.5F));

    // ================= 55-58 misc =================
    public static final RegistryObject<Block> ICE_PILLAR = reg("ice_pillar",
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.5F).sound(SoundType.GLASS).noOcclusion());
    public static final RegistryObject<Block> COAL_PILE = reg("coal_pile",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.8F).sound(SoundType.SAND));
    public static final RegistryObject<Block> DAMAGED_PANEL = reg("damaged_panel", metal().strength(1.5F));
    public static final RegistryObject<Block> WAITING_BENCH = reg("waiting_bench", wood().strength(1.5F));
}
