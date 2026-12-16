package com.hp.mechafauna.client;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.resources.ResourceLocation;

final class MechRenderStateAccess extends RenderStateShard {
    static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");
    static final ShaderStateShard EMISSIVE_SHADER = new ShaderStateShard(GameRenderer::getParticleShader);
    static final TransparencyStateShard LIGHTNING_TRANSPARENCY = RenderStateShard.LIGHTNING_TRANSPARENCY;
    static final TransparencyStateShard ADDITIVE_TRANSPARENCY = RenderStateShard.ADDITIVE_TRANSPARENCY;
    static final CullStateShard NO_CULL = RenderStateShard.NO_CULL;
    static final LightmapStateShard LIGHTMAP = RenderStateShard.LIGHTMAP;
    static final OverlayStateShard OVERLAY = RenderStateShard.OVERLAY;
    static final WriteMaskStateShard COLOR_WRITE = RenderStateShard.COLOR_WRITE;
    static final DepthTestStateShard LEQUAL_DEPTH_TEST = RenderStateShard.LEQUAL_DEPTH_TEST;
    static final OutputStateShard ITEM_ENTITY_TARGET = RenderStateShard.ITEM_ENTITY_TARGET;

    private MechRenderStateAccess() {
        super("mechafauna_render_state_access", () -> {}, () -> {});
    }
}
