package client.render;

import client.module.render.PlayerESP;
import client.setting.ColorSetting;
import com.mojang.blaze3d.textures.GpuTexture;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;

/**
 * 1.21.11 port: the 1.21.4 mask capture (REPLACE WorldRenderer.getFramebuffer + Unsafe flips of
 * two EntityRenderManager booleans + per-entity re-render through LayeredBufferSource) died with
 * method_22977/62207/22990. The replacement rides the VANILLA entity-outline system, which is
 * fully alive in 1.21.11:
 *
 *  - WorldRenderer.render HEAD: targeted players get setGlowing(true) (startCapture); vanilla
 *    routes them through BufferBuilderStorage.getOutlineVertexConsumers() into its
 *    entityOutlineFramebuffer; restore at TAIL (endCapture).
 *  - WorldRenderer.canDrawEntityOutlines is forced true while capturing (see WorldRenderHooks)
 *    so the routing works regardless of the video option.
 *  - WorldRenderer.drawEntityOutlinesFramebuffer is cancelled while capturing; instead this
 *    chain composites the outline: blur H/V at half res (player_outline_blur, 2 params) and the
 *    gradient/flame blit into the main framebuffer (player_outline_blit, 5 params = the 17
 *    former uniforms).
 *
 * The vanilla mask is alpha-only for our purposes (the blit recolors via params), so the vanilla
 * team color never shows. Degrade vs 1.21.4: a single mask - friends glow with the main color
 * (the separate "friends" color pass needs a second mask capture).
 */
public final class PlayerOutlineMaskEffect {
   private static SimpleFramebuffer simpleFramebuffer3;
   private static SimpleFramebuffer simpleFramebuffer4;
   private static OutputTarget blurTargetA;
   private static OutputTarget blurTargetB;
   private static final long time = System.nanoTime();
   private static final client.util.UnsafeAccess<PlayerESP> unsafeAccess = new client.util.UnsafeAccess<>(PlayerESP.class);
   private static final List<AbstractClientPlayerEntity> glowing = new ArrayList<>();
   private static final List<Boolean> glowingPrev = new ArrayList<>();
   private static boolean capturing;
   private static Field outlineFramebufferField;

   private PlayerOutlineMaskEffect() {
   }

   public static void update() {
      if (simpleFramebuffer3 != null) {
         simpleFramebuffer3.delete();
         simpleFramebuffer3 = null;
      }

      if (simpleFramebuffer4 != null) {
         simpleFramebuffer4.delete();
         simpleFramebuffer4 = null;
      }

      blurTargetA = null;
      blurTargetB = null;
   }

   public static void setFlag() {
   }

   public static void setFlag2() {
   }

   public static Framebuffer getSimpleFramebuffer2AsFramebuffer() {
      return null;
   }

   public static Framebuffer getSimpleFramebufferAsFramebuffer() {
      return null;
   }

   public static void update3() {
   }

   public static boolean isFramebufferBooleanBoolean(Framebuffer framebuffer2, boolean flag, boolean flag2) {
      return false;
   }

   public static void onFramebuffer(Framebuffer framebuffer) {
   }

   public static boolean isCapturing() {
      return capturing;
   }

   /** Marks ESP targets as glowing for this frame; call at WorldRenderer.render HEAD. */
   public static void startCapture(MinecraftClient minecraftClient) {
      endCapture();
      capturing = false;
      PlayerESP playeresp = (PlayerESP)unsafeAccess.getModule2();
      if (playeresp == null || !playeresp.check7()) {
         return;
      }

      if (minecraftClient != null
         && minecraftClient.player != null
         && minecraftClient.world != null
         && !minecraftClient.gameRenderer.isRenderingPanorama()
         && minecraftClient.worldRenderer != null
         && getOutlineFramebuffer(minecraftClient) != null
      ) {
         boolean flag = minecraftClient.options.getPerspective() == Perspective.FIRST_PERSON;
         Entity entity = flag ? minecraftClient.getCameraEntity() : null;

         for (AbstractClientPlayerEntity abstractclientplayerentity : minecraftClient.world.getPlayers()) {
            if (abstractclientplayerentity == minecraftClient.player
               || !abstractclientplayerentity.isAlive()
               || abstractclientplayerentity.isRemoved()
               || abstractclientplayerentity.isSpectator()
            ) {
               continue;
            }

            if (entity != null && abstractclientplayerentity == entity) {
               continue;
            }

            boolean flagx = playeresp.isFriend(abstractclientplayerentity);
            if (flagx && !playeresp.check5()) {
               continue;
            }

            if (!playeresp.isPlayerEntity4(abstractclientplayerentity)) {
               continue;
            }

            glowing.add(abstractclientplayerentity);
            glowingPrev.add(abstractclientplayerentity.isGlowing());
            abstractclientplayerentity.setGlowing(true);
            capturing = true;
         }
      }
   }

   /** Restores the glowing flags; call at WorldRenderer.render TAIL (before the post chain). */
   public static void endCapture() {
      for (int i = 0; i < glowing.size(); i++) {
         AbstractClientPlayerEntity abstractclientplayerentity = glowing.get(i);

         try {
            if (abstractclientplayerentity != null && !abstractclientplayerentity.isRemoved()) {
               abstractclientplayerentity.setGlowing(glowingPrev.get(i));
            }
         } catch (Throwable throwable) {
         }
      }

      glowing.clear();
      glowingPrev.clear();
   }

   private static Framebuffer getOutlineFramebuffer(MinecraftClient minecraftClient) {
      try {
         if (outlineFramebufferField == null) {
            try {
               outlineFramebufferField = WorldRenderer.class.getDeclaredField("field_53080");
            } catch (Throwable throwable) {
               outlineFramebufferField = WorldRenderer.class.getDeclaredField("entityOutlineFramebuffer");
            }

            outlineFramebufferField.setAccessible(true);
         }

         return (Framebuffer)outlineFramebufferField.get(minecraftClient.worldRenderer);
      } catch (Throwable throwable1) {
         return null;
      }
   }

   /** Post chain: outline mask -> blur H (half res) -> blur V -> gradient blit into main. */
   public static void onPlayerESPMinecraftClient(PlayerESP playerESP, MinecraftClient minecraftClient) {
      if (!capturing || playerESP == null || minecraftClient == null || minecraftClient.worldRenderer == null) {
         return;
      }

      Framebuffer framebuffer = getOutlineFramebuffer(minecraftClient);
      if (framebuffer == null || framebuffer.getColorAttachment() == null) {
         return;
      }

      int i = Math.max(1, framebuffer.textureWidth / 2);
      int j = Math.max(1, framebuffer.textureHeight / 2);
      if (simpleFramebuffer3 == null) {
         simpleFramebuffer3 = new SimpleFramebuffer("systemdlc_outline_mask", i, j, false);
         blurTargetA = null;
      } else if (simpleFramebuffer3.textureWidth != i || simpleFramebuffer3.textureHeight != j) {
         simpleFramebuffer3.resize(i, j);
         blurTargetA = null;
      }

      if (simpleFramebuffer4 == null) {
         simpleFramebuffer4 = new SimpleFramebuffer("systemdlc_outline_mask2", i, j, false);
         blurTargetB = null;
      } else if (simpleFramebuffer4.textureWidth != i || simpleFramebuffer4.textureHeight != j) {
         simpleFramebuffer4.resize(i, j);
         blurTargetB = null;
      }

      if (blurTargetA == null) {
         blurTargetA = new OutputTarget("systemdlc_outline_blur_a", () -> simpleFramebuffer3);
      }

      if (blurTargetB == null) {
         blurTargetB = new OutputTarget("systemdlc_outline_blur_b", () -> simpleFramebuffer4);
      }

      boolean flag2x = playerESP.check6();
      float f1 = (float)playerESP.getDouble3();
      if (flag2x) {
         f1 *= playerESP.getFloat();
      }

      float f2 = (float)playerESP.getDouble2();
      float f = (float)playerESP.getDouble();
      boolean flag3 = playerESP.check3();
      ColorSetting colorsetting = playerESP.getColorZalivkiSilueta();
      ColorSetting colorsetting1 = playerESP.getColorSvecheniya();
      ColorSetting colorsetting2 = flag3 ? playerESP.getVtoroyColor() : null;
      Framebuffer srcMask = framebuffer;
      SimpleFramebuffer blurA = simpleFramebuffer3;
      SimpleFramebuffer blurB = simpleFramebuffer4;

      // blur H: mask -> blurA
      RenderLayer renderlayer = SystemShader.fbPass(
         "player_outline_blur",
         2,
         Map.of("MaskSampler", (Supplier<GpuTexture>)() -> srcMask.getColorAttachment()),
         blurTargetA
      );
      SystemShader.fullscreenQuad(2, new float[]{1.0F, 0.0F, f1 / 2.0F, 0.0F, i, j, 0.0F, 0.0F}, renderlayer);
      // blur V: blurA -> blurB
      renderlayer = SystemShader.fbPass(
         "player_outline_blur",
         2,
         Map.of("MaskSampler", (Supplier<GpuTexture>)() -> blurA.getColorAttachment()),
         blurTargetB
      );
      SystemShader.fullscreenQuad(2, new float[]{0.0F, 1.0F, f1 / 2.0F, 0.0F, i, j, 0.0F, 0.0F}, renderlayer);
      // blit: blurB + mask -> main
      renderlayer = SystemShader.fbPass(
         "player_outline_blit",
         5,
         Map.of(
            "BlurSampler",
            (Supplier<GpuTexture>)() -> blurB.getColorAttachment(),
            "MaskSampler",
            (Supplier<GpuTexture>)() -> srcMask.getColorAttachment()
         ),
         null
      );
      float[] afloat = new float[]{
         colorsetting1.getValue() * 0.003921569F,
         colorsetting1.getValue2() * 0.003921569F,
         colorsetting1.getValue3() * 0.003921569F,
         colorsetting1.getValue4() * 0.003921569F,
         colorsetting2 != null ? colorsetting2.getValue() * 0.003921569F : 0.0F,
         colorsetting2 != null ? colorsetting2.getValue2() * 0.003921569F : 0.0F,
         colorsetting2 != null ? colorsetting2.getValue3() * 0.003921569F : 0.0F,
         colorsetting2 != null ? colorsetting2.getValue4() * 0.003921569F : 0.0F,
         colorsetting.getValue() * 0.003921569F,
         colorsetting.getValue2() * 0.003921569F,
         colorsetting.getValue3() * 0.003921569F,
         1.0F,
         f2,
         flag2x ? playerESP.getFloat3() : 0.0F,
         (float)(System.nanoTime() - time) / 1.0E9F,
         f,
         flag3 ? playerESP.getFloat2() : 0.0F,
         0.0F,
         0.0F,
         0.0F
      };
      SystemShader.fullscreenQuad(5, afloat, renderlayer);
   }
}
