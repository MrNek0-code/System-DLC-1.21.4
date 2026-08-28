package client.render;

import client.concurrent.ResourceManagerHooks;
import client.module.client.StreamBypass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.RenderLayer;

public final class BlurEffect {
   private static final int value = 2;
   private static SimpleFramebuffer simpleFramebuffer;
   private static SimpleFramebuffer simpleFramebuffer2;
   private static SimpleFramebuffer simpleFramebuffer3;

   private BlurEffect() {
   }


   private static SimpleFramebuffer getSimpleFramebufferBySimpleFramebufferIntInt(SimpleFramebuffer simpleFramebuffer, int count, int count2) {
      if (simpleFramebuffer == null) {
         simpleFramebuffer = new SimpleFramebuffer("systemdlc_blur", count2, count, false);
      } else {
         if (simpleFramebuffer.textureWidth == count2 && simpleFramebuffer.textureHeight == count) {
            return simpleFramebuffer;
         }

         simpleFramebuffer.resize(count2, count);
      }

      onSimpleFramebuffer(simpleFramebuffer);
      return simpleFramebuffer;
   }

   private static void onIntInt(int count, int count2) {
      int i = Math.max(1, count / 2);
      int j = Math.max(1, count2 / 2);
      SimpleFramebuffer simpleframebuffer = simpleFramebuffer;
      simpleFramebuffer = getSimpleFramebufferBySimpleFramebufferIntInt(simpleframebuffer, count2, count);
      SimpleFramebuffer simpleframebuffer1 = simpleFramebuffer2;
      simpleFramebuffer2 = getSimpleFramebufferBySimpleFramebufferIntInt(simpleframebuffer1, j, i);
      SimpleFramebuffer simpleframebuffer2 = simpleFramebuffer3;
      simpleFramebuffer3 = getSimpleFramebufferBySimpleFramebufferIntInt(simpleframebuffer2, j, i);
   }

   public static void update2() {
      if (simpleFramebuffer != null) {
         simpleFramebuffer.delete();
         simpleFramebuffer = null;
      }

      if (simpleFramebuffer2 != null) {
         simpleFramebuffer2.delete();
         simpleFramebuffer2 = null;
      }

      if (simpleFramebuffer3 != null) {
         simpleFramebuffer3.delete();
         simpleFramebuffer3 = null;
      }

   }

   private static void onSimpleFramebuffer(SimpleFramebuffer simpleFramebuffer) {
      PixelReader.onSimpleFramebuffer(simpleFramebuffer);
   }

   private static float[] getBoxParams(float value, int count, int count2, float value2, float value3, float value4, float value5) {
      // BoxRect/BoxRadius for blur_composite (was GlUniform uploads; values 1:1)
      if (!(value5 <= 0.0F) && !(value2 <= 0.0F)) {
         float f = 1.0F / count2;
         float f1 = 1.0F / count;
         return new float[]{value * f, 1.0F - (value4 + value2) * f1, (value + value5) * f, 1.0F - value4 * f1, value3 * f, value3 * f1};
      } else {
         return new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
      }
   }

   public static void onFloatFloatFloatFloatFloatFloatFloatFloatFloat(
      float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8, float value9
   ) {
      float f5 = value8 * value5;
      float f6 = value2 * value5;
      float f7 = value * value5;
      float f8 = value7 * value5;
      float f4 = value3 * value5;
      float f3 = f8;
      float f2 = f7;
      float f1 = f6;
      float f = f5;
      onFloatFloatFloatFloatFloatFloatFloatFloat(value9, value4, f1, f4, f, f2, value6, f3);
   }

   private static void onFloatFloatFloatFloatFloatFloatFloatFloat(
      float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8
   ) {
      if (!(value2 <= 0.001F) && !(value7 <= 0.01F)) {
         MinecraftClient minecraftclient = MinecraftClient.getInstance();
         Framebuffer framebuffer = minecraftclient.getFramebuffer();
         if (framebuffer != null) {
            boolean flag = value6 <= 0.0F || value8 <= 0.0F;
            Framebuffer framebuffer1 = framebuffer;
            if (flag) {
               Framebuffer framebuffer2 = OverlayFramebuffers.getFramebuffer2();
               if (framebuffer2 != null) {
                  framebuffer1 = framebuffer2;
               }
            }

            int i1 = framebuffer.textureWidth;
            int i = framebuffer.textureHeight;
            if (i1 > 0 && i > 0) {
               if (!ResourceManagerHooks.isFlag4()) {
                  onIntInt(i1, i);
                  if (simpleFramebuffer != null && simpleFramebuffer2 != null && simpleFramebuffer3 != null) {
                     // 1.21.11 port: beginWrite/addSamplerTexture/framebuffer.draw replaced by
                     // outputTarget + sampler suppliers; Radius 0 = the fsh copy path.
                     blurPass(framebuffer1, simpleFramebuffer, 0.0F, 0.0F, 0.0F);
                     Framebuffer framebuffer3 = flag ? OverlayFramebuffers.getFramebuffer3() : null;
                     if (framebuffer3 != null) {
                        OverlayFramebuffers.update3();
                        blurPass(framebuffer3, simpleFramebuffer, 0.0F, 0.0F, 0.0F);
                     }

                     blurPass(simpleFramebuffer, simpleFramebuffer2, 1.0F, 0.0F, value7);
                     blurPass(simpleFramebuffer2, simpleFramebuffer3, 0.0F, 1.0F, value7);
                     onIntFloatFloatFloatFloatFloatFloatShaderProgramIntFramebufferFloat(
                        i, value, value2, value4, value8, value6, value5, i1, framebuffer, value3
                     );
                     if (StreamBypass.isFlag()) {
                        OverlayFramebuffers.update2();
                     }
                  }
               }
            }
         }
      }
   }


   private static void blurPass(Framebuffer src, SimpleFramebuffer dst, float dirX, float dirY, float radius) {
      RenderLayer renderlayer = SystemShader.fbPass(
         "blur",
         2,
         java.util.Map.of("InSampler", (java.util.function.Supplier<com.mojang.blaze3d.textures.GpuTexture>)() -> src.getColorAttachment()),
         new net.minecraft.client.render.OutputTarget("systemdlc_blur", () -> dst)
      );
      SystemShader.fullscreenQuad(
         2, new float[]{dirX, dirY, radius, 0.0F, dst.textureWidth, dst.textureHeight, 0.0F, 0.0F}, renderlayer
      );
   }

   private static void onIntFloatFloatFloatFloatFloatFloatShaderProgramIntFramebufferFloat(
      int count, float value, float value2, float value3, float value4, float value5, float value6, int count2, Framebuffer framebuffer, float value7
   ) {
      // 1.21.11 port: composite to the main framebuffer - MixAmount/DimAmount/OverlayPass as
      // P0, BoxRect as P1, BoxRadius as P2 (see blur_composite.fsh defines).
      float[] afloat = getBoxParams(value6, count, count2, value4, value3, value7, value5);
      boolean flag = StreamBypass.isFlag();
      boolean flag1 = value5 <= 0.0F || value4 <= 0.0F;
      float[] af = new float[]{
         Math.clamp(value2, 0.0F, 1.0F),
         Math.clamp(value, 0.0F, 1.0F),
         0.0F,
         flag ? 1.0F : 0.0F,
         afloat[0],
         afloat[1],
         afloat[2],
         afloat[3],
         afloat[4],
         afloat[5],
         0.0F,
         0.0F
      };
      if (flag) {
         if (flag1) {
            OverlayFramebuffers.update3();
         } else {
         }
      }

      RenderLayer renderlayer = SystemShader.fbPass(
         "blur_composite",
         3,
         java.util.Map.of(
            "BlurSampler",
            (java.util.function.Supplier<com.mojang.blaze3d.textures.GpuTexture>)() -> simpleFramebuffer3.getColorAttachment(),
            "MainSampler",
            (java.util.function.Supplier<com.mojang.blaze3d.textures.GpuTexture>)() -> simpleFramebuffer.getColorAttachment()
         ),
         null
      );
      SystemShader.fullscreenQuad(3, af, renderlayer);
   }

   public static void onFloatFloatFloat(float value, float value2, float value3) {
      float f4 = 0.0F;
      float f3 = 0.0F;
      float f2 = 0.0F;
      float f1 = 0.0F;
      float f = 0.0F;
      onFloatFloatFloatFloatFloatFloatFloatFloat(value, value2, f1, f4, f, f2, value3, f3);
   }
}
