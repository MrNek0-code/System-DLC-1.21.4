package client.render;

import client.concurrent.ResourceManagerHooks;
import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.RenderLayer;

public final class BoxGlowEffect {
   private static SimpleFramebuffer simpleFramebuffer;
   private static SimpleFramebuffer simpleFramebuffer2;
   private static Framebuffer framebuffer;

   private BoxGlowEffect() {
   }


   private static void onSimpleFramebuffer(SimpleFramebuffer simpleFramebuffer) {
      PixelReader.onSimpleFramebuffer(simpleFramebuffer);
   }

   private static void onIntInt(int count, int count2) {
      if (simpleFramebuffer == null) {
         simpleFramebuffer = new SimpleFramebuffer("systemdlc_boxglow", count, count2, false);
         onSimpleFramebuffer(simpleFramebuffer);
      } else if (simpleFramebuffer.textureWidth != count || simpleFramebuffer.textureHeight != count2) {
         simpleFramebuffer.resize(count, count2);
         onSimpleFramebuffer(simpleFramebuffer);
      }

      if (simpleFramebuffer2 == null) {
         simpleFramebuffer2 = new SimpleFramebuffer("systemdlc_boxglow2", count, count2, false);
         onSimpleFramebuffer(simpleFramebuffer2);
      } else if (simpleFramebuffer2.textureWidth != count || simpleFramebuffer2.textureHeight != count2) {
         simpleFramebuffer2.resize(count, count2);
         onSimpleFramebuffer(simpleFramebuffer2);
      }
   }

   public static boolean check() {
      MinecraftClient minecraftclient = MinecraftClient.getInstance();
      Framebuffer framebufferx = minecraftclient.getFramebuffer();
      if (framebufferx == null) {
         return false;
      } else {
         int i = Math.max(1, framebufferx.textureWidth / 2);
         int j = Math.max(1, framebufferx.textureHeight / 2);
         onIntInt(i, j);
         if (simpleFramebuffer == null) {
            return false;
         } else {
            framebuffer = framebufferx;
            // 1.21.11 port: setClearColor/clear/beginWrite removed - the glow framebuffer is
            // cleared with a zero-write fullscreen pass and the geometry redirect goes through
            // SystemDraw's OutputTarget instead of the global GL bind.
            SystemShader.fullscreenQuad(
               0, null, SystemShader.fbPass("fb_clear", 0, java.util.Map.of(), glowTarget())
            );
            SystemDraw.setRedirectTarget(glowTarget());
            return true;
         }
      }
   }

   public static void onFloatFloat(float value3, float value4) {
      if (simpleFramebuffer != null && simpleFramebuffer2 != null && framebuffer != null) {
         if (ResourceManagerHooks.isFlag4()) {
            restore();
         } else {
            // 1.21.11 port: ping-pong blur + additive blit through outputTarget/sampler suppliers;
            // uniforms as attributes (P0=Direction+Radius, P1=InSize / P0=Intensity).
            SystemDraw.setRedirectTarget(null);
            int i = simpleFramebuffer.textureWidth;
            int j = simpleFramebuffer.textureHeight;
            float f = value3 / 2.0F;
            glowBlurPass(simpleFramebuffer, simpleFramebuffer2, 1.0F, 0.0F, f, i, j);
            glowBlurPass(simpleFramebuffer2, simpleFramebuffer, 0.0F, 1.0F, f, i, j);
            RenderLayer renderlayer = SystemShader.fbPass(
               "box_glow_blit",
               1,
               java.util.Map.of(
                  "InSampler", (java.util.function.Supplier<com.mojang.blaze3d.textures.GpuTexture>)() -> simpleFramebuffer.getColorAttachment()
               ),
               null
            );
            SystemShader.fullscreenQuad(1, new float[]{value4, 0.0F, 0.0F, 0.0F}, renderlayer);
            framebuffer = null;
         }
      }
   }

   public static void restore() {
      if (framebuffer != null) {
         SystemDraw.setRedirectTarget(null);
         framebuffer = null;
      }
   }

   private static net.minecraft.client.render.OutputTarget glowTarget() {
      return new net.minecraft.client.render.OutputTarget("systemdlc_boxglow", () -> simpleFramebuffer);
   }

   private static void glowBlurPass(
      SimpleFramebuffer src, SimpleFramebuffer dst, float dirX, float dirY, float radius, int width, int height
   ) {
      RenderLayer renderlayer = SystemShader.fbPass(
         "box_glow_blur",
         2,
         java.util.Map.of("InSampler", (java.util.function.Supplier<com.mojang.blaze3d.textures.GpuTexture>)() -> src.getColorAttachment()),
         new net.minecraft.client.render.OutputTarget("systemdlc_boxglow", () -> dst)
      );
      SystemShader.fullscreenQuad(2, new float[]{dirX, dirY, radius, 0.0F, width, height, 0.0F, 0.0F}, renderlayer);
   }
}
