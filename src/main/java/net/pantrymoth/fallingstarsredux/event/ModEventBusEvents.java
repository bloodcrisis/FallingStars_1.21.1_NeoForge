package net.pantrymoth.fallingstarsredux.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.client.StarModel;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;

@EventBusSubscriber(modid = FallingStarsRedux.MOD_ID)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterRenderers event) {
    }
}