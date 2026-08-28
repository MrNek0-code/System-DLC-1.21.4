package client.render;

import client.module.Feature;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.GlTexture;
import org.lwjgl.opengl.GL30;

public final class MipmapCapture {
   private static final int value = 4;
   private static SimpleFramebuffer simpleFramebuffer;
   private static int value2 = 0;
   private static int value3 = 0;
   private static boolean flag = true;
   private static boolean flag2 = true;
   private static long time = 0L;
   private static OutputTarget copyTarget;

   private MipmapCapture() {
   }

   public static void update() {
      if (flag2 && simpleFramebuffer != null) {
         try {
            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(((GlTexture)simpleFramebuffer.getColorAttachment()).getGlId());
            GlStateManager._texParameter(3553, 33085, 4);
            GL30.glGenerateMipmap(3553);
            GlStateManager._texParameter(3553, 10241, 9987);
            GlStateManager._bindTexture(0);
            flag2 = false;
         } catch (Throwable throwable) {
         }
      }
   }

   public static int getInt() {
      try {
         Framebuffer framebuffer = Feature.mc.getFramebuffer();
         if (framebuffer == null) {
            return 0;
         } else {
            int i = framebuffer.textureWidth;
            int j = framebuffer.textureHeight;
            if (i > 0 && j > 0) {
               boolean flagx = false;
               if (simpleFramebuffer == null) {
                  simpleFramebuffer = new SimpleFramebuffer("systemdlc_mipmap", i, j, false);
                  onSimpleFramebuffer(simpleFramebuffer);
                  value2 = i;
                  value3 = j;
                  flagx = true;
               } else if (value2 != i || value3 != j) {
                  simpleFramebuffer.resize(i, j);
                  onSimpleFramebuffer(simpleFramebuffer);
                  value2 = i;
                  value3 = j;
                  flagx = true;
               }

               if (flag || flagx) {
                  // 1.21.11 port: beginWrite/Framebuffer.draw(II) are gone - blit main ->
                  // capture buffer through a fullscreen fb_copy pass bound to an OutputTarget.
                  if (copyTarget == null) {
                     copyTarget = new OutputTarget("systemdlc_mipmap", () -> simpleFramebuffer);
                  }

                  Framebuffer src = framebuffer;
                  RenderLayer renderlayer = SystemShader.fbPass(
                     "fb_copy",
                     0,
                     Map.of("Sampler0", (Supplier<GpuTexture>)() -> src.getColorAttachment()),
                     copyTarget
                  );
                  SystemShader.fullscreenQuad(0, null, renderlayer);
                  flag = false;
                  flag2 = true;
               }

               return ((GlTexture)simpleFramebuffer.getColorAttachment()).getGlId();
            } else {
               return 0;
            }
         }
      } catch (Throwable throwable) {
         return 0;
      }
   }

   private static void onSimpleFramebuffer(SimpleFramebuffer simpleFramebuffer) {
      PixelReader.onSimpleFramebuffer(simpleFramebuffer);
   }

   public static long getTime() {
      return time;
   }

   public static void update2() {
      flag = true;
      time++;
   }
}
