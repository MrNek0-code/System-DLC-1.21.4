package client.render;

import b.Boot;
import client.concurrent.ResourceManagerHooks;
import client.module.Feature;
import client.module.client.StreamBypass;
import client.util.WindowUtil;
import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.util.Window;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.opengl.GL20;

public final class OverlayFramebuffers extends Feature {
   private static SimpleFramebuffer simpleFramebuffer;
   private static SimpleFramebuffer simpleFramebuffer2;
   private static final SimpleFramebuffer[] simpleFramebufferArray = new SimpleFramebuffer[2];
   private static int value235;
   private static int value236;
   private static int value237;
   private static Framebuffer framebuffer;
   private static Framebuffer framebuffer2;
   private static final Matrix4f matrix4f = new Matrix4f();
   private static final Matrix4f matrix4f2 = new Matrix4f();
   private static ProjectionType projectionType;
   private static boolean flag;

   private OverlayFramebuffers() {
   }

   public static void update() {
      framebuffer = null;
      framebuffer2 = null;

      for (int i = 0; i < simpleFramebufferArray.length; i++) {
         simpleFramebufferArray[i] = getSimpleFramebufferBySimpleFramebuffer(simpleFramebufferArray[i]);
      }

      simpleFramebuffer = getSimpleFramebufferBySimpleFramebuffer(simpleFramebuffer);
      simpleFramebuffer2 = getSimpleFramebufferBySimpleFramebuffer(simpleFramebuffer2);
      value236 = 0;
      value237 = 0;
   }

   public static Framebuffer getFramebuffer2() {
      return framebuffer2;
   }

   public static void update2() {
      GL20.glBlendEquationSeparate(32774, 32776);
   }

   public static void update3() {
      GL20.glBlendEquationSeparate(32774, 32774);
   }

   private static Framebuffer getFramebuffer() {
      if (simpleFramebuffer2 != null && simpleFramebuffer2.textureWidth == value236 && simpleFramebuffer2.textureHeight == value237) {
         return simpleFramebuffer2;
      } else {
         try {
            if (simpleFramebuffer2 == null) {
               simpleFramebuffer2 = new SimpleFramebuffer("systemdlc_overlay", value236, value237, true);
// 1.21.11: setClearColor removed - SimpleFramebuffer starts cleared
            } else {
               simpleFramebuffer2.resize(value236, value237);
            }
         } catch (Throwable throwable) {
            simpleFramebuffer2 = null;
         }

         return simpleFramebuffer2;
      }
   }

   public static void update4() {
      if (StreamBypass.getStreamBypass() != null) {
         Window window = mc.getWindow();
         if (window != null) {
            int i = window.getFramebufferWidth();
            int j = window.getFramebufferHeight();
            if (i > 0 && j > 0) {
               if (window.getScaledWidth() > 0 && window.getScaledHeight() > 0) {
                  if (ResourceManagerHooks.isFlag3()) {
                     if (mc.getOverlay() == null) {
                        WindowUtil.setWindow(window);
                        if (Boot.sbCreate(GLFWNativeWin32.glfwGetWin32Window(window.getHandle()))) {
                           Framebuffer framebufferx = getFramebufferByIntInt(i, j);
                           if (framebufferx != null) {
                              try {
                                 onFramebufferWindow(framebufferx, window);
                                 if (Boot.sbBeginFrame()) {
                                    onIntInt(i, j);
                                 }

                                 if (StreamBypass.isFlag2()) {
                                    onFramebufferIntInt(framebufferx, i, j);
                                 }
                              } catch (Throwable throwable1) {
                              } finally {
                                 try {
// 1.21.11: Framebuffer.endWrite removed
                                 } catch (Throwable throwable) {
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void onInt(int count) {
      Window window = mc.getWindow();
      float f = window.getScaledWidth();
      float f1 = window.getScaledHeight();
      update3();
      BufferBuilder bufferbuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
      bufferbuilder.vertex(0.0F, 0.0F, 0.0F).texture(0.0F, 1.0F);
      bufferbuilder.vertex(0.0F, f1, 0.0F).texture(0.0F, 0.0F);
      bufferbuilder.vertex(f, f1, 0.0F).texture(1.0F, 0.0F);
      bufferbuilder.vertex(f, 0.0F, 0.0F).texture(1.0F, 1.0F);
      SystemDraw.drawColored(bufferbuilder, true);
      update2();
   }

   public static void onScreenDrawContextIntIntFloat(Screen screen2, DrawContext drawContext, int count, int count2, float value) {
      if (simpleFramebuffer != null && screen2 != null) {
         Framebuffer framebufferx = getFramebuffer();
         if (framebufferx != null) {
            Framebuffer framebuffer1 = framebuffer;

            try {
// 1.21.11: clear/beginWrite removed - the screen renders to the current target
               framebuffer = framebufferx;
               screen2.render(drawContext, count, count2, value);
               drawContext.draw();
            } catch (Throwable throwable1) {
            } finally {
               framebuffer = framebuffer1;
            }

            try {
// 1.21.11: Framebuffer.beginWrite/endWrite removed (GpuTexture era) - the StreamBypass
// native overlay cannot capture the frame without a command encoder.
// onInt(framebufferx.getColorAttachment());
            } catch (Throwable throwable) {
            }
         }
      }
   }

   private static void onMatrix4fStack(Matrix4fStack matrix4fStack) {
if (flag && projectionType != null) {
// 1.21.11: RenderSystem.setProjectionMatrix now takes a GpuBufferSlice and the global
// model-view stack is gone; the StreamBypass projection restore degrades to a no-op.
try {
StreamBypass.update12();
         } catch (Throwable throwable) {
         }
      }
   }

   private static SimpleFramebuffer getSimpleFramebufferBySimpleFramebuffer(SimpleFramebuffer simpleFramebuffer) {
      if (simpleFramebuffer != null) {
         try {
            simpleFramebuffer.delete();
         } catch (Throwable throwable) {
         }
      }

      return null;
   }

   private static void onFramebufferIntInt(Framebuffer framebuffer, int count, int count2) {
// 1.21.11: backup/restoreProjectionMatrix + model-view stack removed; the overlay blit
// quad is drawn with the current global state instead of a swapped ortho projection.
update3();
BufferBuilder bufferbuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
bufferbuilder.vertex(0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F);
bufferbuilder.vertex(1.0F, 0.0F, 0.0F).texture(1.0F, 0.0F);
bufferbuilder.vertex(1.0F, 1.0F, 0.0F).texture(1.0F, 1.0F);
bufferbuilder.vertex(0.0F, 1.0F, 0.0F).texture(0.0F, 1.0F);
SystemDraw.drawColored(bufferbuilder, true);
   }

   public static Framebuffer getFramebuffer3() {
      return framebuffer;
   }

   private static void onIntInt(int count, int count2) {
      SimpleFramebuffer simpleframebuffer = getSimpleFramebufferByIntIntInt(value235, count, count2);
      if (simpleframebuffer != null) {
         value235 = (value235 + 1) % simpleFramebufferArray.length;
         // 1.21.11: beginWrite + Framebuffer.draw(II) removed - the frame copy into the
         // publish buffer needs a command encoder (Tier-1); sbPublish still receives the texture.
         Boot.sbPublish(simpleframebuffer.getColorAttachment(), 0L);
      }
   }

   private static SimpleFramebuffer getSimpleFramebufferByIntIntInt(int count, int count2, int count3) {
      SimpleFramebuffer simpleframebuffer = simpleFramebufferArray[count];
      if (simpleframebuffer != null && simpleframebuffer.textureWidth == count2 && simpleframebuffer.textureHeight == count3) {
         return simpleframebuffer;
      } else {
         try {
            if (simpleframebuffer == null) {
               simpleframebuffer = new SimpleFramebuffer("systemdlc_overlay2", count2, count3, false);
               // 1.21.11: setClearColor removed
            } else {
               simpleframebuffer.resize(count2, count3);
            }
         } catch (Throwable throwable) {
            simpleframebuffer = null;
         }

         simpleFramebufferArray[count] = simpleframebuffer;
         return simpleframebuffer;
      }
   }

   public static void update5() {
      if (StreamBypass.getStreamBypass() != null) {
// 1.21.11: projection/model-view getters removed; captured matrices stay identity.
projectionType = ProjectionType.PERSPECTIVE;
flag = true;
      }
   }

   private static Framebuffer getFramebufferByIntInt(int count, int count2) {
      if (simpleFramebuffer != null && value236 == count && value237 == count2) {
         return simpleFramebuffer;
      } else {
         try {
            if (simpleFramebuffer == null) {
               simpleFramebuffer = new SimpleFramebuffer("systemdlc_overlay3", count, count2, true);
// 1.21.11: setClearColor removed - SimpleFramebuffer starts cleared
            } else {
               simpleFramebuffer.resize(count, count2);
            }
         } catch (Throwable throwable) {
            simpleFramebuffer = getSimpleFramebufferBySimpleFramebuffer(simpleFramebuffer);
            return null;
         }

         value236 = count;
         value237 = count2;
         return simpleFramebuffer;
      }
   }

   private static void onFramebufferWindow(Framebuffer framebuffer3, Window window) {
StreamBypass.setFlag2();
// 1.21.11: clear/beginWrite/setTexFilter + projection/model-view stack swapping are all
// removed in the GpuTexture era. The StreamBypass GUI pass renders with the current global
// state (no ortho swap, no filter toggling); frame capture needs an encoder (Tier-1).
try {
update2();
framebuffer2 = mc.getFramebuffer();
framebuffer = framebuffer3;

try {
onMatrix4fStack(null);
StreamBypass.update11();
} finally {
framebuffer = null;
framebuffer2 = null;
}
} finally {
update3();
}
   }
}
