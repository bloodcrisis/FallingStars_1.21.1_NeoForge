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

    public void render(StarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float tick = ((float)entity.tickCount + partialTicks) / 2.0F;

        // shared position and orientation
        poseStack.translate(0.0F, 0.7F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        VertexConsumer vertexconsumer = buffer.getBuffer(RENDER_TYPE);

        // first quad
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick*35));
        renderQuad(vertexconsumer, poseStack.last(), 255, 255, 255, LightTexture.FULL_BRIGHT);
        poseStack.popPose();

       /* // second quad
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(tick*18));
        poseStack.scale(.8F, .8F, .8F);
        renderQuad(vertexconsumer, poseStack.last(), 255, 255, 255, packedLight);
        poseStack.popPose();*/

     /*   // third quad
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(-tick*35));
        poseStack.scale(.65F, .65F, .65F);
        renderQuad(vertexconsumer, poseStack.last(), 255, 255, 255, packedLight);
        poseStack.popPose();*/

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderQuad(VertexConsumer consumer, PoseStack.Pose pose, int red, int green, int blue, int packedLight) {
        vertex(consumer, pose, -0.5F, -0.5F, 255, 255, 255, 0f, 0f);
        vertex(consumer, pose, 0.5F, -0.5F, 255, 255, 255, 1f, 0f);
        vertex(consumer, pose, 0.5F, 0.5F, 255, 255, 255, 1f, 1f);
        vertex(consumer, pose, -0.5F, 0.5F, 255, 255, 255, 0f, 1f);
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
            float v
    ) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(red, green, blue, 128)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0F, 0F, 1F);
    }
}
