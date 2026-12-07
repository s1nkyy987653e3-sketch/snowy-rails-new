package com.snowyrails.registry;

import com.snowyrails.SnowyRailsMod;
import com.snowyrails.entity.BanditEntity;
import com.snowyrails.entity.BlackCatEntity;
import com.snowyrails.entity.BoulderEntity;
import com.snowyrails.entity.SurvivorEntity;
import com.snowyrails.entity.YetiEntity;
import com.snowyrails.train.TrainContraptionEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {

    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SnowyRailsMod.MODID);

    public static final RegistryObject<EntityType<TrainContraptionEntity>> TRAIN =
            ENTITY_TYPES.register("train", () -> EntityType.Builder.<TrainContraptionEntity>of(
                    (type, level) -> new TrainContraptionEntity(type, level), MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .fireImmune()
                    .build("train"));

    public static final RegistryObject<EntityType<BlackCatEntity>> BLACK_CAT =
            ENTITY_TYPES.register("black_cat", () -> EntityType.Builder.of(BlackCatEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 0.7F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("black_cat"));

    public static final RegistryObject<EntityType<BanditEntity>> BANDIT =
            ENTITY_TYPES.register("bandit", () -> EntityType.Builder.of(BanditEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("bandit"));

    public static final RegistryObject<EntityType<YetiEntity>> YETI =
            ENTITY_TYPES.register("yeti", () -> EntityType.Builder.of(YetiEntity::new, MobCategory.MONSTER)
                    .sized(2.4F, 3.6F)
                    .clientTrackingRange(12)
                    .updateInterval(3)
                    .fireImmune()
                    .build("yeti"));

    public static final RegistryObject<EntityType<SurvivorEntity>> SURVIVOR =
            ENTITY_TYPES.register("survivor", () -> EntityType.Builder.of(SurvivorEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("survivor"));

    public static final RegistryObject<EntityType<BoulderEntity>> BOULDER =
            ENTITY_TYPES.register("boulder", () -> EntityType.Builder.of(BoulderEntity::new, MobCategory.MISC)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build("boulder"));
}
