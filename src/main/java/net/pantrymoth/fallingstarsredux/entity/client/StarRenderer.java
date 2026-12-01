package net.pantrymoth.fallingstarsredux.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class StarRenderer extends EntityRenderer<StarEntity> {
    private static final ResourceLocation STAR_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "textures/entity/star.png");
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucentEmissive(STAR_TEXTURE_LOCATION);

    public StarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.0F;
    }

    protected int getBlockLightLevel(StarEntity entity, BlockPos pos) {
        return Mth.clamp(super.getBlockLightLevel(entity, pos) + 7, 0, 15);
    }

    public void render(StarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float tick = ((float)entity.tickCount + partialTicks) / 2.0F;
        int redLevel = (int)((Mth.sin(tick + 0.0F) + 1.0F) * 0.5F * 255.0F);
        int blueLevel = (int)((Mth.sin(tick + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);

        // shared position and orientation
        poseStack.translate(0.0F, 0.7F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        VertexConsumer vertexconsumer = buffer.getBuffer(RENDER_TYPE);

        // first quad
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick*35));
        poseStack.translate(0.0F, -0.25F, 0.0F);
        poseStack.scale(1F, 1F, 1F);
        renderQuad(vertexconsumer, poseStack.last(), redLevel, 255, blueLevel, packedLight);
        poseStack.popPose();

        // second quad
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-tick*35));
        //poseStack.translate(0.0F, -0.25F, 0.0F);
        poseStack.scale(.5F, .5F, .5F);
        //poseStack.translate(0.0F, 0.25F, 0.0F);
        renderQuad(vertexconsumer, poseStack.last(), redLevel, 255, blueLevel, packedLight);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderQuad(VertexConsumer consumer, PoseStack.Pose pose, int red, int green, int blue, int packedLight) {
        vertex(consumer, pose, -0.5F, -0.25F, red, green, blue, 0f, 0f, packedLight);
        vertex(consumer, pose, 0.5F, -0.25F, red, green, blue, 1f, 0f, packedLight);
        vertex(consumer, pose, 0.5F, 0.75F, red, green, blue, 1f, 1f, packedLight);
        vertex(consumer, pose, -0.5F, 0.75F, red, green, blue, 0f, 1f, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(StarEntity entity) {
        return null;
    }

    private static void vertex(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            float x,
            float y,
            int red,
            int green,
            int blue,
            float u,
            float v,
            int packedLight
    ) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(red, green, blue, 128)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(ExperienceOrb entity) {
        return STAR_TEXTURE_LOCATION;
    }
}
