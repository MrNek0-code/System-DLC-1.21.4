package client.render;

import client.api.Hook;
import client.api.HookClass;
import client.concurrent.HandleInvoker;
import client.enums.InjectPoint;
import client.util.IconRenderFlag;
import client.util.ReflectionCache;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderState.LayerRenderState;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;

@HookClass(LayerRenderState.class)
public class ArmorLayerHook {
   private static final long time = ReflectionCache.getLongByClassClass2(LayerRenderState.class, RenderLayer.class);

   @Hook(
      method = "method_65614",
      desc = "(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;III)V",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static void onLayerRenderStateMatrixStackVertexConsumerProviderIntInt2(
      LayerRenderState layerRenderState,
      MatrixStack matrixStack,
      net.minecraft.client.render.command.OrderedRenderCommandQueue orderedRenderCommandQueue,
      int count,
      int count2,
      int count3
   ) {
      if (IconRenderFlag.isFlag() && time != 0L) {
         RenderLayer renderlayer = (RenderLayer)ReflectionCache.getObjectByObjectLong(layerRenderState, time);
         if (renderlayer == null) {
            HandleInvoker.onObjectArray(layerRenderState, matrixStack, orderedRenderCommandQueue, count, count2, count3);
         } else {
            ReflectionCache.onObjectLongObject(layerRenderState, time, SystemDraw.entityTranslucent(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));

            try {
               HandleInvoker.onObjectArray(layerRenderState, matrixStack, orderedRenderCommandQueue, count, count2, count3);
            } finally {
               ReflectionCache.onObjectLongObject(layerRenderState, time, renderlayer);
            }
         }
      } else {
         HandleInvoker.onObjectArray(layerRenderState, matrixStack, orderedRenderCommandQueue, count, count2, count3);
      }
   }
}
