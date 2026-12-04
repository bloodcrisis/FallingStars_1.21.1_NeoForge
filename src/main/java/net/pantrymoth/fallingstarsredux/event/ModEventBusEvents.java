package net.pantrymoth.fallingstarsredux.event;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.ModEntities;
import net.pantrymoth.fallingstarsredux.entity.client.StarRenderer;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.particle.StarParticles;

@EventBusSubscriber(modid = FallingStarsRedux.MOD_ID, value = Dist.CLIENT)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STAR.get(), StarRenderer::new);
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.STAR_PARTICLE.get(), StarParticles.Provider::new);
    }
}
