package net.pantrymoth.fallingstarsredux.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.pantrymoth.fallingstarsredux.damage.ModDamageTypes;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;

import java.util.Collections;
import java.util.List;

public class StarstoneBlock extends Block {
    private static final int TICK_INTERVAL = 20; // 20 ticks = 1 second
    private static final float DAMAGE_PER_SECOND = 8.0F;
    private static final int LIGHT_RADIUS = 15;
    private static final int MAX_TARGETS = 3;

    public StarstoneBlock(Properties properties) {
        super(properties.lightLevel(state -> 15));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !state.is(oldState.getBlock())) {
            level.scheduleTick(pos, this, TICK_INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Reschedule the next 1-second pulse
        level.scheduleTick(pos, this, TICK_INTERVAL);

        // Single 31x31x31 box (15 blocks in every direction from the block)
        AABB searchBox = new AABB(pos).inflate(LIGHT_RADIUS);
        List<LivingEntity> hostiles = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity instanceof Enemy && entity.isAlive()
        );

        if (hostiles.isEmpty()) return;

        // Randomly shuffle the target list each check so different mobs are chosen
        Collections.shuffle(hostiles);

        DamageSource radiantDamage = new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ModDamageTypes.STARLIGHT)
        );

        int targetsToHit = Math.min(MAX_TARGETS, hostiles.size());
        for (int i = 0; i < targetsToHit; i++) {
            LivingEntity mob = hostiles.get(i);
            if (mob.hurt(radiantDamage, DAMAGE_PER_SECOND)) {
                spawnHitBurst(level, mob);
                playHitSounds(level, mob);
            }
        }
    }

    private static void playHitSounds(ServerLevel level, LivingEntity entity) {
        float sharedPitch = 0.85F + level.random.nextFloat() * 0.30F;

        level.playSound(
                null,
                entity.getX(), entity.getY(), entity.getZ(),
                ModSounds.STARLIGHT.get(),
                SoundSource.BLOCKS,
                1.0F,
                sharedPitch
        );

        level.playSound(
                null,
                entity.getX(), entity.getY(), entity.getZ(),
                ModSounds.STAR_DAMAGE.get(),
                SoundSource.BLOCKS,
                0.45F,
                sharedPitch
        );
    }

    private static void spawnHitBurst(ServerLevel level, LivingEntity entity) {
        RandomSource random = entity.getRandom();
        int particleCount = 10;

        for (int i = 0; i < particleCount; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double speed = 0.15 + random.nextDouble() * 0.25;
            double vx = Math.cos(angle) * speed;
            double vy = 0.1 + random.nextDouble() * 0.25;
            double vz = Math.sin(angle) * speed;

            level.sendParticles(
                    ModParticles.STAR_PARTICLE.get(),
                    entity.getX(),
                    entity.getY() + 0.5,
                    entity.getZ(),
                    0,
                    vx, vy, vz,
                    1.0
            );
        }
    }
}
