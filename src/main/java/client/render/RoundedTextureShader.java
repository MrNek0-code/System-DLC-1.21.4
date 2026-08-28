package client.render;

import client.util.MathUtil;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

/**
 * 1.21.11 port: the custom "texture" SDF shader (rounded-corner mask over Sampler0, custom Size/Radius/
 * Smoothness uniforms) is replaced by plain textured quads through the vanilla GUI_TEXTURED pipeline —
 * geometry, UVs, colors and alpha multiplication are 1:1 with the original, only the rounded-corner
 * mask degrades to square corners. Identifier textures cache their RenderLayer; framebuffer textures
 * (item icon cache) build a per-draw layer with a sampler supplier.
 */
public class RoundedTextureShader {
   private static final Identifier FB_TEXTURE_ID = Identifier.of("systemdlcrecovered", "textures/effect/dynamic");
   private static final Map<Identifier, RenderLayer> LAYERS_BY_ID = new HashMap<>();

   public static void onFloatIdentifierFloatFloatFloatMatrix4fFloat(float value, Identifier identifier, float value2, float value3, float value4, Matrix4f matrix4f, float value5) {
      if (identifier != null && !(value <= 0.0F) && !(value5 <= 0.0F)) {
         float f = 0.125F;
         float f1 = 0.125F;
         float f2 = 0.25F;
         float f3 = 0.25F;
         byte b0 = -1;
         onFloatFloatFloatFloatFloatFloatIntFloatFloatMatrix4fIdentifierFloatFloatFloatFloatFloat(
            value4, value, f2, value, f3, value3, b0, value2, value3, matrix4f, identifier, value3, f, f1, value5, value3
         );
         float f4 = 0.625F;
         float f5 = 0.125F;
         float f6 = 0.75F;
         float f7 = 0.25F;
         byte b1 = -1;
         onFloatFloatFloatFloatFloatFloatIntFloatFloatMatrix4fIdentifierFloatFloatFloatFloatFloat(
            value4, value, f6, value, f7, value3, b1, value2, value3, matrix4f, identifier, value3, f4, f5, value5, value3
         );
      }
   }

   public static void onFloatFloatMatrix4fFloatIdentifierFloatFloatFloatInt(
      float value, float value2, Matrix4f matrix4f, float value3, Identifier identifier, float value4, float value5, float value6, int count
   ) {
      float f3 = 1.0F;
      float f2 = 1.0F;
      float f1 = 0.0F;
      float f = 0.0F;
      onFloatFloatFloatFloatFloatFloatIntFloatFloatMatrix4fIdentifierFloatFloatFloatFloatFloat(
         value2, value, f2, value3, f3, value6, count, value5, value6, matrix4f, identifier, value6, f, f1, value4, value6
      );
   }

   /**
    * 1.21.11 port: the old int glId texture handle became the owning framebuffer (its color attachment
    * is a GpuTexture now); binding by raw GL id is no longer possible.
    */
   public static void onFloatSimpleFramebufferFloatFloatFloatFloatFloatFloatFloatFloatFloatFloatFloatFloatMatrix4fFloat(
      float value,
      SimpleFramebuffer framebuffer,
      int count2,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      float value7,
      float value8,
      float value9,
      float value10,
      float value11,
      float value12,
      Matrix4f matrix4f,
      float value13
   ) {
      if (framebuffer != null) {
         RenderLayer layer = RenderLayer.of(
            "systemdlc_fb_texture",
            RenderSetup.builder(RenderPipelines.GUI_TEXTURED)
               .texture("Sampler0", FB_TEXTURE_ID, (Supplier<GpuTexture>)() -> framebuffer.getColorAttachment())
               .build()
         );
         texturedQuad(layer, matrix4f, value2, value, value3, value6, value13, value11, value5, value4, count2, value7);
      }
   }

   public static void onIntIdentifierFloatArrayFloatFloat(int count, Identifier identifier, float[] valueArray, float value, float value2) {
      if (identifier != null && count > 0) {
         BufferBuilder bufferbuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

         for (int b0 = 0; b0 < count; b0 += 6) {
            bufferbuilder.vertex(valueArray[b0], valueArray[b0 + 1], valueArray[b0 + 2]).texture(valueArray[b0 + 3], valueArray[b0 + 4]).color(Float.floatToRawIntBits(valueArray[b0 + 5]));
         }

         BuiltBuffer builtbuffer = bufferbuilder.end();
         if (builtbuffer != null) {
            layerFor(identifier).draw(builtbuffer);
         }
      }
   }

   public static void onFloatMatrix4fFloatFloatFloatFloatFloatIntFloatIdentifierFloatFloatFloat(
      float value,
      Matrix4f matrix4f,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      int count,
      float value7,
      Identifier identifier,
      float value8,
      float value9,
      float value10
   ) {
      onFloatFloatFloatFloatFloatFloatIntFloatFloatMatrix4fIdentifierFloatFloatFloatFloatFloat(
         value9, value5, value7, value6, value10, value, count, value8, value, matrix4f, identifier, value, value4, value3, value2, value
      );
   }

   public static void onFloatFloatFloatFloatFloatFloatIntFloatFloatMatrix4fIdentifierFloatFloatFloatFloatFloat(
      float value,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      int count,
      float value7,
      float value8,
      Matrix4f matrix4f,
      Identifier identifier,
      float value9,
      float value10,
      float value11,
      float value12,
      float value13
   ) {
      if (identifier != null) {
         // original core: x=value, y=value7, w=value2, h=value4, u=value10..value3, v=value11..value5,
         // argb=count, alpha multiplier=value12
         texturedQuad(layerFor(identifier), matrix4f, value, value7, value2, value4, value10, value11, value3, value5, count, value12);
      }
   }

   private static RenderLayer layerFor(Identifier identifier) {
      return LAYERS_BY_ID.computeIfAbsent(
         identifier,
         k -> RenderLayer.of(
            "systemdlc_textured",
            RenderSetup.builder(RenderPipelines.GUI_TEXTURED).texture("Sampler0", k).build()
         )
      );
   }

   private static void texturedQuad(
      RenderLayer layer, Matrix4f matrix4f, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb, float alphaMult
   ) {
      if (!(w <= 0.0F) && !(h <= 0.0F)) {
         int i = MathUtil.getIntByFloatInt2(alphaMult, argb);
         BufferBuilder bufferbuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
         bufferbuilder.vertex(matrix4f, x, y, 0.0F).texture(u0, v0).color(i);
         bufferbuilder.vertex(matrix4f, x, y + h, 0.0F).texture(u0, v1).color(i);
         bufferbuilder.vertex(matrix4f, x + w, y + h, 0.0F).texture(u1, v1).color(i);
         bufferbuilder.vertex(matrix4f, x + w, y, 0.0F).texture(u1, v0).color(i);
         BuiltBuffer builtbuffer = bufferbuilder.end();
         if (builtbuffer != null) {
            layer.draw(builtbuffer);
         }
      }
   }
}
