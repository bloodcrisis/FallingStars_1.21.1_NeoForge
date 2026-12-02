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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;
import net.pantrymoth.fallingstarsredux.render.ModRenderTypes;

@OnlyIn(Dist.CLIENT)
public class StarRenderer extends EntityRenderer<StarEntity> {
    private static final ResourceLocation STAR_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "textures/entity/star.png");
    private static final RenderType RENDER_TYPE = ModRenderTypes.STAR_TRANSLUCENT_EMISSIVE.apply(STAR_TEXTURE_LOCATION);

    public StarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.0F;
    }

    @Override
    public void render(StarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float tick = ((float) entity.tickCount + partialTicks) / 2.0F;

        poseStack.translate(0.0F, 0.7F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        VertexConsumer vertexconsumer = buffer.getBuffer(RENDER_TYPE);

        // First quad (back layer)
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick * 35.0F));
        renderQuad(vertexconsumer, poseStack.last(), 255, 255, 255, 220);
        poseStack.popPose();

        // Second quad (middle layer, slightly closer to camera)
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.01F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick * 18.0F));
        poseStack.scale(0.8F, 0.8F, 0.8F);
        renderQuad(vertexconsumer, poseStack.last(), 255, 255, 255, 235);
        poseStack.popPose();

        // Third quad (front core layer)
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.02F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-tick * 35.0F));
        poseStack.scale(0.65F, 0.65F, 0.65F);
        renderQuad(vertexconsumer, poseStack.last(), 255, 255, 255, 255);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderQuad(VertexConsumer consumer, PoseStack.Pose pose, int red, int green, int blue, int alpha) {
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
                // Upward normal prevents view-angle Fresnel fading at low angles
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
