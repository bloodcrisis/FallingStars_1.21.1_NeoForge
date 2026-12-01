package net.pantrymoth.fallingstarsredux.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.item.custom.StarShardItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FallingStarsRedux.MOD_ID);

    public static final DeferredItem<Item> STAR_SHARD = ITEMS.register("star_shard",
            () -> new StarShardItem(new Item.Properties()));

    public static final DeferredItem<Item> INFUSED_STAR_SHARD = ITEMS.register("infused_star_shard",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    public static final DeferredItem<Item> STAR_DUST = ITEMS.register("star_dust",
            () -> new Item(new Item.Properties()));



    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
