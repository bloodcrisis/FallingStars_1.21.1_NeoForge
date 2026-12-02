package net.pantrymoth.fallingstarsredux.entity.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;
import net.pantrymoth.fallingstarsredux.entity.client.sound.StarFallSoundInstance;
import net.pantrymoth.fallingstarsredux.entity.client.sound.StarSoundInstance;
import net.pantrymoth.fallingstarsredux.item.ModItems;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Supplier;

public class StarEntity extends Entity {
    private static final int LOOP_INTERVAL_TICKS = 24;
    private static final int MAX_GROUND_TICKS = 600;
    private static final int TRAIL_SHRINK_TICKS = 3;

    private static final Map<Block, Supplier<? extends Block>> SAND_CONVERSION_MAP = Map.of(
            Blocks.SAND, ModBlocks.STARRY_SAND,
            Blocks.RED_SAND, ModBlocks.RED_STARRY_SAND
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
            if (this.tickCount == 1) {
                ClientSoundHelper.playStarFallSound(this);
            }

            if (this.tickCount % LOOP_INTERVAL_TICKS == 0) {
                ClientSoundHelper.playStarSound(this);
            }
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
                if (currentGroundTicks >= MAX_GROUND_TICKS) {
                    this.onTimerExpired();
                }
            }
        } else {
            this.prevGroundTicks = this.getGroundTicks();

            if (this.hasLanded() && !this.clientLandedHandled) {
                this.clientLandedHandled = true;
                ClientParticleHelper.spawnLandingBurst(this);
            }

            if (this.tickCount % LOOP_INTERVAL_TICKS == 0) {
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

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide() && this.isAlive()) {
            if (!player.getInventory().add(new ItemStack(ModItems.STAR_SHARD.get()))) {
                this.spawnAtLocation(new ItemStack(ModItems.STAR_SHARD.get()));
            }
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

        if (existingState.canBeReplaced()) {
            boolean isWater = existingState.getFluidState().is(Fluids.WATER);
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
                    Supplier<? extends Block> targetBlock = SAND_CONVERSION_MAP.get(currentState.getBlock());
                    if (targetBlock != null) {
                        this.level().setBlockAndUpdate(targetPos, targetBlock.get().defaultBlockState());
                        break;
                    }
                }
            }
        }
    }
    protected void onTimerExpired() {
        spawnAtLocation(new ItemStack(ModItems.STAR_DUST.get()));
        this.discard();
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