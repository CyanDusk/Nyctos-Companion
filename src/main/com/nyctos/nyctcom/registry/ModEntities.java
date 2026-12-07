package com.nyctos.nyctcom.registry;

import com.nyctos.nyctcom.NyctcomMod;
import com.nyctos.nyctcom.entity.AndroidEntity;
import com.nyctos.nyctcom.entity.PlasmaBoltEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, NyctcomMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<AndroidEntity>> ANDROID =
        ENTITY_TYPES.register("android", () -> EntityType.Builder
            .of(AndroidEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("android"));

    public static final DeferredHolder<EntityType<?>, EntityType<PlasmaBoltEntity>> PLASMA_BOLT =
        ENTITY_TYPES.register("plasma_bolt", () -> EntityType.Builder
            .<PlasmaBoltEntity>of(PlasmaBoltEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build("plasma_bolt"));
}
