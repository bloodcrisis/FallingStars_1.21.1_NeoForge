package net.pantrymoth.fallingstarsredux.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;
import net.pantrymoth.fallingstarsredux.render.ModRenderTypes;

@OnlyIn(Dist.CLIENT)
public class StarRenderer extends EntityRenderer<StarEntity> {
    private static final ResourceLocation STAR_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "textures/entity/star.png");
    private static final RenderType RENDER_TYPE = ModRenderTypes.STAR_TRANSLUCENT_EMISSIVE.apply(STAR_TEXTURE_LOCATION);

    private static final ResourceLocation TRAIL_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "textures/entity/star_trail.png");
    private static final RenderType TRAIL_RENDER_TYPE = ModRenderTypes.STAR_TRANSLUCENT_EMISSIVE.apply(TRAIL_TEXTURE_LOCATION);

    public StarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.0F;
    }

    @Override
    public boolean shouldRender(StarEntity entity, net.minecraft.client.renderer.culling.Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }


    private static final double SCALE_START_DIST = 32.0;  // Distance (blocks) where upscaling begins
    private static final double SCALE_MAX_DIST = 256.0;   // Distance (blocks) where upscaling caps
    private static final float MAX_DISTANCE_SCALE = 5.0F; // Max visual size multiplier on the horizon

    @Override
    public void render(StarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float tick = ((float) entity.tickCount + partialTicks) / 2.0F;

        // Move to the shared center point for all 4 quads
        poseStack.translate(0.0F, 0.7F, 0.0F);

        // Scale up smoothly when far away so the star stays visible on the horizon
        Vec3 camPos = this.entityRenderDispatcher.camera.getPosition();
        double distance = camPos.distanceTo(entity.position());
        float distFactor = (float) Mth.clamp(
                (distance - SCALE_START_DIST) / (SCALE_MAX_DIST - SCALE_START_DIST),
                0.0,
                1.0
        );
        float distanceScale = Mth.lerp(distFactor, 1.0F, MAX_DISTANCE_SCALE);
        poseStack.scale(distanceScale, distanceScale, distanceScale);

        // --- PART 1: Full Camera-Facing Star Quads ---
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        VertexConsumer vertexconsumer = buffer.getBuffer(RENDER_TYPE);
        float hue = (tick * 0.05F) % 1.0F;

        // First quad
        poseStack.pushPose();
        int[] rgb = hsb2rgb(hue, .5F, 1.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick * 35.0F));
        renderStarQuad(vertexconsumer, poseStack.last(), rgb[0], rgb[1], rgb[2], 150);
        poseStack.popPose();

        // Second quad
        poseStack.pushPose();
        int[] rgb2 = hsb2rgb((hue + 0.333F) % 1.0F, .5F, 1.0F);
        poseStack.translate(0.0F, 0.0F, 0.01F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick * 18.0F));
        poseStack.scale(0.8F, 0.8F, 0.8F);
        renderStarQuad(vertexconsumer, poseStack.last(), rgb2[0], rgb2[1], rgb2[2], 150);
        poseStack.popPose();

        // Third quad
        poseStack.pushPose();
        int[] rgb3 = hsb2rgb((hue + 0.666f) % 1.0F, .5F, 1.0F);
        poseStack.translate(0.0F, 0.0F, 0.02F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-tick * 35.0F));
        poseStack.scale(0.65F, 0.65F, 0.65F);
        renderStarQuad(vertexconsumer, poseStack.last(), rgb3[0], rgb3[1], rgb3[2], 150);
        poseStack.popPose();

        poseStack.popPose(); // End full camera orientation

        // --- PART 2: Vertical-Locked, 180-Rotated Trail Quad ---
        float trailScale = entity.getTrailScale(partialTicks);
        if (trailScale > 0.0F) {
            poseStack.pushPose();
            VertexConsumer trailConsumer = buffer.getBuffer(TRAIL_RENDER_TYPE);

            // Lock vertical axis: only rotate around Y to face the camera horizontally
            float cameraYaw = this.entityRenderDispatcher.camera.getYRot();
            poseStack.mulPose(Axis.YP.rotationDegrees(-cameraYaw));

            // Flip 180 degrees around the Z-axis
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.scale(1.0F, 10.0F * trailScale, 1.0F);

            // Shift by -0.5F so the opposite end sits at the center
            poseStack.translate(0.0F, -0.5F, -0.03F);

            // Apply the same HSB-to-RGB color cycling as the first star quad
            renderTrailQuad(trailConsumer, poseStack.last(), rgb[0], rgb[1], rgb[2], 150);
            poseStack.popPose();
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static int[] hsb2rgb(float hue, float sat, float lum) {
        float r = Mth.clamp(Math.abs(((hue * 6.0F + 0.0F) % 6.0F) - 3.0F) - 1.0F, 0.0F, 1.0F);
        float g = Mth.clamp(Math.abs(((hue * 6.0F + 4.0F) % 6.0F) - 3.0F) - 1.0F, 0.0F, 1.0F);
        float b = Mth.clamp(Math.abs(((hue * 6.0F + 2.0F) % 6.0F) - 3.0F) - 1.0F, 0.0F, 1.0F);

        r = r * r * (3.0F - 2.0F * r);
        g = g * g * (3.0F - 2.0F * g);
        b = b * b * (3.0F - 2.0F * b);

        r = Mth.lerp(sat, 1.0F, r);
        g = Mth.lerp(sat, 1.0F, g);
        b = Mth.lerp(sat, 1.0F, b);

        float perceivedLum = 0.2126F * r + 0.7152F * g + 0.0722F * b;

        float targetLum = lum * 0.65F;
        float scale = (perceivedLum > 0.0F) ? (targetLum / perceivedLum) : 1.0F;

        r = Mth.clamp(r * scale, 0.0F, 1.0F);
        g = Mth.clamp(g * scale, 0.0F, 1.0F);
        b = Mth.clamp(b * scale, 0.0F, 1.0F);

        return new int[]{
                (int) (r * 255.0F),
                (int) (g * 255.0F),
                (int) (b * 255.0F)
        };
    }

    private static void renderStarQuad(VertexConsumer consumer, PoseStack.Pose pose, int red, int green, int blue, int alpha) {
        vertex(consumer, pose, -0.5F, -0.5F, red, green, blue, alpha, 0.0F, 0.0F);
        vertex(consumer, pose, 0.5F, -0.5F, red, green, blue, alpha, 1.0F, 0.0F);
        vertex(consumer, pose, 0.5F, 0.5F, red, green, blue, alpha, 1.0F, 1.0F);
        vertex(consumer, pose, -0.5F, 0.5F, red, green, blue, alpha, 0.0F, 1.0F);
    }

    private static void renderTrailQuad(VertexConsumer consumer, PoseStack.Pose pose, int red, int green, int blue, int alpha) {
        vertex(consumer, pose, -0.5F, -0.5F, red, green, blue, alpha, 0.0F, 0.0F);
        vertex(consumer, pose, 0.5F, -0.5F, red, green, blue, alpha, 1.0F, 0.0F);
        vertex(consumer, pose, 0.5F, 0.5F, red, green, blue, alpha, 1.0F, 1.0F);
        vertex(consumer, pose, -0.5F, 0.5F, red, green, blue, alpha, 0.0F, 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(StarEntity entity) {
        return STAR_TEXTURE_LOCATION;
    }

    private static void vertex(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            float x,
            float y,
            int red,
            int green,
            int blue,
            int alpha,
            float u,
            float v
    ) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
