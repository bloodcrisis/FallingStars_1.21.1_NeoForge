package net.pantrymoth.fallingstarsredux.block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.custom.StarGlassBeamEntity;
import net.pantrymoth.fallingstarsredux.render.ModRenderTypes;

@OnlyIn(Dist.CLIENT)
public class StarGlassRenderer implements BlockEntityRenderer<StarGlassBeamEntity> {
    private static final ResourceLocation TRAIL_TEXTURE_LOCATION =
            ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "textures/entity/star_trail.png");
    private static final RenderType TRAIL_RENDER_TYPE =
            ModRenderTypes.STAR_TRANSLUCENT_EMISSIVE.apply(TRAIL_TEXTURE_LOCATION);

    private static final float MIN_TRAIL_HEIGHT = 10.0F;
    private static final float MAX_TRAIL_HEIGHT = 48.0F;
    private static final float MAX_TRAIL_WIDTH = 2.5F;
    private static final int MIN_ALPHA = 100;
    private static final int MAX_ALPHA = 220;

    public StarGlassRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(StarGlassBeamEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        BlockPos pos = blockEntity.getBlockPos();
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (belowState.isAir()) {
            return;
        }

        int lightBelow = belowState.getLightEmission(level, belowPos);
        if (lightBelow <= 5) {
            return;
        }

        float intensity = (lightBelow - 5) / 10.0F;
        float heightScale = Mth.lerp(intensity, MIN_TRAIL_HEIGHT, MAX_TRAIL_HEIGHT);
        float widthScale = Mth.lerp(intensity, 1.0F, MAX_TRAIL_WIDTH);
        int alpha = Mth.clamp(Math.round(Mth.lerp(intensity, MIN_ALPHA, MAX_ALPHA)), 1, 255);

        float elapsedTicks = (float) level.getGameTime() + partialTicks;
        float tick = elapsedTicks / 2.0F;
        float hue = (tick * 0.05F) % 1.0F;
        int[] rgb = hsb2rgb(hue, 0.5F, 1.0F);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);

        float cameraYaw = Minecraft.getInstance().gameRenderer.getMainCamera().getYRot();
        poseStack.mulPose(Axis.YP.rotationDegrees(-cameraYaw));

        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(widthScale, heightScale, 1.0F);
        poseStack.translate(0.0F, -0.5F, 0.0F);

        VertexConsumer consumer = buffer.getBuffer(TRAIL_RENDER_TYPE);
        renderTrailQuad(consumer, poseStack.last(), rgb[0], rgb[1], rgb[2], alpha);

        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(StarGlassBeamEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        double halfWidth = MAX_TRAIL_WIDTH * 0.5;
        return new AABB(
                pos.getX() + 0.5 - halfWidth,
                pos.getY(),
                pos.getZ() + 0.5 - halfWidth,
                pos.getX() + 0.5 + halfWidth,
                pos.getY() + 1.0 + MAX_TRAIL_HEIGHT,
                pos.getZ() + 0.5 + halfWidth
        );
    }

    @Override
    public int getViewDistance() {
        return 256;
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

        return new int[]{
                (int) (Mth.clamp(r * scale, 0.0F, 1.0F) * 255.0F),
                (int) (Mth.clamp(g * scale, 0.0F, 1.0F) * 255.0F),
                (int) (Mth.clamp(b * scale, 0.0F, 1.0F) * 255.0F)
        };
    }

    private static void renderTrailQuad(VertexConsumer consumer, PoseStack.Pose pose, int red, int green, int blue, int alpha) {
        vertex(consumer, pose, -0.5F, -0.5F, red, green, blue, alpha, 0.0F, 0.0F);
        vertex(consumer, pose, 0.5F, -0.5F, red, green, blue, alpha, 1.0F, 0.0F);
        vertex(consumer, pose, 0.5F, 0.5F, red, green, blue, alpha, 1.0F, 1.0F);
        vertex(consumer, pose, -0.5F, 0.5F, red, green, blue, alpha, 0.0F, 1.0F);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, int red, int green, int blue, int alpha, float u, float v) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
