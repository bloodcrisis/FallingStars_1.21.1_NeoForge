package net.pantrymoth.fallingstarsredux.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FallingStarsRedux.MOD_ID);

    public static final Supplier<CreativeModeTab> FALLING_STARS_ITEMS_TAB = CREATIVE_MODE_TAB.register("falling_stars_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.STAR_SHARD.get()))
                    .title(Component.translatable("creativetab.fallingstarsredux.falling_stars_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.STAR_SHARD);
                        output.accept(ModItems.STAR_DUST);
                        output.accept(ModItems.INFUSED_STAR_SHARD);
                    }).build());

    public static final Supplier<CreativeModeTab> FALLING_STARS_BLOCK_TAB = CREATIVE_MODE_TAB.register("falling_stars_blockss_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.STARSTONE.get()))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "falling_stars_items_tab"))
                    .title(Component.translatable("creativetab.fallingstarsredux.falling_stars_blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.STARRY_SAND);
                        output.accept(ModBlocks.RED_STARRY_SAND);
                        output.accept(ModBlocks.STARSTONE);
                        output.accept(ModBlocks.STAR_GLASS);
                        output.accept(ModBlocks.BLACK_STARRY_SAND);
                        output.accept(ModBlocks.WHITE_STARRY_SAND);
                        output.accept(ModBlocks.ORANGE_STARRY_SAND);
                    }).build());


    public static void register(IEventBus bus) {
        CREATIVE_MODE_TAB.register(bus);
    }

}
