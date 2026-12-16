package com.hp.mechafauna.client;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class VfxRenderTypes {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("mechafauna", "textures/misc/white.png");
    // 基于原版粒子着色器派生双面不写深度加色管线，适配 26.2 Reverse-Z 深度缓冲并避免 spidereyes 通道在光影下丢色变白
    private static final RenderPipeline GLOW_PIPELINE = RenderPipelines.TRANSLUCENT_PARTICLE.toBuilder()
            .withLocation(Identifier.fromNamespaceAndPath("mechafauna", "pipeline/vfx_particle_glow"))
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    public static final RenderType GLOW = RenderType.create("mechafauna_glow",
        RenderSetup.builder(GLOW_PIPELINE)
            .withTexture("Sampler0", WHITE)
            .useLightmap()
            .sortOnUpload()
            .createRenderSetup());

    private VfxRenderTypes() {
    }

    public static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(GLOW_PIPELINE);
    }
}
