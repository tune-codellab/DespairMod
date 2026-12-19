package com.despairmod;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems
{
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DespairMod.MODID);

    public static final RegistryObject<Item> DESPAIR_REMNANT =
            ITEMS.register("despair_remnant", () -> new DespairRemnantItem(new Item.Properties()));

    public static final RegistryObject<Item> HOPE_FRAGMENT =
            ITEMS.register("hope_fragment", () -> new HopeFragmentItem(new Item.Properties()));

    public static final RegistryObject<Item> HOPE_CLUSTER =
            ITEMS.register("hope_cluster", () -> new HopeClusterItem(new Item.Properties().stacksTo(64)));

    public static void register(IEventBus modEventBus)
    {
        ITEMS.register(modEventBus);
    }
}