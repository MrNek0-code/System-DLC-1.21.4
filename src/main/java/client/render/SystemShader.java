package client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/**
 * RenderPipeline hub for the mod's custom core shaders (1.21.11 port).
 *
 * Custom uniform blocks of core pipelines are bound via {@code RenderPass.setUniform(name, GpuBufferSlice)},
 * which needs an owned render pass (GpuDevice/CommandEncoder access is not mapped in Yarn 1.21.11).
 * Instead, per-draw shader parameters are baked into the pipeline as {@code withShaderDefine} constants;
 * pipelines are cached per quantized parameter tuple (weight/blur step 0.05 — a handful of variants),
 * which keeps visuals 1:1 (the MSDF math is exact) with negligible pipeline count.
 */
public final class SystemShader {
   private static final Map<String, RenderLayer> MSDF_LAYERS = new HashMap<>();

   private SystemShader() {
   }

   /**
    * MSDF text layer for the mod's font atlas.
    *
    * @param atlasWidth    atlas texture width in pixels (GlyphMetrics value2)
    * @param atlasHeight   atlas texture height in pixels (GlyphMetrics value3)
    * @param distanceRange MSDF distance range (GlyphMetrics value)
    * @param weight        per-draw weight adjustment
    * @param blur          0 = sharp variant, &gt;0 = the "text_blur" glow variant
    * @param texture       supplier of the runtime-uploaded atlas GpuTexture
    */
   public static RenderLayer msdfText(
      float atlasWidth, float atlasHeight, float distanceRange, float weight, float blur, Supplier<GpuTexture> texture
   ) {
      int qWeight = Math.round(weight / 0.05F);
      int qBlur = Math.round(blur / 0.05F);
      String key = (int)atlasWidth + "x" + (int)atlasHeight + ":" + (int)distanceRange + ":" + qWeight + ":" + qBlur;
      RenderLayer layer = MSDF_LAYERS.get(key);
      if (layer == null) {
         RenderPipeline pipeline = RenderPipeline.builder()
            .withLocation(Identifier.of("systemdlcrecovered", "pipeline/msdf_text_" + Math.abs(key.hashCode())))
            .withVertexShader(Identifier.of("systemdlc", "core/msdf_text"))
            .withFragmentShader(Identifier.of("systemdlc", "core/msdf_text"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .withSampler("Sampler0")
            .withShaderDefine("ATLAS_W", atlasWidth)
            .withShaderDefine("ATLAS_H", atlasHeight)
            .withShaderDefine("DISTANCE_RANGE", distanceRange)
            .withShaderDefine("WEIGHT", qWeight * 0.05F)
            .withShaderDefine("BLUR", qBlur * 0.05F)
            .withDepthTestFunction(DepthTestFunction.ALWAYS)
            .withDepthWrite(false)
            .withCull(false)
            .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA))
            .build();
         layer = RenderLayer.of(
            "systemdlc_msdf_text",
            RenderSetup.builder(pipeline)
               .texture("Sampler0", Identifier.of("systemdlc", "textures/effect/msdf_font"), texture)
               .build()
         );
         MSDF_LAYERS.put(key, layer);
      }

      return layer;
   }

   // ------------------------------------------------------------------
   // Sky effect (1.21.11 port of SkyShader's five core programs)
   //
   // The old uniforms (camera basis, colors, time, ...) ride as per-vertex attributes
   // P0..P6 - constant across the 4-vertex quad, so interpolation is exact. The vertex
   // shader is matrix-free (NDC passthrough), which also removes the old projection
   // swap; the fog uniforms were never set from Java and are baked inert in the fsh.
   // ------------------------------------------------------------------
   private static final Map<String, RenderLayer> SKY_LAYERS = new HashMap<>();
   private static final VertexFormatElement[] SKY_PARAMS = new VertexFormatElement[7];
   public static final VertexFormat SKY_FORMAT;

   static {
      VertexFormat.Builder builder = VertexFormat.builder().add("Position", VertexFormatElement.POSITION);

      for (int i = 0; i < SKY_PARAMS.length; i++) {
         // id 10..16 sit above every vanilla element id; GENERIC usage keeps the attribute raw
         SKY_PARAMS[i] = VertexFormatElement.register(10 + i, 4, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, i);
         builder.add("P" + i, SKY_PARAMS[i]);
      }

      SKY_FORMAT = builder.build();
   }

   /** RenderLayer for one sky mode ("sky_nebula", "sky_aurora", "sky_stars", "sky_plasma", "sky_neon"). */
   public static RenderLayer skyLayer(String name) {
      RenderLayer layer = SKY_LAYERS.get(name);
      if (layer == null) {
         RenderPipeline pipeline = RenderPipeline.builder()
            .withLocation(Identifier.of("systemdlcrecovered", "pipeline/" + name))
            .withVertexShader(Identifier.of("systemdlc", "core/sky_screen"))
            .withFragmentShader(Identifier.of("systemdlc", "core/" + name))
            .withVertexFormat(SKY_FORMAT, VertexFormat.DrawMode.QUADS)
            .withDepthTestFunction(DepthTestFunction.ALWAYS)
            .withDepthWrite(false)
            .withCull(false)
            .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA))
            .build();
         layer = RenderLayer.of("systemdlc_" + name, RenderSetup.builder(pipeline).build());
         SKY_LAYERS.put(name, layer);
      }

      return layer;
   }

   /**
    * Writes the 28 attribute floats (P0..P6) of one sky vertex into the current vertex.
    * Layout: P0=(camRight, fov) P1=(camUp, time) P2=(camForward, speed) P3=(color.rgb, alpha)
    * P4=(resolution.xy, scale, intensity) P5=(neonColor2.rgb, 0) P6=(neonColor3.rgb, 0).
    */
   public static void skyParams(BufferBuilder builder, float[] p) {
      for (int i = 0; i < SKY_PARAMS.length; i++) {
         long address = builder.beginElement(SKY_PARAMS[i]);

         for (int j = 0; j < 4; j++) {
            org.lwjgl.system.MemoryUtil.memPutFloat(address + j * 4L, p[i * 4 + j]);
         }
      }
   }

   // ------------------------------------------------------------------
   // World-space sprite effects (1.21.11 port of AttackEffects/JumpCircles/TargetESP)
   //
   // Positions are transformed to clip space on the CPU (view * projection); former
   // uniforms ride as per-vertex attributes P0..P5 exactly like the sky pipelines,
   // but each quad carries its own params (per-entry progress/seed/tint/...).
   // ------------------------------------------------------------------
   private static final Map<String, RenderLayer> SPRITE_LAYERS = new HashMap<>();
   private static final VertexFormatElement[] SPRITE_PARAMS = new VertexFormatElement[6];
   private static final VertexFormat[] SPRITE_FORMATS = new VertexFormat[7];
   private static final VertexFormat[] SPRITE_COLOR_FORMATS = new VertexFormat[7];

   static {
      for (int i = 0; i < SPRITE_PARAMS.length; i++) {
         // ids 20..25 sit above the sky params (10..16) and every vanilla element
         SPRITE_PARAMS[i] = VertexFormatElement.register(20 + i, 4, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, i);
      }
   }

   public static VertexFormat spriteFormat(boolean withColor, int params) {
      VertexFormat[] cache = withColor ? SPRITE_COLOR_FORMATS : SPRITE_FORMATS;
      if (cache[params] == null) {
         VertexFormat.Builder builder = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("UV0", VertexFormatElement.UV);
         if (withColor) {
            builder.add("Color", VertexFormatElement.COLOR);
         }

         for (int i = 0; i < params; i++) {
            builder.add("P" + i, SPRITE_PARAMS[i]);
         }

         cache[params] = builder.build();
      }

      return cache[params];
   }

   /**
    * RenderLayer for a world-space sprite program in systemdlc:core/{name}. When {@code sampler} is
    * non-null the pipeline gets a "SceneSampler" bound to that framebuffer texture (jump_wave style).
    */
   public static RenderLayer spriteLayer(String name, boolean withColor, int params, Supplier<GpuTexture> sampler) {
      String key = name + (withColor ? "+c" : "") + params + (sampler != null ? "+s" : "");
      RenderLayer layer = SPRITE_LAYERS.get(key);
      if (layer == null) {
         RenderPipeline.Builder builder = RenderPipeline.builder()
            .withLocation(Identifier.of("systemdlcrecovered", "pipeline/" + key))
            .withVertexShader(Identifier.of("systemdlc", "core/sprite"))
            .withFragmentShader(Identifier.of("systemdlc", "core/" + name))
            .withVertexFormat(spriteFormat(withColor, params), VertexFormat.DrawMode.QUADS)
            .withDepthTestFunction(DepthTestFunction.ALWAYS)
            .withDepthWrite(false)
            .withCull(false)
            .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA));
         if (sampler != null) {
            builder.withSampler("SceneSampler");
         }

         RenderPipeline pipeline = builder.build();
         RenderSetup.Builder setup = RenderSetup.builder(pipeline);
         if (sampler != null) {
            setup.texture("SceneSampler", Identifier.of("systemdlcrecovered", "textures/effect/snapshot"), sampler);
         }

         layer = RenderLayer.of("systemdlc_" + key, setup.build());
         SPRITE_LAYERS.put(key, layer);
      }

      return layer;
   }

   /** Writes {@code count} vec4 param attributes (values packed 4 floats per attribute). */
   public static void writeParams(BufferBuilder builder, int count, float[] p) {
      for (int i = 0; i < count; i++) {
         long address = builder.beginElement(SPRITE_PARAMS[i]);

         for (int j = 0; j < 4; j++) {
            org.lwjgl.system.MemoryUtil.memPutFloat(address + j * 4L, p[i * 4 + j]);
         }
      }
   }

   /** view -> clip matrix (projection taken from the live game renderer). */
   public static org.joml.Matrix4f toClip(org.joml.Matrix4f view) {
      net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
      return new org.joml.Matrix4f(client.gameRenderer.getProjectionMatrix(1.0F)).mul(view);
   }

   // ------------------------------------------------------------------
   // Fullscreen framebuffer passes (1.21.11 port of BlurEffect/BoxGlow/PlayerOutline)
   //
   // The old beginWrite/addSamplerTexture model became RenderSetup.texture(supplier) +
   // outputTarget(OutputTarget). Pipelines are cached per name (compilation is keyed by
   // pipeline instance); the RenderLayer wrapper is cheap enough to build per pass since
   // samplers and the output target change between passes. Post passes do not blend.
   // ------------------------------------------------------------------
   private static final Map<String, RenderPipeline> FB_PIPELINES = new HashMap<>();

   public static RenderLayer fbPass(
      String name, int params, Map<String, Supplier<GpuTexture>> samplers, net.minecraft.client.render.OutputTarget target
   ) {
      RenderPipeline pipeline = FB_PIPELINES.get(name);
      if (pipeline == null) {
         RenderPipeline.Builder builder = RenderPipeline.builder()
            .withLocation(Identifier.of("systemdlcrecovered", "pipeline/fb_" + name))
            .withVertexShader(Identifier.of("systemdlc", "core/sprite"))
            .withFragmentShader(Identifier.of("systemdlc", "core/" + name))
            .withVertexFormat(spriteFormat(false, params), VertexFormat.DrawMode.QUADS)
            .withDepthTestFunction(DepthTestFunction.ALWAYS)
            .withDepthWrite(false)
            .withCull(false)
            .withBlend(new BlendFunction(SourceFactor.ONE, DestFactor.ZERO));

         for (String sampler : samplers.keySet()) {
            builder.withSampler(sampler);
         }

         pipeline = builder.build();
         FB_PIPELINES.put(name, pipeline);
      }

      RenderSetup.Builder setup = RenderSetup.builder(pipeline);
      Identifier fallback = Identifier.of("systemdlcrecovered", "textures/effect/fb");

      for (Map.Entry<String, Supplier<GpuTexture>> entry : samplers.entrySet()) {
         setup.texture(entry.getKey(), fallback, entry.getValue());
      }

      if (target != null) {
         setup.outputTarget(target);
      }

      return RenderLayer.of("systemdlc_fb_" + name, setup.build());
   }

   /** Draws a fullscreen quad (NDC -1..1, UV 0..1) with the given params through the layer. */
   public static void fullscreenQuad(int params, float[] p, RenderLayer layer) {
      BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, spriteFormat(false, params));
      builder.vertex(-1.0F, -1.0F, 0.0F).texture(0.0F, 0.0F);
      if (params > 0) {
         writeParams(builder, params, p);
      }

      builder.vertex(1.0F, -1.0F, 0.0F).texture(1.0F, 0.0F);
      if (params > 0) {
         writeParams(builder, params, p);
      }

      builder.vertex(1.0F, 1.0F, 0.0F).texture(1.0F, 1.0F);
      if (params > 0) {
         writeParams(builder, params, p);
      }

      builder.vertex(-1.0F, 1.0F, 0.0F).texture(0.0F, 1.0F);
      if (params > 0) {
         writeParams(builder, params, p);
      }

      BuiltBuffer buffer = builder.end();
      if (buffer != null) {
         layer.draw(buffer);
      }
   }
}



