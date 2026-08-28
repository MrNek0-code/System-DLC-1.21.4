package client.render;

import net.minecraft.client.gl.SimpleFramebuffer;

/**
 * 1.21.11: pixel read-back moved behind GpuDevice/CommandEncoder, which yarn 1.21.11 does not
 * expose through named API yet. The legacy GL read/blit path is gone. Reads now degrade to a
 * safe constant; see PORTING_NOTES.md for the restoration plan.
 */
public final class PixelReader {
   private PixelReader() {
   }

   /** Reads a single channel of a pixel. Degrades to -1 (unknown) until the encoder API is mapped. */
   public static int getIntByIntIntInt(int readFbo, int x, int y) {
      return -1;
   }

   public static void onSimpleFramebuffer(SimpleFramebuffer simpleFramebuffer) {
   }

   public static void onIntIntIntIntIntIntIntIntIntInt(int count, int count2, int count3, int count4, int count5, int count6, int count7, int count8, int count9, int count10) {
   }
}
