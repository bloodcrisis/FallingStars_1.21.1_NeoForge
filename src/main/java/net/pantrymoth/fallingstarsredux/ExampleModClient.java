/*
package net.pantrymoth.fallingstarsredux;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.pantrymoth.fallingstarsredux.entity.ModEntities;
import net.pantrymoth.fallingstarsredux.entity.client.StarRenderer;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.particle.StarParticles;

@Mod(value = FallingStarsRedux.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = FallingStarsRedux.MOD_ID, value = Dist.CLIENT)
public class ExampleModClient {
    public ExampleModClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        FallingStarsRedux.LOGGER.info("HELLO FROM CLIENT SETUP");
        FallingStarsRedux.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        EntityRenderers.register(ModEntities.STAR.get(), StarRenderer::new);
    }

    @SubscribeEvent
    static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.STAR_PARTICLE.get(), StarParticles.Provider::new);
    }
}
*/
