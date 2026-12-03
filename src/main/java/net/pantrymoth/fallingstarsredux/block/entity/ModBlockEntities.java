package net.pantrymoth.fallingstarsredux.block.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;
import net.pantrymoth.fallingstarsredux.entity.custom.StarGlassBeamEntity;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FallingStarsRedux.MOD_ID);

    public static final Supplier<BlockEntityType<StarGlassBeamEntity>> STAR_GLASS_BEAM =
            BLOCK_ENTITIES.register("star_glass_beam", () ->
                    BlockEntityType.Builder.of(StarGlassBeamEntity::new, ModBlocks.STAR_GLASS.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
