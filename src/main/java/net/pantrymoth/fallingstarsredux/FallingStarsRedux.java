package net.pantrymoth.fallingstarsredux;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;
import net.pantrymoth.fallingstarsredux.block.entity.ModBlockEntities;
import net.pantrymoth.fallingstarsredux.entity.ModEntities;
import net.pantrymoth.fallingstarsredux.event.StarSpawner;
import net.pantrymoth.fallingstarsredux.item.ModCreativeModeTabs;
import net.pantrymoth.fallingstarsredux.item.ModItems;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;
import net.pantrymoth.fallingstarsredux.util.ModTags;
import org.slf4j.Logger;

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
        event.enqueueWork(() -> {
            StarSpawner.STAR_SPAWN_CHANCE = GameRules.register(
                    "starSpawnChance",
                    GameRules.Category.SPAWNING,
                    GameRules.IntegerValue.create(10)
            );
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.STARSTONE);
            event.accept(ModBlocks.STAR_GLASS);
            event.accept(ModBlocks.STARRY_SAND);
            event.accept(ModBlocks.RED_STARRY_SAND);
            if (ModList.get().isLoaded("biomesoplenty")) {
                event.accept(ModBlocks.WHITE_STARRY_SAND);
                event.accept(ModBlocks.BLACK_STARRY_SAND);
                event.accept(ModBlocks.ORANGE_STARRY_SAND);
            }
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
}
