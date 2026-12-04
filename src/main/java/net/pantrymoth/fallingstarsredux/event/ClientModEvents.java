package net.pantrymoth.fallingstarsredux.event;

import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.block.client.StarGlassRenderer;
import net.pantrymoth.fallingstarsredux.entity.custom.StarGlassBeamEntity;
import org.lwjgl.opengl.GL30;

@EventBusSubscriber(modid = FallingStarsRedux.MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {
    private static RenderTarget preTranslucentDepthTarget = null;

    private static RenderTarget getOrCreateDepthTarget(int width, int height) {
        if (preTranslucentDepthTarget == null) {
            preTranslucentDepthTarget = new MainTarget(width, height);
        } else if (preTranslucentDepthTarget.width != width || preTranslucentDepthTarget.height != height) {
            preTranslucentDepthTarget.resize(width, height, Minecraft.ON_OSX);
        }
        return preTranslucentDepthTarget;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }

        RenderTarget mainTarget = mc.getMainRenderTarget();

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            // Snapshot depth BEFORE translucent blocks (glass/water) write to the depth buffer
            RenderTarget depthCopy = getOrCreateDepthTarget(mainTarget.width, mainTarget.height);
            depthCopy.copyDepthFrom(mainTarget);
            mainTarget.bindWrite(false);
            return;
        }

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            if (preTranslucentDepthTarget == null) {
                return;
            }

            // Temporarily blit the pre-glass depth buffer onto the active depth buffer so beams
            // pass through glass/water while still being occluded by solid terrain and drawn over clouds.
            int activeFbo = GL30.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            int width = mainTarget.width;
            int height = mainTarget.height;

            // Backup current depth (including glass) into a second blit or swap via copyDepthFrom
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, preTranslucentDepthTarget.frameBufferId);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, activeFbo);
            GL30.glBlitFramebuffer(
                    0, 0, width, height,
                    0, 0, width, height,
                    GL30.GL_DEPTH_BUFFER_BIT,
                    GL30.GL_NEAREST
            );

            float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            StarGlassRenderer.renderAllAfterClouds(
                    level,
                    event.getCamera(),
                    partialTicks
            );
        }
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        StarGlassBeamEntity.CLIENT_BEAMS.clear();
        if (preTranslucentDepthTarget != null) {
            preTranslucentDepthTarget.destroyBuffers();
            preTranslucentDepthTarget = null;
        }
    }
}
