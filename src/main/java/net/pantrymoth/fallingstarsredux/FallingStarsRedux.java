package net.pantrymoth.fallingstarsredux;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;
import net.pantrymoth.fallingstarsredux.block.entity.ModBlockEntities;
import net.pantrymoth.fallingstarsredux.entity.ModEntities;
import net.pantrymoth.fallingstarsredux.entity.client.StarRenderer;
import net.pantrymoth.fallingstarsredux.item.ModCreativeModeTabs;
import net.pantrymoth.fallingstarsredux.item.ModItems;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.particle.StarParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;
import net.pantrymoth.fallingstarsredux.util.ModTags;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(FallingStarsRedux.MOD_ID)
public class FallingStarsRedux {
    public static final String MOD_ID = "fallingstarsredux";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FallingStarsRedux(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);


        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTabs.register(modEventBus);

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);

        ModSounds.register(modEventBus);

        ModEntities.register(modEventBus);
        ModParticles.register(modEventBus);
        ModTags.register(modEventBus);
        ModBlockEntities.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS){
            event.accept(ModItems.STAR_SHARD);
        }
        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS){
            event.accept(ModItems.STAR_DUST);
        }
        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS){
            event.accept(ModItems.INFUSED_STAR_SHARD);
        }

        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.STARSTONE);
            event.accept(ModBlocks.STAR_GLASS);
            event.accept(ModBlocks.STARRY_SAND);
            event.accept(ModBlocks.RED_STARRY_SAND);
            if (ModBlocks.WHITE_STARRY_SAND != null) {
                event.accept(ModBlocks.WHITE_STARRY_SAND);
                event.accept(ModBlocks.BLACK_STARRY_SAND);
                event.accept(ModBlocks.ORANGE_STARRY_SAND);
            }
        }


    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            EntityRenderers.register(ModEntities.STAR.get(), StarRenderer :: new);
        }

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.STAR_PARTICLE.get(), StarParticles.Provider :: new);
        }
    }
}
