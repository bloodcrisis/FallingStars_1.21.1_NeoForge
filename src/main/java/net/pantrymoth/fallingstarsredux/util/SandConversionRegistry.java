package net.pantrymoth.fallingstarsredux.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Supplier;

public class SandConversionRegistry {
    public static final Map<ResourceLocation, Supplier<? extends Block>> SAND_CONVERSION_MAP = Map.of(
            ResourceLocation.withDefaultNamespace("sand"), ModBlocks.STARRY_SAND,
            ResourceLocation.withDefaultNamespace("red_sand"), ModBlocks.RED_STARRY_SAND,
            ResourceLocation.fromNamespaceAndPath("biomesoplenty", "white_sand"), () -> ModBlocks.WHITE_STARRY_SAND.get(),
            ResourceLocation.fromNamespaceAndPath("biomesoplenty", "black_sand"), () -> ModBlocks.BLACK_STARRY_SAND.get(),
            ResourceLocation.fromNamespaceAndPath("biomesoplenty", "orange_sand"), () -> ModBlocks.ORANGE_STARRY_SAND.get()
    );

    @Nullable
    public static BlockState getConvertedState(BlockState currentState) {
        ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(currentState.getBlock());
        Supplier<? extends Block> targetBlock = SAND_CONVERSION_MAP.get(blockKey);
        return targetBlock != null ? targetBlock.get().defaultBlockState() : null;
    }
}
