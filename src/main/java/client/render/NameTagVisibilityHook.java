package client.render;

import client.api.Hook;
import client.api.HookClass;
import client.enums.InjectPoint;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;

@HookClass(EntityRenderer.class)
public class NameTagVisibilityHook {
   @Hook(
      method = "method_3926",
      desc = "(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isEntityRendererEntityRenderStateMatrixStackOrderedRenderCommandQueueCameraRenderState(
      EntityRenderer entityRenderer,
      EntityRenderState entityRenderState,
      MatrixStack matrixStack,
      net.minecraft.client.render.command.OrderedRenderCommandQueue orderedRenderCommandQueue,
      CameraRenderState cameraRenderState
   ) {
      return !FramebufferSwap.isFlag();
   }
}
