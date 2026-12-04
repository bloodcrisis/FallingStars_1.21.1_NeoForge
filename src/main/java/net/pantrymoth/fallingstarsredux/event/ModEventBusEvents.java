package net.pantrymoth.fallingstarsredux.event;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;

@EventBusSubscriber(modid = FallingStarsRedux.MOD_ID, value = Dist.CLIENT)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterRenderers event) {
    }
}
