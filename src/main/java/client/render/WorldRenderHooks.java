package client.render;

import client.api.Hook;
import client.api.HookClass;
import client.concurrent.HandleInvoker;
import client.concurrent.ResourceManagerHooks;
import client.enums.InjectPoint;
import client.module.client.ThemeModule;
import client.module.render.ChunkAnimator;
import client.module.render.PlayerESP;
import client.module.visual.Bloom;
import client.module.visual.CustomFog;
import client.module.visual.MotionBlur;
import client.module.visual.NoRender;
import client.module.visual.Saturation;
import client.module.visual.SkyShader;
import client.util.ModuleDispatcher;
import client.util.ReflectionCache;
import client.util.UnsafeAccess;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.state.WorldBorderRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.world.MoonPhase;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.client.render.WorldBorderRendering;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.util.Handle;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@HookClass(WorldRenderer.class)
public class WorldRenderHooks {
   private static final UnsafeAccess<NoRender> unsafeAccess = new UnsafeAccess<>(NoRender.class);
   private static final UnsafeAccess<ChunkAnimator> unsafeAccess2 = new UnsafeAccess<>(ChunkAnimator.class);
   private static final UnsafeAccess<PlayerESP> unsafeAccess3 = new UnsafeAccess<>(PlayerESP.class);
   private static final UnsafeAccess<SkyShader> unsafeAccess4 = new UnsafeAccess<>(SkyShader::getInstance);
   private static final UnsafeAccess<CustomFog> unsafeAccess5 = new UnsafeAccess<>(CustomFog::getInstance);
   private static final long time = ReflectionCache.getLongByClassClass2(WorldRenderer.class, ClientWorld.class);
   private static final long time2 = ReflectionCache.getLongByClassClassInt(EntityRenderManager.class, boolean.class, 0);
   private static final long time3 = ReflectionCache.getLongByClassClassInt(EntityRenderManager.class, boolean.class, 1);
   private static final WorldRenderContext worldRenderContext = new WorldRenderContext();
   private static final MatrixStack matrixStack = new MatrixStack();
   private static boolean flag;
   private static boolean flag2;
   private static Entity entity;
   private static AbstractClientPlayerEntity abstractClientPlayerEntity;
   private static EntityRenderManager entityRenderManager;
   private static boolean flag3;
   private static boolean flag4;
   private static Framebuffer framebuffer;
   private static Framebuffer framebuffer2;
   private static Framebuffer framebuffer3;
   private static PlayerESP playerESP;
   private static boolean flag5;

   @Hook(
      method = "method_72916",
      "(Lnet/minecraft/class_4587;Lnet/minecraft/class_11658;Lnet/minecraft/class_11661;)V",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererMatrixStackWorldRenderStateOrderedRenderCommandQueueImpl(
      WorldRenderer worldRenderer, MatrixStack matrixStack, WorldRenderState worldRenderState, OrderedRenderCommandQueueImpl orderedRenderCommandQueueImpl
   ) {
      ModuleDispatcher moduledispatcher = UnsafeAccess.getModuleDispatcher();
      if (moduledispatcher != null) {
         try {
            Camera camera = client.module.Feature.mc.gameRenderer.getCamera();
            ClientWorld clientworld = (ClientWorld)ReflectionCache.getObjectByObjectLong(worldRenderer, time);
            WorldRenderContext worldrendercontext = worldRenderContext.getWorldRenderContextByMatrixStackCameraRenderTickCounterClientWorld(
               matrixStack, camera, client.module.Feature.mc.getRenderTickCounter(), clientworld
            );
            moduledispatcher.render2(worldrendercontext);
         } catch (Throwable throwable) {
         }
      }
   }

   @Hook(
      method = "method_3254",
      desc = "()V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isWorldRenderer(WorldRenderer worldRenderer) {
      NoRender norender = (NoRender)unsafeAccess.getModule2();
      if (norender != null && norender.check14()) {
         return false;
      } else {
         // while the ESP outline capture is active our own chain (player_outline blur/blit
         // at the render TAIL) composites the outline - suppress the vanilla blit
         return !PlayerOutlineMaskEffect.isCapturing();
      }
   }

   @Hook(
      method = "method_3270",
      desc = "()Z",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static boolean isWorldRenderer2(WorldRenderer worldRenderer) {
      if (PlayerOutlineMaskEffect.isCapturing()) {
         return true;
      } else {
         Boolean boolean1 = (Boolean)HandleInvoker.getObjectByObjectArray2(worldRenderer);
         return boolean1 == null ? true : boolean1;
      }
   }

   private static boolean check() {
      CustomFog customfog = (CustomFog)unsafeAccess5.getModule2();
      return customfog != null && customfog.check5() && customfog.getFloat2() < 32.0F;
   }

   @Hook(
      method = "method_22710",
      desc = "(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererObjectAllocatorRenderTickCounterBooleanCameraMatrix4fMatrix4fMatrix4fGpuBufferSliceVector4fBoolean(
      WorldRenderer worldRenderer,
      ObjectAllocator objectAllocator,
      RenderTickCounter renderTickCounter,
      boolean flag,
      Camera camera,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      Matrix4f matrix4f3,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2
   ) {
      ModuleDispatcher moduledispatcher = UnsafeAccess.getModuleDispatcher();
      if (moduledispatcher != null) {
         if (ResourceManagerHooks.isFlag3()) {
            try {
               MatrixStack matrixstack = new MatrixStack();
               matrixstack.multiply(camera.getRotation());
               ClientWorld clientworld = (ClientWorld)ReflectionCache.getObjectByObjectLong(worldRenderer, time);
               OverlayFramebuffers.update5();
               WorldRenderContext worldrendercontext = worldRenderContext.getWorldRenderContextByMatrixStackCameraRenderTickCounterClientWorld(
                  matrixstack, camera, renderTickCounter, clientworld
               );
               moduledispatcher.render(worldrendercontext);
               moduledispatcher.render4(worldrendercontext);
            } catch (Throwable throwable) {
            }
         }
      }
   }

   @Hook(
      method = "method_72157",
      desc = "(Lorg/joml/Matrix4fc;DDD)Lnet/minecraft/class_11532;",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererMatrix4fcDoubleDoubleDouble(
      WorldRenderer worldRenderer, org.joml.Matrix4fc matrix4fc, double value, double value2, double value3
   ) {
      ChunkAnimator chunkanimator = (ChunkAnimator)unsafeAccess2.getModule2();
      if (chunkanimator != null) {
         chunkanimator.setFlag();
      }
   }

   @Hook(
      method = "method_22710",
      desc = "(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererObjectAllocatorRenderTickCounterBooleanCameraGameRendererMatrix4fMatrix4f(
      WorldRenderer worldRenderer, ObjectAllocator objectAllocator, RenderTickCounter renderTickCounter, boolean flag, Camera camera, Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f matrix4f3, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean flag2
   ) {
      try {
         PlayerOutlineMaskEffect.endCapture();
      } catch (Throwable throwable6) {
      }

      if (MotionBlur.check3()) {
         try {
            MotionBlur.onFramebuffer(MinecraftClient.getInstance().getFramebuffer());
            MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
         } catch (Throwable throwable5) {
         }
      }

      if (Bloom.isFlag2()) {
         try {
            Bloom.setFramebuffer(MinecraftClient.getInstance().getFramebuffer());
            MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
         } catch (Throwable throwable4) {
         }
      }

      if (Saturation.isFlag2()) {
         try {
            Saturation.setFramebuffer(MinecraftClient.getInstance().getFramebuffer());
            MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
         } catch (Throwable throwable3) {
         }
      }

      try {
         MinecraftClient minecraftclient1 = MinecraftClient.getInstance();
         PlayerESP playeresp = (PlayerESP)unsafeAccess3.getModule2();
         MinecraftClient minecraftclient = minecraftclient1;
         PlayerOutlineMaskEffect.onPlayerESPMinecraftClient(playeresp, minecraftclient);
      } catch (Throwable throwable2) {
      }

      try {
         ThemeModule thememodule = ThemeModule.getThemeModule();
         if (thememodule != null && thememodule.check4()) {
            MipmapCapture.getInt();
         }
      } catch (Throwable throwable1) {
      }

      ModuleDispatcher moduledispatcher = UnsafeAccess.getModuleDispatcher();
      if (moduledispatcher != null) {
         try {
            ClientWorld clientworld = (ClientWorld)ReflectionCache.getObjectByObjectLong(worldRenderer, time);
            WorldRenderContext worldrendercontext = worldRenderContext.getWorldRenderContextByMatrixStackCameraRenderTickCounterClientWorld(
               matrixStack, camera, renderTickCounter, clientworld
            );
            moduledispatcher.render3(worldrendercontext);
         } catch (Throwable throwable) {
         }
      }
   }

   @Hook(
      method = "method_62207",
      desc = "(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V",
      getInjectPoint = InjectPoint.HEAD
   )
   public static void onWorldRendererMatrixStackImmediateCameraRenderTickCounterList2(
      WorldRenderer worldRenderer, MatrixStack matrixStack, Immediate immediate, Camera camera, RenderTickCounter renderTickCounter, List list
   ) {
      if (flag) {
         update();
      }

      PlayerESP playeresp = (PlayerESP)unsafeAccess3.getModule2();
      if (playeresp != null && playeresp.check7()) {
         MinecraftClient minecraftclient = MinecraftClient.getInstance();
         ClientPlayerEntity clientplayerentity = minecraftclient.player;
         if (minecraftclient.world != null && clientplayerentity != null && !minecraftclient.gameRenderer.isRenderingPanorama()) {
            Framebuffer framebufferx = minecraftclient.getFramebuffer();
            boolean flagx = playeresp.check5();
            boolean flag1 = !playeresp.check4();
            if (PlayerOutlineMaskEffect.isFramebufferBooleanBoolean(framebufferx, flag1, flagx)) {
               framebufferx.beginWrite(false);
               abstractClientPlayerEntity = clientplayerentity;
               flag2 = minecraftclient.options.getPerspective() == Perspective.FIRST_PERSON;
               entity = flag2 ? minecraftclient.getCameraEntity() : null;
               entityRenderManager = minecraftclient.getEntityRenderDispatcher();
               framebuffer = framebufferx;
               framebuffer2 = PlayerOutlineMaskEffect.getSimpleFramebufferAsFramebuffer();
               framebuffer3 = PlayerOutlineMaskEffect.getSimpleFramebuffer2AsFramebuffer();
               playerESP = playeresp;
               flag5 = flagx;
               flag3 = UnsafeAccess.unsafe.getBoolean(entityRenderManager, time2);
               flag4 = UnsafeAccess.unsafe.getBoolean(entityRenderManager, time3);
               UnsafeAccess.unsafe.putBoolean(entityRenderManager, time2, false);
               UnsafeAccess.unsafe.putBoolean(entityRenderManager, time3, false);
               flag = framebuffer2 != null;
            }
         }
      }
   }

   @Hook(
      method = "method_62207",
      desc = "(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererMatrixStackImmediateCameraRenderTickCounterList3(
      WorldRenderer worldRenderer, MatrixStack matrixStack, Immediate immediate, Camera camera, RenderTickCounter renderTickCounter, List list
   ) {
      if (flag) {
         update();
      }
   }

   @Hook(
      method = "method_22977",
      desc = "(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;)V",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererEntityDoubleDoubleDoubleFloatMatrixStackVertexConsumerProvider(
      WorldRenderer worldRenderer, Entity entity2, double value, double value2, double value3, float value4, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider
   ) {
      try {
         onEntityDoubleDoubleDoubleFloatMatrixStack(entity2, value, value2, value3, value4, matrixStack);
      } finally {
         DepthState.render(matrixStack);
      }
   }

   private static void update() {
      flag = false;
      if (entityRenderManager != null) {
         UnsafeAccess.unsafe.putBoolean(entityRenderManager, time2, flag3);
         UnsafeAccess.unsafe.putBoolean(entityRenderManager, time3, flag4);
      }

      if (framebuffer != null) {
         PlayerOutlineMaskEffect.onFramebuffer(framebuffer);
      }

      abstractClientPlayerEntity = null;
      entity = null;
      entityRenderManager = null;
      framebuffer = null;
      framebuffer2 = null;
      framebuffer3 = null;
      playerESP = null;
   }

   @Hook(
      method = "method_22990",
      desc = "()Lnet/minecraft/class_276;",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static Framebuffer getFramebufferByWorldRenderer(WorldRenderer worldRenderer) {
      if (FramebufferSwap.isFlag()) {
         Framebuffer framebufferx = FramebufferSwap.getFramebuffer();
         if (framebufferx == null) {
            framebufferx = PlayerOutlineMaskEffect.getSimpleFramebufferAsFramebuffer();
         }

         if (framebufferx != null) {
            return framebufferx;
         }
      }

      return (Framebuffer)HandleInvoker.getObjectByObjectArray2(worldRenderer);
   }

   @Hook(
      target = SkyRendering.class,
      method = "method_62306",
      desc = "(Lnet/minecraft/class_4587;FI)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isSkyRenderingMatrixStackImmediateFloatInt(SkyRendering skyRendering, MatrixStack matrixStack, float value, int count) {
      return unsafeAccess4.getModule2() == null && !check();
   }

   @Hook(
      target = SkyRendering.class,
      method = "method_62305",
      desc = "()V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isSkyRenderingMatrixStack(SkyRendering skyRendering) {
      return unsafeAccess4.getModule2() == null && !check();
   }

   @Hook(
      method = "method_62204",
      desc = "(Lnet/minecraft/class_9909;Lnet/minecraft/class_4063;Lnet/minecraft/class_243;JFIF)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isWorldRendererFrameGraphBuilderMatrix4fMatrix4fCloudRenderModeVec3dFloatIntFloat(
      WorldRenderer worldRenderer, FrameGraphBuilder frameGraphBuilder, CloudRenderMode cloudRenderMode, Vec3d vec3d, long value3, float value, int count, float value2
   ) {
      return unsafeAccess4.getModule2() == null && !check();
   }

   @Hook(
      method = "method_62208",
      desc = "(Lnet/minecraft/class_4587;Lnet/minecraft/class_11658;Lnet/minecraft/class_11661;)V",
      getInjectPoint = InjectPoint.TAIL
   )
   public static void onWorldRendererMatrixStackImmediateImmediateCameraFloat(
      WorldRenderer worldRenderer, MatrixStack matrixStack, WorldRenderState worldRenderState, OrderedRenderCommandQueueImpl orderedRenderCommandQueueImpl
   ) {
      try {
         ChamsRenderHooks.render(matrixStack, client.module.Feature.mc.gameRenderer.getCamera(), client.module.Feature.mc.gameRenderer.getCamera().getLastTickProgress());
      } catch (Throwable throwable) {
      } finally {
         DepthState.render(matrixStack);
      }
   }

   @Hook(
      target = SkyRendering.class,
      method = "method_62307",
      desc = "(Lnet/minecraft/class_4587;FFFLnet/minecraft/class_12131;FF)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isSkyRenderingMatrixStackImmediateFloatIntFloatFloatFog(
      SkyRendering skyRendering, MatrixStack matrixStack, float value, float value2, float value3, MoonPhase moonPhase, float value4, float value5
   ) {
      return unsafeAccess4.getModule2() == null && !check();
   }

   @Hook(
      target = SkyRendering.class,
      method = "method_62302",
      desc = "(I)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isSkyRenderingFloatFloatFloat(SkyRendering skyRendering, int count) {
      SkyShader skyshader = (SkyShader)unsafeAccess4.getModule2();
      if (skyshader != null) {
         skyshader.update11();
         return false;
      } else {
         return !check();
      }
   }

   private static void onEntityDoubleDoubleDoubleFloatMatrixStack(Entity entity2, double value, double value2, double value3, float value4, MatrixStack matrixStack) {
      if (flag) {
         if (entity2 instanceof AbstractClientPlayerEntity abstractclientplayerentity) {
            if (playerESP != null && framebuffer2 != null) {
               if (abstractclientplayerentity != abstractClientPlayerEntity
                  && abstractclientplayerentity.isAlive()
                  && !abstractclientplayerentity.isRemoved()
                  && !abstractclientplayerentity.isSpectator()) {
                  if (!flag2 || abstractclientplayerentity != entity) {
                     boolean flagx = playerESP.isFriend(abstractclientplayerentity);
                     if (!flagx || flag5) {
                        if (playerESP.isPlayerEntity4(abstractclientplayerentity)) {
                           boolean flag1 = flagx && framebuffer3 != null;
                           Framebuffer framebufferx = flag1 ? framebuffer3 : framebuffer2;
                           double d0 = MathHelper.lerp(value4, abstractclientplayerentity.lastRenderX, abstractclientplayerentity.getX());
                           double d1 = MathHelper.lerp(value4, abstractclientplayerentity.lastRenderY, abstractclientplayerentity.getY());
                           double d2 = MathHelper.lerp(value4, abstractclientplayerentity.lastRenderZ, abstractclientplayerentity.getZ());
                           LayeredBufferSource layeredbuffersource = LayeredBufferSource.getInstance();
                           FramebufferSwap.setFramebuffer(framebufferx);
                           framebufferx.beginWrite(false);

                           try {
                              entityRenderManager.render(
                                 abstractclientplayerentity,
                                 d0 - value,
                                 d1 - value2,
                                 d2 - value3,
                                 value4,
                                 matrixStack,
                                 layeredbuffersource,
                                 entityRenderManager.getLight(abstractclientplayerentity, value4)
                              );
                              layeredbuffersource.update();
                              if (flag1) {
                                 PlayerOutlineMaskEffect.setFlag2();
                              } else {
                                 PlayerOutlineMaskEffect.setFlag();
                              }
                           } catch (Throwable throwable) {
                           } finally {
                              FramebufferSwap.update();
                              framebuffer.beginWrite(false);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Hook(
      target = WeatherRendering.class,
      method = "method_62320",
      desc = "(Lnet/minecraft/class_4597;Lnet/minecraft/class_243;Lnet/minecraft/class_12077;)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isWeatherRenderingVertexConsumerProviderVec3dWeatherRenderState(
      WeatherRendering weatherRendering, VertexConsumerProvider vertexConsumerProvider, Vec3d vec3d, WeatherRenderState weatherRenderState
   ) {
      NoRender norender = (NoRender)unsafeAccess.getModule2();
      return norender == null || !norender.check19();
   }

   @Hook(
      target = MinecraftClient.class,
      method = "method_1588",
      desc = "()Z",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean check2() {
      NoRender norender = (NoRender)unsafeAccess.getModule2();
      return norender == null || !norender.check5();
   }

   @Hook(
      target = MinecraftClient.class,
      method = "method_27022",
      desc = "(Lnet/minecraft/class_1297;)Z",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isMinecraftClientEntity(MinecraftClient minecraftClient, Entity entity2) {
      return true;
   }

   @Hook(
      method = "method_3270",
      desc = "()Z",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isWorldRenderer2(WorldRenderer worldRenderer) {
      return true;
   }

   @Hook(
      target = GlUniform.class,
      method = "method_1249",
      desc = "(FFF)V",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static void onGlUniformFloatFloatFloat(GlUniform glUniform, float value, float value2, float value3) {
      ChunkAnimator chunkanimator = (ChunkAnimator)unsafeAccess2.getModule2();
      if (chunkanimator != null) {
         float[] afloat = chunkanimator.getFloatArrayByFloatFloatFloat(value2, value3, value);
         if (afloat != null) {
            HandleInvoker.onObjectArray(glUniform, afloat[0], afloat[1], afloat[2]);
            return;
         }
      }

      HandleInvoker.onObjectArray(glUniform, value, value2, value3);
   }

   @Hook(
      method = "method_3279",
      desc = "()V",
      getInjectPoint = InjectPoint.HEAD
   )
   public static void onWorldRenderer(WorldRenderer worldRenderer) {
      ChunkAnimator chunkanimator = (ChunkAnimator)unsafeAccess2.getModule2();
      if (chunkanimator != null) {
         chunkanimator.update11();
      }
   }

   @Hook(
      method = "method_22710",
      desc = "(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
      getInjectPoint = InjectPoint.HEAD
   )
   public static void onWorldRendererObjectAllocatorRenderTickCounterBooleanCameraGameRendererMatrix4fMatrix4f2(
      WorldRenderer worldRenderer, ObjectAllocator objectAllocator, RenderTickCounter renderTickCounter, boolean flag, Camera camera, Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f matrix4f3, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean flag2
   ) {
      try {
         PlayerOutlineMaskEffect.startCapture(MinecraftClient.getInstance());
      } catch (Throwable throwable3) {
      }

      try {
         Saturation.setObjectAllocator(objectAllocator);
         Bloom.setObjectAllocator(objectAllocator);
         MotionBlur.onMatrix4fObjectAllocatorMatrix4fCamera(matrix4f, objectAllocator, matrix4f2, camera);
      } catch (Throwable throwable2) {
      }

      try {
         ChamsRenderHooks.update();
      } catch (Throwable throwable1) {
      }

      PlayerOutlineMaskEffect.update3();
      ModuleDispatcher moduledispatcher = UnsafeAccess.getModuleDispatcher();
      if (moduledispatcher != null) {
         try {
            moduledispatcher.update5();
         } catch (Throwable throwable) {
         }
      }
   }

   @Hook(
      method = "method_72157",
      desc = "(Lorg/joml/Matrix4fc;DDD)Lnet/minecraft/class_11532;",
      getInjectPoint = InjectPoint.HEAD
   )
   public static void onWorldRendererMatrix4fcDoubleDoubleDouble2(
      WorldRenderer worldRenderer, org.joml.Matrix4fc matrix4fc, double value, double value2, double value3
   ) {
      ChunkAnimator chunkanimator = (ChunkAnimator)unsafeAccess2.getModule2();
      if (chunkanimator != null) {
         chunkanimator.onDoubleDoubleDouble(value3, value, value2);
      }
   }

   @Hook(
      method = "method_72916",
      "(Lnet/minecraft/class_4587;Lnet/minecraft/class_11658;Lnet/minecraft/class_11661;)V",
      getInjectPoint = InjectPoint.HEAD
   )
   public static void onWorldRendererMatrixStackWorldRenderStateOrderedRenderCommandQueueImpl2(
      WorldRenderer worldRenderer, MatrixStack matrixStack, WorldRenderState worldRenderState, OrderedRenderCommandQueueImpl orderedRenderCommandQueueImpl
   ) {
      ModuleDispatcher moduledispatcher = UnsafeAccess.getModuleDispatcher();
      if (moduledispatcher != null) {
         try {
            Camera camera = client.module.Feature.mc.gameRenderer.getCamera();
            ClientWorld clientworld = (ClientWorld)ReflectionCache.getObjectByObjectLong(worldRenderer, time);
            WorldRenderContext worldrendercontext = worldRenderContext.getWorldRenderContextByMatrixStackCameraRenderTickCounterClientWorld(
               matrixStack, camera, client.module.Feature.mc.getRenderTickCounter(), clientworld
            );
            moduledispatcher.render6(worldrendercontext);
         } catch (Throwable throwable) {
         }
      }
   }

   @Hook(
      method = "method_22710",
      desc = "(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
      getInjectPoint = InjectPoint.HEAD
   )
   public static void onWorldRendererObjectAllocatorRenderTickCounterBooleanCameraMatrix4fMatrix4fMatrix4fGpuBufferSliceVector4fBoolean2(
      WorldRenderer worldRenderer,
      ObjectAllocator objectAllocator,
      RenderTickCounter renderTickCounter,
      boolean flag,
      Camera camera,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      Matrix4f matrix4f3,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2
   ) {
      ModuleDispatcher moduledispatcher = UnsafeAccess.getModuleDispatcher();
      if (moduledispatcher != null) {
         try {
            RotationBuffer.onMatrix4fMatrix4f(matrix4f, matrix4f2);
         } catch (Throwable throwable1) {
         }

         try {
            MatrixStack matrixstack = new MatrixStack();
            matrixstack.multiply(camera.getRotation());
            ClientWorld clientworld = (ClientWorld)ReflectionCache.getObjectByObjectLong(worldRenderer, time);
            WorldRenderContext worldrendercontext = worldRenderContext.getWorldRenderContextByMatrixStackCameraRenderTickCounterClientWorld(
               matrixstack, camera, renderTickCounter, clientworld
            );
            moduledispatcher.render5(worldrendercontext);
         } catch (Throwable throwable) {
         }
      }
   }

   @Hook(
      target = net.minecraft.client.gl.ShaderLoader.class,
      method = "method_62941",
      desc = "(Lnet/minecraft/class_2960;Ljava/util/Set;)Lnet/minecraft/class_279;",
      getInjectPoint = InjectPoint.REPLACE
   )
   public static PostEffectProcessor getPostEffectProcessorByShaderLoaderIdentifierSet(net.minecraft.client.gl.ShaderLoader shaderLoader, Identifier identifier, Set set) {
      PostEffectProcessor posteffectprocessor = (PostEffectProcessor)HandleInvoker.getObjectByObjectArray2(shaderLoader, identifier, set);
      if (posteffectprocessor != null && identifier != null && "minecraft".equals(identifier.getNamespace()) && "saturation".equals(identifier.getPath())) {
         try {
            Saturation.onPostEffectProcessor(posteffectprocessor);
         } catch (Throwable throwable) {
         }
      }

      return posteffectprocessor;
   }

   @Hook(
      target = WorldBorderRendering.class,
      method = "method_62322",
      desc = "(Lnet/minecraft/class_12078;Lnet/minecraft/class_243;DD)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isWorldBorderRenderingWorldBorderVec3dDoubleDouble(WorldBorderRendering worldBorderRendering, WorldBorderRenderState worldBorderRenderState, Vec3d vec3d, double value, double value2) {
      NoRender norender = (NoRender)unsafeAccess.getModule2();
      return norender == null || !norender.check22();
   }
}
