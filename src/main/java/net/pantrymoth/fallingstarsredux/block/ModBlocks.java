package net.pantrymoth.fallingstarsredux.block;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.block.custom.StarGlassBlock;
import net.pantrymoth.fallingstarsredux.block.custom.StarrySandBlock;
import net.pantrymoth.fallingstarsredux.block.custom.StarstoneBlock;
import net.pantrymoth.fallingstarsredux.item.ModItems;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(FallingStarsRedux.MOD_ID);

    public static final DeferredBlock<Block> STARSTONE = register("starstone",
            () -> new StarstoneBlock(BlockBehaviour.Properties.of()
                    .strength(4f)
                    .lightLevel(p_50872_ -> 15)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));
    public static final DeferredBlock<Block> STAR_GLASS = register("star_glass",
            () -> new StarGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .strength(4f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> STARRY_SAND = register("starry_sand",
            () -> new StarrySandBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .lightLevel(state -> 4)
                    .sound(SoundType.SAND)));
    public static final DeferredBlock<Block> RED_STARRY_SAND = register("red_starry_sand",
            () -> new StarrySandBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .lightLevel(state -> 4)
                    .sound(SoundType.SAND)));
    public static final DeferredBlock<Block> WHITE_STARRY_SAND = ModList.get().isLoaded("biomesoplenty")
            ? register("white_starry_sand",
            () -> new StarrySandBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .lightLevel(state -> 4)
                    .sound(SoundType.SAND)))
            : null;
    public static final DeferredBlock<Block> BLACK_STARRY_SAND = ModList.get().isLoaded("biomesoplenty")
            ? register("black_starry_sand",
            () -> new StarrySandBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .lightLevel(state -> 4)
                    .sound(SoundType.SAND)))
            : null;
    public static final DeferredBlock<Block> ORANGE_STARRY_SAND = ModList.get().isLoaded("biomesoplenty")
            ? register("orange_starry_sand",
            () -> new StarrySandBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .lightLevel(state -> 4)
                    .sound(SoundType.SAND)))
            : null;

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, Supplier<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
