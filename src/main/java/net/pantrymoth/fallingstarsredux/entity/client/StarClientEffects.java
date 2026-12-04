package net.pantrymoth.fallingstarsredux.entity.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.entity.client.sound.StarFallSoundInstance;
import net.pantrymoth.fallingstarsredux.entity.client.sound.StarSoundInstance;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;
import net.pantrymoth.fallingstarsredux.particle.ModParticles;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;

public final class StarClientEffects {
    private static final int SOUND_REPLAY_DELAY = 24;

    private StarClientEffects() {
    }

    public static void tickClient(StarEntity entity, boolean justLanded) {
        ClientOnly.tickClient(entity, justLanded);
    }

    @OnlyIn(Dist.CLIENT)
    private static final class ClientOnly {
        private static void tickClient(StarEntity entity, boolean justLanded) {
            if (!entity.hasLanded()) {
                if (entity.tickCount == 1) {
                    playStarFallSound(entity);
                }

                if (entity.tickCount % SOUND_REPLAY_DELAY == 0) {
                    playStarSound(entity);
                }
            }

            if (justLanded) {
                spawnLandingBurst(entity);
            }

            if (entity.tickCount % SOUND_REPLAY_DELAY == 0) {
                playStarSound(entity);
            }
        }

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

        private static void spawnLandingBurst(StarEntity entity) {
            Minecraft mc = Minecraft.getInstance();
            int particleCount = 50;
            for (int i = 0; i < particleCount; i++) {
                double angle = entity.getRandom().nextDouble() * Math.PI * 2.0;
                double speed = 0.15 + entity.getRandom().nextDouble() * 0.25;
                double vx = Math.cos(angle) * speed;
                double vy = 0.1 + entity.getRandom().nextDouble() * 0.25;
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
}
