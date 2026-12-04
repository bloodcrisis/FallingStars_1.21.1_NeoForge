package net.pantrymoth.fallingstarsredux.event;

import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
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
    private static boolean hasCapturedDepthThisFrame = false;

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
            hasCapturedDepthThisFrame = false;
            float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(true);

            if (!StarGlassRenderer.hasAnythingToRender(level, event.getCamera(), event.getFrustum(), partialTicks)) {
                return;
            }

            RenderTarget depthCopy = getOrCreateDepthTarget(mainTarget.width, mainTarget.height);
            depthCopy.copyDepthFrom(mainTarget);
            mainTarget.bindWrite(false);
            hasCapturedDepthThisFrame = true;
            return;
        }

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            if (!hasCapturedDepthThisFrame || preTranslucentDepthTarget == null) {
                return;
            }
            hasCapturedDepthThisFrame = false;

            int activeFbo = GL30.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            int width = mainTarget.width;
            int height = mainTarget.height;

            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, preTranslucentDepthTarget.frameBufferId);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, activeFbo);
            GL30.glBlitFramebuffer(
                    0, 0, width, height,
                    0, 0, width, height,
                    GL30.GL_DEPTH_BUFFER_BIT,
                    GL30.GL_NEAREST
            );

            float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(true);
            StarGlassRenderer.renderAllAfterClouds(
                    level,
                    event.getCamera(),
                    event.getFrustum(),
                    partialTicks
            );
        }
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        StarGlassBeamEntity.CLIENT_BEAMS.clear();
        hasCapturedDepthThisFrame = false;
        if (preTranslucentDepthTarget != null) {
            preTranslucentDepthTarget.destroyBuffers();
            preTranslucentDepthTarget = null;
        }
    }
}
