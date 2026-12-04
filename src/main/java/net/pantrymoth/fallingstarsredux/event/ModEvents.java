package net.pantrymoth.fallingstarsredux.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.pantrymoth.fallingstarsredux.Config;
import net.pantrymoth.fallingstarsredux.block.custom.StarstoneBlock;
import net.pantrymoth.fallingstarsredux.damage.ModDamageTypes;
import net.pantrymoth.fallingstarsredux.item.ModItems;
import net.pantrymoth.fallingstarsredux.util.SandConversionRegistry;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@EventBusSubscriber(modid = "fallingstarsredux")
public class ModEvents {

    private record PendingChunk(ResourceKey<Level> dimension, ChunkPos pos) {}
    private static final Queue<PendingChunk> PENDING_CHUNKS = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (event.getChunk() instanceof LevelChunk chunk) {
            if (!Config.SPEC.isLoaded()) {
                PENDING_CHUNKS.add(new PendingChunk(serverLevel.dimension(), chunk.getPos()));
                return;
            }
            syncChunkStarstones(serverLevel, chunk);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.STAR_DUST.get())) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState currentState = level.getBlockState(pos);
        BlockState convertedState = SandConversionRegistry.getConvertedState(currentState);

        if (convertedState != null) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, convertedState);
                level.playSound(
                        null,
                        pos,
                        SoundEvents.SAND_BREAK,
                        SoundSource.BLOCKS,
                        1.0F,
                        1.0F
                );
                level.playSound(
                        null,
                        pos,
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.BLOCKS,
                        1.0F,
                        1.2F
                );

                if (!event.getEntity().getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        PendingChunk pending;
        while ((pending = PENDING_CHUNKS.poll()) != null) {
            ServerLevel level = server.getLevel(pending.dimension());
            if (level != null && level.hasChunk(pending.pos().x, pending.pos().z)) {
                LevelChunk chunk = level.getChunk(pending.pos().x, pending.pos().z);
                syncChunkStarstones(level, chunk);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING_CHUNKS.clear();
    }

    private static void syncChunkStarstones(ServerLevel level, LevelChunk chunk) {
        chunk.findBlocks(
                state -> state.getBlock() instanceof StarstoneBlock,
                (pos, state) -> {
                    if (state.getBlock() instanceof StarstoneBlock starstone) {
                        starstone.syncBlockWithConfig(level, pos.immutable(), state);
                    }
                }
        );
    }

    @SubscribeEvent
    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        if (Config.SPEC.isLoaded() && !Config.STARSTONE_DROP_EXP.get()) {
            var lastDamage = event.getEntity().getLastDamageSource();
            if (lastDamage != null && lastDamage.is(ModDamageTypes.STARLIGHT)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (Config.SPEC.isLoaded() && !Config.STARSTONE_DROP_LOOT.get()) {
            if (event.getSource().is(ModDamageTypes.STARLIGHT)) {
                event.setCanceled(true);
            }
        }
    }
}
