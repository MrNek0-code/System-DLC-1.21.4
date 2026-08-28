package client.render;

import client.api.Hook;
import client.api.HookClass;
import client.enums.InjectPoint;
import client.util.FramebufferRedirect;
import net.minecraft.client.gl.Framebuffer;

/**
 * 1.21.11: the injection target (Framebuffer#beginWrite / method_1235) no longer exists —
 * framebuffer binding is owned by the RenderPass model now, so this hook is never installed
 * (ClassRedefiner skips missing targets). Kept for structure; always passthrough.
 */
@HookClass(Framebuffer.class)
public class FramebufferBindHook {
   @Hook(
      method = "method_1235",
      desc = "(Z)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isFramebufferBoolean(Framebuffer framebuffer2, boolean flag) {
      return true;
   }
}
