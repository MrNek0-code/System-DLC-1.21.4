package client.render;

import client.module.Feature;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;

/**
 * 1.21.11 port: owns an offscreen SimpleFramebuffer compatible with the new GpuTexture model.
 * The legacy GL blit snapshot path (glBlitFramebuffer into the main FBO) no longer exists;
 * copy operations must go through the CommandEncoder once yarn maps it (see PORTING_NOTES.md).
 */
public final class SnapshotFramebuffer {
   private SimpleFramebuffer simpleFramebuffer;

   public SimpleFramebuffer getSimpleFramebuffer() {
      Framebuffer framebuffer = Feature.mc.getFramebuffer();
      if (framebuffer == null) {
         return null;
      } else {
         int i = framebuffer.textureWidth;
         int j = framebuffer.textureHeight;
         if (i > 0 && j > 0) {
            if (this.simpleFramebuffer == null) {
               this.simpleFramebuffer = new SimpleFramebuffer("systemdlc_snapshot", i, j, false);
            } else if (this.simpleFramebuffer.textureWidth != i || this.simpleFramebuffer.textureHeight != j) {
               this.simpleFramebuffer.resize(i, j);
            }

            return this.simpleFramebuffer;
         } else {
            return null;
         }
      }
   }

   public void update() {
      if (this.simpleFramebuffer != null) {
         try {
            this.simpleFramebuffer.delete();
         } catch (Throwable throwable) {
         }

         this.simpleFramebuffer = null;
      }
   }
}
