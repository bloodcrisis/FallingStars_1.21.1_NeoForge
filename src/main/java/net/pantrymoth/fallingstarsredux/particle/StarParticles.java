package net.pantrymoth.fallingstarsredux.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class StarParticles extends TextureSheetParticle {
    private static final float FADE_IN_TICKS = 10.0F;
    private final float initialSize;

    protected StarParticles(ClientLevel level, double x, double y, double z, SpriteSet spriteSet,
                            double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);

        //this.friction = 0.0F;

        this.lifetime = 14;
        this.setSpriteFromAge(spriteSet);

        this.quadSize *= .5F;
        this.initialSize = this.quadSize;

        this.gravity = 0.2f;

        this.rCol = 1.0F;
        this.gCol = 0.8F;
        this.bCol = 0.5F;
        this.alpha = 0.0F; // Start completely transparent
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        float exactAge = (float) this.age + partialTick;
        this.alpha = Mth.clamp(exactAge / FADE_IN_TICKS, 0.0F, 1.0F);
        super.render(buffer, camera, partialTick);
    }

    @Override
    public float getQuadSize(float partialTick) {
        float exactAge = (float) this.age + partialTick;
        float progress = Mth.clamp(exactAge / (float) this.lifetime, 0.0F, 1.0F);
        return this.initialSize * (1.0F - progress);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT; // 15 block light + 15 sky light (0x00F000F0)
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public @Nullable Particle createParticle(SimpleParticleType simpleParticleType, ClientLevel clientLevel,
                                                 double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new StarParticles(clientLevel, x, y, z, this.spriteSet, xSpeed, ySpeed, zSpeed);
        }
    }
}
