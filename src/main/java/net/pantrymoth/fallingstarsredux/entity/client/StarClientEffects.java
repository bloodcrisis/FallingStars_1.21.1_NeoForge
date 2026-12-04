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

@OnlyIn(Dist.CLIENT)
public final class StarClientEffects {
    private StarClientEffects() {
    }

    public static void playStarSound(StarEntity entity) {
        Minecraft.getInstance().getSoundManager().play(
                new StarSoundInstance(entity, ModSounds.STAR.get())
        );
    }

    public static void playStarFallSound(StarEntity entity) {
        Minecraft.getInstance().getSoundManager().play(
                new StarFallSoundInstance(entity, ModSounds.STAR_FALL.get())
        );
    }

    public static void spawnLandingBurst(StarEntity entity) {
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
