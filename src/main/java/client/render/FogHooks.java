package client.render;

import client.api.Hook;
import client.api.HookClass;
import client.concurrent.HandleInvoker;
import client.enums.InjectPoint;
import client.module.visual.CustomFog;
import client.module.visual.NoRender;
import client.util.UnsafeAccess;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.FogShape;
import net.minecraft.client.render.FogRenderer.FogType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import org.joml.Vector4f;

@HookClass(FogRenderer.class)
public class FogHooks {
   private static final UnsafeAccess<NoRender> unsafeAccess = new UnsafeAccess<>(NoRender.class);
   private static final UnsafeAccess<CustomFog> unsafeAccess2 = new UnsafeAccess<>(CustomFog::getInstance);

   private static float getFloatByFloatFloatFloat(float value, float value2, float value3) {
      return value2 + (value3 - value2) * value;
   }

   private static void onCameraStatusEffectInstance(Camera camera, StatusEffectInstance statusEffectInstance) {
      if (statusEffectInstance != null) {
         if (camera.getFocusedEntity() instanceof LivingEntity livingentity) {
            livingentity.getActiveStatusEffects().put(StatusEffects.DARKNESS, statusEffectInstance);
         }
      }
   }

   private static StatusEffectInstance getStatusEffectInstanceByCamera(Camera camera) {
      NoRender norender = (NoRender)unsafeAccess.getModule2();
      if (norender != null && norender.check3()) {
         if (camera.getFocusedEntity() instanceof LivingEntity livingentity) {
            RegistryEntry registryentry = StatusEffects.DARKNESS;
            return (StatusEffectInstance)livingentity.getActiveStatusEffects().remove(registryentry);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @Hook(
      method = "method_62185",
      desc = "(Lnet/minecraft/class_4184;FLnet/minecraft/class_638;IF)Lorg/joml/Vector4f;",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static Vector4f getVector4fByCameraFloatClientWorldIntFloat(Camera camera, float value, ClientWorld clientWorld, int count, float value2) {
      StatusEffectInstance statuseffectinstance = getStatusEffectInstanceByCamera(camera);

      Vector4f vector4f;
      try {
         vector4f = (Vector4f)HandleInvoker.getObjectByObjectArray2(camera, value, clientWorld, count, value2);
      } finally {
         onCameraStatusEffectInstance(camera, statuseffectinstance);
      }

      CustomFog customfog = (CustomFog)unsafeAccess2.getModule2();
      if (customfog != null && customfog.check3() && !isCameraCustomFog(camera, customfog)) {
         float f = customfog.getFloat4();
         vector4f.x = getFloatByFloatFloatFloat(f, vector4f.x, customfog.getFloat3());
         vector4f.y = getFloatByFloatFloatFloat(f, vector4f.y, customfog.getFloat5());
         vector4f.z = getFloatByFloatFloatFloat(f, vector4f.z, customfog.getFloat());
      }

      return vector4f;
   }

   private static boolean isCameraCustomFog(Camera camera, CustomFog customFog) {
      if (!customFog.check4()) {
         return false;
      } else {
         CameraSubmersionType camerasubmersiontype = camera.getSubmersionType();
         return camerasubmersiontype == CameraSubmersionType.WATER
            || camerasubmersiontype == CameraSubmersionType.LAVA
            || camerasubmersiontype == CameraSubmersionType.POWDER_SNOW;
      }
   }

   @Hook(
      method = "method_3211",
      desc = "(Lnet/minecraft/class_4184;ILnet/minecraft/class_9779;FLnet/minecraft/class_638;)Lorg/joml/Vector4f;",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static Vector4f getFogByCameraIntRenderTickCounterFloatClientWorld(
      Camera camera, int fogTypeIndex, RenderTickCounter renderTickCounter, float value, ClientWorld clientWorld
   ) {
      NoRender norender = (NoRender)unsafeAccess.getModule2();
      if (norender != null && norender.check20()) {
         // 1.21.11: applyFog returns a Vector4f instead of a Fog instance; NoFog pushes the
         // fog distance terms past the far plane.
         return new Vector4f(1.0E9F, 1.0E9F, 1.0E9F, 1.0E9F);
      } else {
         StatusEffectInstance statuseffectinstance = getStatusEffectInstanceByCamera(camera);
         Vector4f vector4f;
         try {
            vector4f = (Vector4f)HandleInvoker.getObjectByObjectArray2(camera, fogTypeIndex, renderTickCounter, value, clientWorld);
         } finally {
            onCameraStatusEffectInstance(camera, statuseffectinstance);
         }
         CustomFog customfog = (CustomFog)unsafeAccess2.getModule2();
         if (customfog != null && customfog.check5() && !isCameraCustomFog(camera, customfog) && vector4f != null) {
            float f1 = customfog.getFloat2();
            float f = Math.min(customfog.getFloat6(), f1 - 0.1F);
            vector4f.x = Math.min(vector4f.x, f);
            vector4f.y = Math.min(vector4f.y, f1);
         }
         return vector4f;
      }
   }
}
