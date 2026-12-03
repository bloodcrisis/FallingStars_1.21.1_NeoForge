package net.pantrymoth.fallingstarsredux.entity.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pantrymoth.fallingstarsredux.Config;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;
import net.pantrymoth.fallingstarsredux.entity.client.sound.StarFallSoundInstance;
import net.pantrymoth.fallingstarsredux.entity.client.sound.StarSoundInstance;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;
import net.pantrymoth.fallingstarsredux.util.SandConversionRegistry;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class StarEntity extends Entity {
    private static final int SOUND_REPLAY_DELAY = 24;
    private static final int TRAIL_SHRINK_TICKS = 3;

    private static final ResourceKey<LootTable> STAR_CAUGHT_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("fallingstarsredux", "entities/star_caught")
    );
    private static final ResourceKey<LootTable> STAR_EXPIRED_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("fallingstarsredux", "entities/star_expired")
    );

    private static final Map<ResourceLocation, Supplier<? extends Block>> SAND_CONVERSION_MAP = Map.of(
            ResourceLocation.withDefaultNamespace("sand"), ModBlocks.STARRY_SAND,
            ResourceLocation.withDefaultNamespace("red_sand"), ModBlocks.RED_STARRY_SAND,
            ResourceLocation.fromNamespaceAndPath("biomesoplenty", "white_sand"), () -> ModBlocks.WHITE_STARRY_SAND.get(),
            ResourceLocation.fromNamespaceAndPath("biomesoplenty", "black_sand"), () -> ModBlocks.BLACK_STARRY_SAND.get(),
            ResourceLocation.fromNamespaceAndPath("biomesoplenty", "orange_sand"), () -> ModBlocks.ORANGE_STARRY_SAND.get()
    );


    private static final EntityDataAccessor<Boolean> DATA_HAS_LANDED = SynchedEntityData.defineId(StarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_GROUND_TICKS = SynchedEntityData.defineId(StarEntity.class, EntityDataSerializers.INT);

    private int prevGroundTicks = 0;
    private boolean clientLandedHandled = false;

    @Nullable
    private BlockPos placedLightPos = null;

    public StarEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    private static int getExpirationTime() {
        return Config.SPEC.isLoaded() ? Config.STAR_DECAY_TIME.get() : 600;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void tick() {
        super.tick();
        this.applyGravity();

        if (!this.level().isClientSide() && !this.hasLanded()) {
            this.breakIntersectingLeaves();
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement();
        double drag = this.onGround() ? 0.6 : 0.98;
        this.setDeltaMovement(motion.x * drag, motion.y * 0.98, motion.z * drag);

        if (!this.level().isClientSide()) {
            if (!this.hasLanded() && this.onGround()) {
                this.setHasLanded(true);
                this.onLanded();
            }

            if (this.hasLanded()) {
                int currentGroundTicks = this.getGroundTicks() + 1;
                this.setGroundTicks(currentGroundTicks);
                if (currentGroundTicks >= getExpirationTime()) {
                    this.onTimerExpired();
                }
            }
        } else {
            this.prevGroundTicks = this.getGroundTicks();

            if (!this.hasLanded()) {
                if (this.tickCount == 1) {
                    ClientSoundHelper.playStarFallSound(this);
                }

                if (this.tickCount % SOUND_REPLAY_DELAY == 0) {
                    ClientSoundHelper.playStarSound(this);
                }
            }

            if (this.hasLanded() && !this.clientLandedHandled) {
                this.clientLandedHandled = true;
                ClientParticleHelper.spawnLandingBurst(this);
            }

            if (this.tickCount % SOUND_REPLAY_DELAY == 0) {
                ClientSoundHelper.playStarSound(this);
            }

            this.level().addParticle(
                    ModParticles.STAR_PARTICLE.get(),
                    this.getX(),
                    this.getY() + 0.7,
                    this.getZ(),
                    0.08, 0.08, 0.08
            );
        }
    }


    private void breakIntersectingLeaves() {
        AABB sweepBox = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(0.05);

        for (BlockPos pos : BlockPos.betweenClosed(
                Mth.floor(sweepBox.minX), Mth.floor(sweepBox.minY), Mth.floor(sweepBox.minZ),
                Mth.floor(sweepBox.maxX), Mth.floor(sweepBox.maxY), Mth.floor(sweepBox.maxZ))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.is(BlockTags.LEAVES)) {
                this.level().destroyBlock(pos, false, this);
            }
        }
    }

    public boolean hasLanded() {
        return this.entityData.get(DATA_HAS_LANDED);
    }

    public void setHasLanded(boolean landed) {
        this.entityData.set(DATA_HAS_LANDED, landed);
    }

    public int getGroundTicks() {
        return this.entityData.get(DATA_GROUND_TICKS);
    }

    public void setGroundTicks(int ticks) {
        this.entityData.set(DATA_GROUND_TICKS, ticks);
    }

    public float getTrailScale(float partialTicks) {
        if (!this.hasLanded()) {
            return 1.0F;
        }
        float interpolatedTicks = Mth.lerp(partialTicks, (float) this.prevGroundTicks, (float) this.getGroundTicks());
        float progress = Mth.clamp(interpolatedTicks / (float) TRAIL_SHRINK_TICKS, 0.0F, 1.0F);
        return 1.0F - progress;
    }

    public float getExpirationScale(float partialTicks) {
        if (!this.hasLanded()) {
            return 1.0F;
        }
        int expirationTime = getExpirationTime();
        float interpolatedTicks = Mth.lerp(partialTicks, (float) this.prevGroundTicks, (float) this.getGroundTicks());
        float shrinkStart = expirationTime * 0.5F;
        if (interpolatedTicks <= shrinkStart) {
            return 1.0F;
        }
        float progress = Mth.clamp((interpolatedTicks - shrinkStart) / (expirationTime - shrinkStart), 0.0F, 1.0F);
        return Mth.lerp(progress, 1.0F, 0.1F);
    }

    private List<ItemStack> rollLoot(ServerLevel serverLevel, ResourceKey<LootTable> lootKey, @Nullable Player player) {
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(lootKey);
        LootParams.Builder builder = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, this.position())
                .withParameter(LootContextParams.THIS_ENTITY, player != null ? player : this);
        return lootTable.getRandomItems(builder.create(LootContextParamSets.GIFT));
    }

    @Override
    public void playerTouch(Player player) {
        if (this.level() instanceof ServerLevel serverLevel && this.isAlive()) {
            for (ItemStack stack : this.rollLoot(serverLevel, STAR_CAUGHT_LOOT, player)) {
                if (!player.getInventory().add(stack)) {
                    this.spawnAtLocation(stack);
                }
            }
            ExperienceOrb.award(serverLevel, this.position(), 3);
            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    ModSounds.STAR_PICKED_UP.get(),
                    SoundSource.AMBIENT,
                    3.0F,
                    1.0F
            );
            this.discard();
        }
    }

    protected void onTimerExpired() {
        if (this.level() instanceof ServerLevel serverLevel) {
            for (ItemStack stack : this.rollLoot(serverLevel, STAR_EXPIRED_LOOT, null)) {
                this.spawnAtLocation(stack);
            }
            ExperienceOrb.award(serverLevel, this.position(), 2);
            playSound(ModSounds.STAR_BREAK.get(), 1.0F, 1.0F);
        }
        this.discard();
    }

    protected void onLanded() {
        this.convertSurfaceSand();
        this.placeLandingLight();
        this.level().playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.DRAGON_FIREBALL_EXPLODE,
                SoundSource.AMBIENT,
                3.0F,
                1.0F
        );
    }

    private void placeLandingLight() {
        BlockPos targetPos = this.blockPosition();
        BlockState existingState = this.level().getBlockState(targetPos);

        if (existingState.canBeReplaced()) {boolean isWater = existingState.getFluidState().is(Fluids.WATER);
            BlockState lightState = Blocks.LIGHT.defaultBlockState()
                    .setValue(LightBlock.LEVEL, 15)
                    .setValue(LightBlock.WATERLOGGED, isWater);
            if (this.level().setBlockAndUpdate(targetPos, lightState)) {
                this.placedLightPos = targetPos.immutable();
            }
        }
    }
    private void removeLandingLight() {
        if (this.placedLightPos != null) {
            BlockState currentState = this.level().getBlockState(this.placedLightPos);
            if (currentState.is(Blocks.LIGHT)) {
                BlockState replacement = currentState.getValue(LightBlock.WATERLOGGED)
                        ? Blocks.WATER.defaultBlockState()
                        : Blocks.AIR.defaultBlockState();
                this.level().setBlockAndUpdate(this.placedLightPos, replacement);
            }
            this.placedLightPos = null;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy()) {
            this.removeLandingLight();
        }
        super.remove(reason);
    }

    private void convertSurfaceSand() {
        BlockPos centerPos = this.getBlockPosBelowThatAffectsMyMovement();
        if (this.level().getBlockState(centerPos).isAir()) {
            centerPos = this.blockPosition().below();
        }

        double radius = 2.5;
        double radiusSq = radius * radius;
        int searchRadius = Mth.ceil(radius);

        for (int dx = -searchRadius; dx <= searchRadius; dx++) {
            for (int dz = -searchRadius; dz <= searchRadius; dz++) {
                if ((dx * dx) + (dz * dz) > radiusSq) {
                    continue;
                }

                for (int dy = 1; dy >= -1; dy--) {
                    BlockPos targetPos = centerPos.offset(dx, dy, dz);
                    BlockPos abovePos = targetPos.above();

                    if (this.level().getBlockState(abovePos).isSolid()) {
                        continue;
                    }

                    BlockState currentState = this.level().getBlockState(targetPos);
                    BlockState convertedState = SandConversionRegistry.getConvertedState(currentState);
                    if (convertedState != null) {
                        this.level().setBlockAndUpdate(targetPos, convertedState);
                        break;
                    }
                }
            }
        }
    }



    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_HAS_LANDED, false);
        builder.define(DATA_GROUND_TICKS, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        this.setHasLanded(compound.getBoolean("HasLanded"));
        this.setGroundTicks(compound.getInt("GroundTicks"));
        this.prevGroundTicks = this.getGroundTicks();
        this.clientLandedHandled = this.hasLanded();
        if (compound.contains("PlacedLightPos")) {
            NbtUtils.readBlockPos(compound, "PlacedLightPos")
                    .ifPresent(pos -> this.placedLightPos = pos);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putBoolean("HasLanded", this.hasLanded());
        compound.putInt("GroundTicks", this.getGroundTicks());
        if (this.placedLightPos != null) {
            compound.put("PlacedLightPos", NbtUtils.writeBlockPos(this.placedLightPos));
        }
    }

    private static class ClientSoundHelper {
        private static void playStarSound(StarEntity entity) {
            Minecraft.getInstance().getSoundManager().play(
                    new StarSoundInstance(entity, ModSounds.STAR.get())
            );
        }
        private static void playStarFallSound(StarEntity entity) {
            Minecraft.getInstance().getSoundManager().play(
                    new StarFallSoundInstance(entity, ModSounds.STAR_FALL.get())
            );
        }
    }

    private static class ClientParticleHelper {
        private static void spawnLandingBurst(StarEntity entity) {
            Minecraft mc = Minecraft.getInstance();
            int particleCount = 50;
            for (int i = 0; i < particleCount; i++) {
                double angle = entity.random.nextDouble() * Math.PI * 2.0;
                double speed = 0.15 + entity.random.nextDouble() * 0.25;
                double vx = Math.cos(angle) * speed;
                double vy = 0.1 + entity.random.nextDouble() * 0.25;
                double vz = Math.sin(angle) * speed;
                Particle particle = mc.particleEngine.createParticle(
                        ModParticles.STAR_PARTICLE.get(),
                        entity.getX(),
                        entity.getY() + 0.5,
                        entity.getZ(),
                        vx, vy, vz
                );
                if (particle != null) {
                    particle.scale(1.0F);
                }
            }
        }
    }

    public int getIcon() {
        return 0;
    }
}