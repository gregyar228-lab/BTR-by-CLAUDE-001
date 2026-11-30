package com.btrmod.registry;

import com.btrmod.BtrMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BtrMod.MODID);

    // Spawn egg colors: olive green + dark gray
    public static final RegistryObject<Item> BTR_SPAWN_EGG = ITEMS.register("btr_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BTR, 0x5B6B3A, 0x2B2B2B, new Item.Properties()));
}
