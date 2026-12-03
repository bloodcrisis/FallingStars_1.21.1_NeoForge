package net.pantrymoth.fallingstarsredux.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;

public class ModTags {
    public static void register(IEventBus modEventBus) {
        
    }

    public static class Items {
        public static final TagKey<Item> STARSTONE_FUEL = TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("fallingstarsredux", "starstone_fuel")
        );
    }
}
