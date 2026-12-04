package net.pantrymoth.fallingstarsredux.block.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.entity.client.StarRenderer;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;
import net.pantrymoth.fallingstarsredux.entity.custom.StarGlassBeamEntity;
import net.pantrymoth.fallingstarsredux.render.ModRenderTypes;

import java.util.Iterator;

@OnlyIn(Dist.CLIENT)
public class StarGlassRenderer {
    public static final ResourceLocation TRAIL_TEXTURE_LOCATION =
            ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "textures/entity/star_trail.png");
    public static final RenderType TRAIL_RENDER_TYPE =
            ModRenderTypes.STAR_TRANSLUCENT_EMISSIVE.apply(TRAIL_TEXTURE_LOCATION);

    private static final float MIN_TRAIL_HEIGHT = 10.0F;
    private static final float MAX_TRAIL_HEIGHT = 48.0F;
    private static final float MAX_TRAIL_WIDTH = 2.5F;
    private static final int MIN_ALPHA = 100;
    private static final int MAX_ALPHA = 220;
    private static final double MAX_VIEW_DIST_SQ = 256.0 * 256.0;

    public static void renderAllAfterClouds(ClientLevel level, Camera camera, float partialTicks) {
        Vec3 camPos = camera.getPosition();
        float cameraYaw = camera.getYRot();

        PoseStack poseStack = new PoseStack();

        BufferBuilder bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        boolean hasVertices = false;

        // 1. Render StarEntity trails
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof StarEntity star) {
                float trailScale = star.getTrailScale(partialTicks);
                if (trailScale <= 0.0F) {
                    continue;
                }

                Vec3 starPos = star.getPosition(partialTicks);
                float finalScale = StarRenderer.computeStarScale(star, camPos, partialTicks);
                float elapsedTicks = (float) star.tickCount + partialTicks;
                float tick = elapsedTicks / 2.0F;
                float hue = (tick * 0.05F) % 1.0F;
                int[] rgb = StarRenderer.hsb2rgb(hue, 0.5F, 1.0F);

                poseStack.pushPose();
                poseStack.translate(
                        starPos.x - camPos.x,
                        (starPos.y + 0.7) - camPos.y,
                        starPos.z - camPos.z
                );
                poseStack.scale(finalScale, finalScale, finalScale);
                poseStack.mulPose(Axis.YP.rotationDegrees(-cameraYaw));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
                poseStack.scale(1.0F, 10.0F * trailScale, 1.0F);
                poseStack.translate(0.0F, -0.5F, -0.03F);

                renderTrailQuad(bufferBuilder, poseStack.last(), rgb[0], rgb[1], rgb[2], 150);
                poseStack.popPose();
                hasVertices = true;
            }
        }

        // 2. Render StarGlassBlock beams
        float elapsedTicks = (float) level.getGameTime() + partialTicks;
        float tick = elapsedTicks / 2.0F;
        float hue = (tick * 0.05F) % 1.0F;
        int[] rgb = StarRenderer.hsb2rgb(hue, 0.5F, 1.0F);

        Iterator<StarGlassBeamEntity> iterator = StarGlassBeamEntity.CLIENT_BEAMS.iterator();
        while (iterator.hasNext()) {
            StarGlassBeamEntity beamEntity = iterator.next();
            if (beamEntity.isRemoved() || beamEntity.getLevel() != level) {
                iterator.remove();
                continue;
            }

            BlockPos pos = beamEntity.getBlockPos();
            double dx = (pos.getX() + 0.5) - camPos.x;
            double dy = pos.getY() - camPos.y;
            double dz = (pos.getZ() + 0.5) - camPos.z;
            if ((dx * dx + dy * dy + dz * dz) > MAX_VIEW_DIST_SQ) {
                continue;
            }

            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            if (belowState.isAir()) {
                continue;
            }

            int lightBelow = belowState.getLightEmission(level, belowPos);
            if (lightBelow <= 5) {
                continue;
            }

            float intensity = (lightBelow - 5) / 10.0F;
            float heightScale = Mth.lerp(intensity, MIN_TRAIL_HEIGHT, MAX_TRAIL_HEIGHT);
            float widthScale = Mth.lerp(intensity, 1.0F, MAX_TRAIL_WIDTH);
            int alpha = Mth.clamp(Math.round(Mth.lerp(intensity, MIN_ALPHA, MAX_ALPHA)), 1, 255);

            poseStack.pushPose();
            poseStack.translate(dx, dy, dz);
            poseStack.mulPose(Axis.YP.rotationDegrees(-cameraYaw));
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.scale(widthScale, heightScale, 1.0F);
            poseStack.translate(0.0F, -0.5F, 0.0F);

            renderTrailQuad(bufferBuilder, poseStack.last(), rgb[0], rgb[1], rgb[2], alpha);
            poseStack.popPose();
            hasVertices = true;
        }

        MeshData meshData = bufferBuilder.build();
        if (meshData != null) {
            if (hasVertices) {
                TRAIL_RENDER_TYPE.setupRenderState();
                BufferUploader.drawWithShader(meshData);
                TRAIL_RENDER_TYPE.clearRenderState();
            } else {
                meshData.close();
            }
        }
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
