package client.render;

import client.module.visual.HandGlow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexConsumerProvider;

/**
 * 1.21.11 port status: graceful stub.
 *
 * The 1.21.4 implementation ran a player-outline post chain (mask -> blur -> blit) through
 * ShaderProgramKey(core/player_outline_blur|blit) + GlUniform color uniforms +
 * Framebuffer.beginWrite/addSamplerTexture. In 1.21.11 all of that plumbing is gone
 * (GlUniform lost its setters, ShaderProgramKey/programs became in-code RenderPipelines,
 * framebuffers are GpuTextures addressed via OutputTarget).
 *
 * Port recipe (mirrors the already-ported BlurEffect/BoxGlowEffect):
 *  - fbPass("player_outline_blur", params, Map.of("InSampler", maskTexSupplier), blurTarget)
 *  - fbPass("player_outline_blit", params, samplers, compositeTarget); colors ride as
 *    P0/P1 vec4 params written per-vertex via SystemShader.writeParams (see box_glow_blit)
 *  - mask clearing via the fb_clear.fsh zero-write pass (SystemDraw)
 *  - player_outline_blur.fsh / player_outline_blit.fsh need the sprite conversion
 *    (#version 330, in vUv, uniforms -> #define uX (vPn.c))
 *
 * Public API is preserved so HandGlow/ViewModel callers keep compiling; every entry point
 * is a no-op until the chain is rebuilt.
 */
public final class PlayerOutlineEffect {
   private PlayerOutlineEffect() {
   }

   public static void update() {
   }

   public static void onVertexConsumerProvider(VertexConsumerProvider vertexConsumerProvider) {
   }

   public static void update4() {
   }

   public static boolean isFramebuffer(Framebuffer framebuffer) {
      return false;
   }

   public static void onHandGlowMinecraftClient(HandGlow handGlow, MinecraftClient minecraftClient) {
   }

   public static void onMinecraftClientFloat(MinecraftClient minecraftClient, float value) {
   }

   public static Framebuffer getSimpleFramebufferAsFramebuffer() {
      return null;
   }
}
