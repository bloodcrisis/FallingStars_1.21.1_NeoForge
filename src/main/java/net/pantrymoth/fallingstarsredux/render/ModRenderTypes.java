package net.pantrymoth.fallingstarsredux.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public class ModRenderTypes extends RenderType {

    private ModRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    public static final Function<ResourceLocation, RenderType> STAR_TRANSLUCENT_EMISSIVE = Util.memoize(texture -> {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                // Routes to gbuffers_spidereyes in Iris for true unlit emissiveness + bloom
                .setShaderState(RENDERTYPE_EYES_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                // Additive or standard translucency; TRANSLUCENT_TRANSPARENCY keeps soft edges
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                // COLOR_WRITE prevents the 3 stacked quads from depth-occluding each other
                .setWriteMaskState(COLOR_WRITE)
                .setDepthTestState(LEQUAL_DEPTH_TEST)
                .setCullState(NO_CULL)
                .setOverlayState(OVERLAY)
                .setLightmapState(LIGHTMAP)
                .setOutputState(WEATHER_TARGET)
                .createCompositeState(false);

        return create(
                "star_translucent_emissive",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                1536,
                false,
                true,
                state
        );
    });
}
