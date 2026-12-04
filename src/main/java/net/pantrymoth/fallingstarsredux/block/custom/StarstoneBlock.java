package net.pantrymoth.fallingstarsredux.block.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.loading.FMLEnvironment;
import net.pantrymoth.fallingstarsredux.Config;
import net.pantrymoth.fallingstarsredux.damage.ModDamageTypes;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;
import net.pantrymoth.fallingstarsredux.util.ModTags;

import java.util.Collections;
import java.util.List;

public class StarstoneBlock extends Block {
    public static final int HARD_MAX_CHARGES = 600;
    private static final int MIN_LIGHT_LEVEL = 0;
    private static final int MAX_LIGHT_LEVEL = 15;

    private static final int TICK_INTERVAL = 20;
    private static final int DAMAGE_RADIUS = 15;
    private static final int MAX_TARGETS = 3;

    public static final IntegerProperty CHARGES = IntegerProperty.create("charges", 0, HARD_MAX_CHARGES);

    public StarstoneBlock(Properties properties) {
        super(properties.lightLevel(StarstoneBlock::getLightLevelForState));
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGES, 300));
    }

    public static int getConfiguredMaxCharges() {
        return Config.SPEC.isLoaded() ? Config.STARSTONE_MAX_CHARGES.get() : 300;
    }

    public static boolean areChargesDisabled() {
        return getConfiguredMaxCharges() <= 0;
    }

    private static int getLightLevelForState(BlockState state) {
        if (areChargesDisabled()) {
            return MAX_LIGHT_LEVEL;
        }

        int maxCharges = Math.max(1, getConfiguredMaxCharges());
        int charges = Math.min(state.getValue(CHARGES), maxCharges);

        if (charges <= 0) {
            return MIN_LIGHT_LEVEL;
        }

        float dimThreshold = maxCharges * 0.20F;
        if (charges > dimThreshold) {
            return MAX_LIGHT_LEVEL;
        }

        float ratio = charges / dimThreshold;
        return Mth.clamp(
                Math.round(MIN_LIGHT_LEVEL + ratio * (MAX_LIGHT_LEVEL - MIN_LIGHT_LEVEL)),
                MIN_LIGHT_LEVEL,
                MAX_LIGHT_LEVEL
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGES);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !state.is(oldState.getBlock())) {
            int max = getConfiguredMaxCharges();
            int targetCharges = areChargesDisabled() ? HARD_MAX_CHARGES : Math.min(state.getValue(CHARGES), max);
            BlockState updatedState = state.setValue(CHARGES, targetCharges);

            if (updatedState != state) {
                level.setBlock(pos, updatedState, Block.UPDATE_ALL);
            }

            if (areChargesDisabled() || targetCharges > 0) {
                level.scheduleTick(pos, this, TICK_INTERVAL);
            }
        }
    }

    public void syncBlockWithConfig(ServerLevel level, BlockPos pos, BlockState state) {
        int currentCharges = state.getValue(CHARGES);
        int maxCharges = getConfiguredMaxCharges();

        if (areChargesDisabled()) {
            if (currentCharges != HARD_MAX_CHARGES) {
                BlockState fullState = state.setValue(CHARGES, HARD_MAX_CHARGES);
                level.setBlock(pos, fullState, Block.UPDATE_ALL);
                level.sendBlockUpdated(pos, state, fullState, Block.UPDATE_ALL);
            }
            level.getChunkSource().getLightEngine().checkBlock(pos);

            if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
                level.scheduleTick(pos, this, TICK_INTERVAL);
            }
        } else {
            if (currentCharges > maxCharges) {
                BlockState clampedState = state.setValue(CHARGES, maxCharges);
                level.setBlock(pos, clampedState, Block.UPDATE_ALL);
                level.sendBlockUpdated(pos, state, clampedState, Block.UPDATE_ALL);
                currentCharges = maxCharges;
            }
            level.getChunkSource().getLightEngine().checkBlock(pos);

            if (currentCharges > 0 && !level.getBlockTicks().hasScheduledTick(pos, this)) {
                level.scheduleTick(pos, this, TICK_INTERVAL);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        boolean shiftDown = FMLEnvironment.dist.isClient() && Screen.hasShiftDown();
        if (shiftDown) {
            tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.starstone").withStyle(ChatFormatting.GRAY));
            if (!areChargesDisabled()) {
                tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.starstone.recharge").withStyle(ChatFormatting.GRAY));
            }
        } else {
            tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.hold_shift").withStyle(ChatFormatting.GOLD));
        }

        if (areChargesDisabled()) {
            return;
        }

        int max = getConfiguredMaxCharges();
        BlockItemStateProperties stateProperties = stack.get(DataComponents.BLOCK_STATE);
        Integer storedCharges = stateProperties != null ? stateProperties.get(CHARGES) : null;
        int current = storedCharges != null ? Math.min(storedCharges, max) : max;

        tooltipComponents.add(
                Component.literal(current + "/" + max + " charges")
                        .withStyle(ChatFormatting.GRAY)
        );
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ModTags.Items.STARSTONE_FUEL)) {
            if (areChargesDisabled()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            int maxCharges = getConfiguredMaxCharges();
            int currentCharges = state.getValue(CHARGES);

            if (currentCharges >= maxCharges) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(CHARGES, maxCharges), Block.UPDATE_ALL);

                if (currentCharges == 0) {
                    level.scheduleTick(pos, this, TICK_INTERVAL);
                }

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean infinite = areChargesDisabled();
        int maxCharges = getConfiguredMaxCharges();
        int currentCharges = state.getValue(CHARGES);

        if (infinite) {
            if (currentCharges != HARD_MAX_CHARGES) {
                state = state.setValue(CHARGES, HARD_MAX_CHARGES);
                level.setBlock(pos, state, Block.UPDATE_ALL);
                level.getChunkSource().getLightEngine().checkBlock(pos);
            }
        } else if (currentCharges > maxCharges) {
            currentCharges = maxCharges;
            state = state.setValue(CHARGES, currentCharges);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            level.getChunkSource().getLightEngine().checkBlock(pos);
        }

        if (!infinite && currentCharges <= 0) {
            return;
        }

        AABB searchBox = new AABB(pos).inflate(DAMAGE_RADIUS);
        List<LivingEntity> hostiles = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity instanceof Enemy && entity.isAlive()
        );

        if (!hostiles.isEmpty()) {
            Collections.shuffle(hostiles);

            DamageSource radiantDamage = new DamageSource(
                    level.registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(ModDamageTypes.STARLIGHT)
            );

            float damageAmount = Config.SPEC.isLoaded() ? Config.STARSTONE_DAMAGE.get().floatValue() : 7.0F;
            int targetsToHit = infinite
                    ? Math.min(MAX_TARGETS, hostiles.size())
                    : Math.min(Math.min(MAX_TARGETS, hostiles.size()), currentCharges);

            int chargesUsed = 0;

            for (int i = 0; i < targetsToHit; i++) {
                LivingEntity mob = hostiles.get(i);
                if (mob.hurt(radiantDamage, damageAmount)) {
                    spawnHitBurst(level, mob);
                    playHitSounds(level, mob);
                    chargesUsed++;
                }
            }

            if (!infinite && chargesUsed > 0) {
                currentCharges = Math.max(0, currentCharges - chargesUsed);
                level.setBlock(pos, state.setValue(CHARGES, currentCharges), Block.UPDATE_ALL);
            }
        }

        if (infinite || currentCharges > 0) {
            level.scheduleTick(pos, this, TICK_INTERVAL);
        }
    }

    private static void playHitSounds(ServerLevel level, LivingEntity entity) {
        float sharedPitch = 0.85F + level.random.nextFloat() * 0.30F;
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.STARLIGHT.get(), SoundSource.BLOCKS, 1.0F, sharedPitch);
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.STAR_DAMAGE.get(), SoundSource.BLOCKS, 0.45F, sharedPitch);
    }

    private static void spawnHitBurst(ServerLevel level, LivingEntity entity) {
        RandomSource random = entity.getRandom();
        for (int i = 0; i < 10; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double speed = 0.15 + random.nextDouble() * 0.25;
            level.sendParticles(
                    ModParticles.STAR_PARTICLE.get(),
                    entity.getX(), entity.getY() + 0.5, entity.getZ(),
                    0,
                    Math.cos(angle) * speed, 0.1 + random.nextDouble() * 0.25, Math.sin(angle) * speed,
                    1.0
            );
        }
    }
}
