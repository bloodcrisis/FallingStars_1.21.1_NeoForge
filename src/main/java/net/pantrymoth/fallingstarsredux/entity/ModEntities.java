package net.pantrymoth.fallingstarsredux.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;

import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, FallingStarsRedux.MOD_ID);

    public static final Supplier<EntityType<StarEntity>> STAR =
            ENTITY_TYPES.register("star", () -> EntityType.Builder.of(StarEntity::new, MobCategory.AMBIENT)
                    .sized(1, 1)
                    .clientTrackingRange(32)
                    .updateInterval(1)
                    .build("star"));

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
