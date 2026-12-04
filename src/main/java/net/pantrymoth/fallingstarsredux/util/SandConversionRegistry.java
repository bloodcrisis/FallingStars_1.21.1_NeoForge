package net.pantrymoth.fallingstarsredux.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class SandConversionRegistry {
    public static final Map<ResourceLocation, Supplier<? extends Block>> SAND_CONVERSION_MAP = buildMap();

    private static Map<ResourceLocation, Supplier<? extends Block>> buildMap() {
        Map<ResourceLocation, Supplier<? extends Block>> map = new HashMap<>();
        map.put(ResourceLocation.withDefaultNamespace("sand"), ModBlocks.STARRY_SAND);
        map.put(ResourceLocation.withDefaultNamespace("red_sand"), ModBlocks.RED_STARRY_SAND);

        if (ModBlocks.WHITE_STARRY_SAND != null) {
            map.put(ResourceLocation.fromNamespaceAndPath("biomesoplenty", "white_sand"), ModBlocks.WHITE_STARRY_SAND);
        }
        if (ModBlocks.BLACK_STARRY_SAND != null) {
            map.put(ResourceLocation.fromNamespaceAndPath("biomesoplenty", "black_sand"), ModBlocks.BLACK_STARRY_SAND);
        }
        if (ModBlocks.ORANGE_STARRY_SAND != null) {
            map.put(ResourceLocation.fromNamespaceAndPath("biomesoplenty", "orange_sand"), ModBlocks.ORANGE_STARRY_SAND);
        }
        return Map.copyOf(map);
    }

    @Nullable
    public static BlockState getConvertedState(BlockState currentState) {
        ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(currentState.getBlock());
        Supplier<? extends Block> targetBlock = SAND_CONVERSION_MAP.get(blockKey);
        if (targetBlock == null) {
            return null;
        }
        Block resolved = targetBlock.get();
        return resolved != null ? resolved.defaultBlockState() : null;
    }
}
