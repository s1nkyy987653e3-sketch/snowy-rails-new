package com.snowyrails.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.snowyrails.config.SnowyRailsConfig;
import com.snowyrails.savedata.TrainSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkPos;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.util.random.WeightedRandomList;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Flat snowy wasteland with a railway embankment, lamp posts, the start lobby,
 * the parked train and all stations. Everything is placed inside fillFromNoise
 * through CompletableFuture.supplyAsync(executor).
 */
public class SnowyChunkGenerator extends ChunkGenerator {

    public static final Codec<SnowyChunkGenerator> CODEC = RecordCodecBuilder.create(inst ->
            inst.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource))
                    .apply(inst, SnowyChunkGenerator::new));

    public SnowyChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structures, ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(() -> {
            generate(chunk);
            return chunk;
        }, executor);
    }

    // ------------------------------------------------------------ generation

    private void generate(ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        int minX = cp.getMinBlockX();
        int minZ = cp.getMinBlockZ();
        long seed = WorldGenContext.isReady() ? WorldGenContext.worldSeed() : 0L;
        TrainSavedData data = WorldGenContext.data();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // 1) plain + embankment + rails + sleepers
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                boolean track = WorldGenMath.onTrack(wz);
                set(chunk, pos, wx, WorldGenMath.PLAIN_Y, wz,
                        track ? Blocks.GRAVEL.defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState());
                if (track) {
                    set(chunk, pos, wx, WorldGenMath.EMBANK_TOP_Y, wz, Blocks.GRAVEL.defaultBlockState());
                }
                if (wz == -1 || wz == 1) {
                    set(chunk, pos, wx, WorldGenMath.RAIL_Y, wz, Blocks.RAIL.defaultBlockState());
                } else if (wz == 0 && Math.floorMod(wx, 2) == 0) {
                    set(chunk, pos, wx, WorldGenMath.RAIL_Y, wz, Blocks.OAK_PLANKS.defaultBlockState());
                }
            }
        }

        // 2) lamp posts every 24 blocks beside the track
        for (int lx = 0; lx < 16; lx++) {
            int wx = minX + lx;
            int wz = -4;
            if (!WorldGenMath.isLampPostX(wx)) {
                continue;
            }
            for (int wy = 64; wy <= 73; wy++) {
                set(chunk, pos, wx, wy, wz, Blocks.IRON_BARS.defaultBlockState());
            }
            set(chunk, pos, wx, 74, wz, ModLamp.lamp());
        }

        // 3) start lobby
        if (overlaps(minX, StationBuilder.LOBBY_MIN_X - 1, StationBuilder.LOBBY_MAX_X + 1)
                && overlaps(minZ, StationBuilder.LOBBY_MIN_Z - 1, StationBuilder.LOBBY_MAX_Z + 1)) {
            for (int wx = Math.max(minX, StationBuilder.LOBBY_MIN_X); wx <= Math.min(minX + 15, StationBuilder.LOBBY_MAX_X); wx++) {
                for (int wz = Math.max(minZ, StationBuilder.LOBBY_MIN_Z); wz <= Math.min(minZ + 15, StationBuilder.LOBBY_MAX_Z); wz++) {
                    for (int wy = WorldGenMath.PLAIN_Y; wy <= 68; wy++) {
                        BlockState st = StationBuilder.lobbyAt(wx, wy, wz);
                        if (st != null) {
                            set(chunk, pos, wx, wy, wz, st);
                        }
                    }
                }
            }
        }

        // 4) parked start train
        int startX = WorldGenMath.START_X;
        if (overlaps(minX, startX, startX + TrainLayoutLen.LEN - 1) && overlaps(minZ, -1, 1)) {
            for (int wx = Math.max(minX, startX); wx <= Math.min(minX + 15, startX + TrainLayoutLen.LEN - 1); wx++) {
                for (int wz = Math.max(minZ, -1); wz <= Math.min(minZ + 15, 1); wz++) {
                    for (int wy = WorldGenMath.FLOOR_Y; wy < WorldGenMath.FLOOR_Y + TrainLayoutLen.HEIGHT; wy++) {
                        BlockState st = StationBuilder.trainAt(startX, wx, wy, wz);
                        if (st != null) {
                            set(chunk, pos, wx, wy, wz, st);
                        }
                    }
                }
            }
        }

        // 5) stations / yeti yard / depot
        if (data != null) {
            int stepMin = SnowyRailsConfig.SERVER.sectorStepMin.get();
            int stepMax = SnowyRailsConfig.SERVER.sectorStepMax.get();
            int avg = Math.max(1, (stepMin + stepMax) / 2);
            int est = Math.max(0, (minX - 710 - WorldGenMath.START_X) / stepMax - 2);
            for (int sector = est; ; sector++) {
                int sx = WorldGenMath.sectorStartX(seed, sector, data.runSeedOffset);
                if (sx > minX + 16 + 160) {
                    break;
                }
                int stationX = WorldGenMath.stationX(seed, sector, data.runSeedOffset);
                if (stationX < minX - 160 || stationX > minX + 16 + 160) {
                    continue;
                }
                int level = data.effectiveLevel(sector);
                generateSector(chunk, pos, seed, data, sector, stationX, level, minX, minZ);
            }
        }
    }

    private void generateSector(ChunkAccess chunk, BlockPos.MutableBlockPos pos, long seed, TrainSavedData data,
                                int sector, int stationX, int level, int minX, int minZ) {
        int maxX = minX + 15;
        int maxZ = minZ + 15;
        long s = WorldGenMath.sectorSeed(seed, sector, data.runSeedOffset);

        if (level == 5) {
            int gateX = stationX;
            if (stationX > maxX + 30 || stationX + StationBuilder.DEPOT_LEN < minX - 10) {
                return;
            }
            for (int wx = Math.max(minX, gateX - 1); wx <= Math.min(maxX, gateX + StationBuilder.DEPOT_LEN); wx++) {
                for (int wz = Math.max(minZ, -StationBuilder.DEPOT_HALF_Z); wz <= Math.min(maxZ, StationBuilder.DEPOT_HALF_Z); wz++) {
                    for (int wy = WorldGenMath.PLAIN_Y; wy <= StationBuilder.DEPOT_ROOF_Y; wy++) {
                        BlockState st = StationBuilder.depotAt(gateX, wx, wy, wz);
                        if (st != null) {
                            set(chunk, pos, wx, wy, wz, st);
                        }
                    }
                }
            }
            return;
        }

        int cz = level == 4 ? 0 : WorldGenMath.stationZ(seed, sector, level, data.runSeedOffset);
        int halfX;
        int halfZ;
        int maxY;
        if (level == 1) {
            halfX = 5;
            halfZ = 4;
            maxY = 67;
        } else if (level == 2) {
            halfX = 8;
            halfZ = 6;
            maxY = 78;
        } else if (level == 3) {
            halfX = 45; // city spans several khs
            halfZ = 26;
            maxY = 78;
        } else {
            halfX = 45;
            halfZ = 26;
            maxY = 84;
        }

        int boxMinX = Math.max(minX, stationX - halfX);
        int boxMaxX = Math.min(maxX, stationX + halfX);
        int boxMinZ = Math.max(minZ, cz - halfZ);
        int boxMaxZ = Math.min(maxZ, cz + halfZ);
        if (boxMinX > boxMaxX || boxMinZ > boxMaxZ) {
            return;
        }

        for (int wx = boxMinX; wx <= boxMaxX; wx++) {
            for (int wz = boxMinZ; wz <= boxMaxZ; wz++) {
                for (int wy = WorldGenMath.PLAIN_Y; wy <= maxY; wy++) {
                    BlockState st = switch (level) {
                        case 1 -> StationBuilder.hutAt(stationX, cz, wx, wy, wz);
                        case 2 -> StationBuilder.khAt(stationX, cz, s, wx, wy, wz);
                        case 3 -> StationBuilder.cityAt(stationX, cz, s, wx, wy, wz);
                        default -> StationBuilder.yetiYardAt(stationX, s, wx, wy, wz);
                    };
                    if (st != null) {
                        set(chunk, pos, wx, wy, wz, st);
                    }
                }
            }
        }
    }

    private static boolean overlaps(int a, int min, int max) {
        return a <= max && a + 15 >= min;
    }

    private void set(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int wx, int wy, int wz, BlockState state) {
        pos.set(wx, wy, wz);
        chunk.setBlockState(pos, state, false);
        int lx = wx & 15;
        int lz = wz & 15;
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).update(lx, wy, lz, state);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).update(lx, wy, lz, state);
    }

    /** Small indirection so StationBuilder/train code stays in its own classes. */
    private static final class TrainLayoutLen {
        static final int LEN = com.snowyrails.train.TrainLayout.LEN;
        static final int HEIGHT = com.snowyrails.train.TrainLayout.HEIGHT;
    }

    private static final class ModLamp {
        static BlockState lamp() {
            return com.snowyrails.registry.ModBlocks.LAMP_POST.get().defaultBlockState();
        }
    }

    // ------------------------------------------------------------ vanilla overrides

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk) {
        // all geometry comes from fillFromNoise
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structures, ChunkAccess chunk, GenerationStep.Carving carving) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public void applyBiomeDecoration(net.minecraft.world.level.WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        // everything is placed in fillFromNoise
    }

    @Override
    public void createStructures(net.minecraft.core.RegistryAccess registryAccess, ChunkGeneratorStructureState structureState,
                                 StructureManager structureManager, ChunkAccess chunk,
                                 net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager) {
        // no vanilla structures
    }

    @Override
    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(net.minecraft.core.Holder<Biome> biome,
                                                                      StructureManager structureManager,
                                                                      net.minecraft.world.entity.MobCategory category,
                                                                      BlockPos pos) {
        return WeightedRandomList.create();
    }

    @Override
    public int getGenDepth() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return WorldGenMath.PLAIN_Y;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor world, RandomState random) {
        if (WorldGenMath.onTrack(z)) {
            return WorldGenMath.RAIL_Y + 1;
        }
        return WorldGenMath.PLAIN_Y + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor world, RandomState random) {
        return new NoiseColumn(getMinY(), new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> text, RandomState random, BlockPos pos) {
    }

}
