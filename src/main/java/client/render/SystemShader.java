package client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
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
}
