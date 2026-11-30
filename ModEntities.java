package com.btrmod.registry;

import com.btrmod.BtrMod;
import com.btrmod.entity.BtrEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BtrMod.MODID);

    public static final RegistryObject<EntityType<BtrEntity>> BTR = ENTITY_TYPES.register("btr",
            () -> EntityType.Builder.of(BtrEntity::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.9F)
                    .clientTrackingRange(10)
                    .build("btr"));
}
