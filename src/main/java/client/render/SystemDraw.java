package client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/**
 * Central render-pipeline hub for the 1.21.11 port.
 *
 * 1.21.5+ removed the global-shader model (RenderSystem.setShader / BufferRenderer.drawWithGlobalProgram /
 * direct GL state). Everything is now driven by immutable {@link RenderPipeline}s wrapped in
 * {@link RenderLayer}s. This class owns the mod's pipelines and provides the immediate-draw helpers
 * that replace the old BufferRenderer calls.
 */
public final class SystemDraw {
   private SystemDraw() {
   }

   public static final Identifier LINES_ALWAYS_ID = Identifier.of("systemdlcrecovered", "pipeline/lines_always");
   public static final Identifier LINES_LEQUAL_ID = Identifier.of("systemdlcrecovered", "pipeline/lines_lequal");
   public static final Identifier QUADS_ALWAYS_ID = Identifier.of("systemdlcrecovered", "pipeline/quads_always");
   public static final Identifier QUADS_LEQUAL_ID = Identifier.of("systemdlcrecovered", "pipeline/quads_lequal");

   public static final RenderPipeline LINES_ALWAYS = RenderPipeline.builder(RenderPipelines.RENDERTYPE_LINES_SNIPPET)
      .withLocation(LINES_ALWAYS_ID)
      .withVertexFormat(VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.DrawMode.LINES)
      .withDepthTestFunction(DepthTestFunction.ALWAYS)
      .withDepthWrite(false)
      .withCull(false)
      .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA))
      .build();

   public static final RenderPipeline LINES_LEQUAL = RenderPipeline.builder(RenderPipelines.RENDERTYPE_LINES_SNIPPET)
      .withLocation(LINES_LEQUAL_ID)
      .withVertexFormat(VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.DrawMode.LINES)
      .withDepthTestFunction(DepthTestFunction.LEQUAL)
      .withDepthWrite(false)
      .withCull(false)
      .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA))
      .build();

   public static final RenderPipeline QUADS_ALWAYS = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
      .withLocation(QUADS_ALWAYS_ID)
      .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
      .withDepthTestFunction(DepthTestFunction.ALWAYS)
      .withDepthWrite(false)
      .withCull(false)
      .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA))
      .build();

   public static final RenderPipeline QUADS_LEQUAL = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
      .withLocation(QUADS_LEQUAL_ID)
      .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
      .withDepthTestFunction(DepthTestFunction.LEQUAL)
      .withDepthWrite(false)
      .withCull(false)
      .withBlend(new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA))
      .build();

   private static RenderLayer linesAlways;
   private static RenderLayer linesLequal;
   private static RenderLayer quadsAlways;
   private static RenderLayer quadsLequal;

   public static RenderLayer lines(boolean throughWalls) {
      if (throughWalls) {
         if (linesAlways == null) {
            linesAlways = RenderLayer.of("systemdlc_lines_always", RenderSetup.builder(LINES_ALWAYS).build());
         }

         return linesAlways;
      } else {
         if (linesLequal == null) {
            linesLequal = RenderLayer.of("systemdlc_lines_lequal", RenderSetup.builder(LINES_LEQUAL).build());
         }

         return linesLequal;
      }
   }

   public static RenderLayer quads(boolean throughWalls) {
      if (throughWalls) {
         if (quadsAlways == null) {
            quadsAlways = RenderLayer.of("systemdlc_quads_always", RenderSetup.builder(QUADS_ALWAYS).build());
         }

         return quadsAlways;
      } else {
         if (quadsLequal == null) {
            quadsLequal = RenderLayer.of("systemdlc_quads_lequal", RenderSetup.builder(QUADS_LEQUAL).build());
         }

         return quadsLequal;
      }
   }

   /** Replacement for the removed {@code RenderLayer.getEntityTranslucent(Identifier)} factory. */
   public static RenderLayer entityTranslucent(Identifier textureId) {
      return RenderLayer.of(
         "systemdlc_entity_translucent",
         RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT).texture("Sampler0", textureId).build()
      );
   }

   /**
    * 1.21.11 replacement for the old global {@code Framebuffer.beginWrite} redirect: while set, every
    * {@link #drawColored} (and pipeline draws below) render into the given offscreen target instead of
    * the main framebuffer. Set/cleared by BoxGlowEffect around its capture section.
    */
   private static net.minecraft.client.render.OutputTarget redirectTarget;
   private static final java.util.Map<net.minecraft.client.render.OutputTarget, RenderLayer[]> REDIRECT_LAYERS = new java.util.IdentityHashMap<>();

   public static void setRedirectTarget(net.minecraft.client.render.OutputTarget target) {
      redirectTarget = target;
   }

   private static RenderLayer redirectedLayer(boolean throughWalls) {
      RenderLayer[] cache = REDIRECT_LAYERS.computeIfAbsent(redirectTarget, k -> new RenderLayer[2]);
      int idx = throughWalls ? 1 : 0;
      if (cache[idx] == null) {
         RenderPipeline pipeline = throughWalls ? QUADS_ALWAYS : QUADS_LEQUAL;
         cache[idx] = RenderLayer.of(
            "systemdlc_redirect_" + idx,
            RenderSetup.builder(pipeline).outputTarget(redirectTarget).build()
         );
      }

      return cache[idx];
   }

   /** Replacement for the old {@code BufferRenderer.drawWithGlobalProgram(builder.end())}. */
   public static void drawColored(BufferBuilder builder, boolean throughWalls) {
      if (builder == null || !builder.building) {
         return;
      }

      if (redirectTarget != null) {
         BuiltBuffer redirected = builder.end();
         if (redirected != null) {
            redirectedLayer(throughWalls).draw(redirected);
         }

         return;
      }

      VertexFormat.DrawMode drawMode = builder.drawMode;
      BuiltBuffer builtBuffer = builder.end();
      if (builtBuffer == null) {
         return;
      }

      RenderLayer layer = drawMode == VertexFormat.DrawMode.LINES || drawMode == VertexFormat.DrawMode.LINE_STRIP
         || drawMode == VertexFormat.DrawMode.LINE_STRIP
         ? lines(throughWalls)
         : quads(throughWalls);
      layer.draw(builtBuffer);
   }

   /** Draws a box (12 edges) onto the consumer. Replaces the removed VertexRendering.drawBox helpers. */
   public static void drawBox(net.minecraft.client.render.VertexConsumer consumer, org.joml.Matrix4f matrix, double x1, double y1, double z1, double x2, double y2, double z2, float red, float green, float blue, float alpha, float lineWidth) {
      float nx = 1.0F;
      float ny = 0.0F;
      float nz = 0.0F;
      line(consumer, matrix, x1, y1, z1, x2, y1, z1, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x1, y1, z2, x2, y1, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x1, y2, z1, x2, y2, z1, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x1, y2, z2, x2, y2, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      nx = 0.0F;
      ny = 1.0F;
      nz = 0.0F;
      line(consumer, matrix, x1, y1, z1, x1, y2, z1, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x1, y1, z2, x1, y2, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x2, y1, z1, x2, y2, z1, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x2, y1, z2, x2, y2, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      nx = 0.0F;
      ny = 0.0F;
      nz = 1.0F;
      line(consumer, matrix, x1, y1, z1, x1, y1, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x1, y2, z1, x1, y2, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x2, y1, z1, x2, y1, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
      line(consumer, matrix, x2, y2, z1, x2, y2, z2, red, green, blue, alpha, lineWidth, nx, ny, nz);
   }

   private static void line(net.minecraft.client.render.VertexConsumer consumer, org.joml.Matrix4f matrix, double x1, double y1, double z1, double x2, double y2, double z2, float red, float green, float blue, float alpha, float lineWidth, float nx, float ny, float nz) {
      consumer.vertex(matrix, (float)x1, (float)y1, (float)z1).color(red, green, blue, alpha).normal(nx, ny, nz).lineWidth(lineWidth);
      consumer.vertex(matrix, (float)x2, (float)y2, (float)z2).color(red, green, blue, alpha).normal(nx, ny, nz).lineWidth(lineWidth);
   }

   /** Replacement for the removed {@code VertexRendering.drawVector}: a direction line from {@code (x,y,z)} to {@code (x+dx, y+dy, z+dz)}. */
   public static void drawVector(net.minecraft.client.render.VertexConsumer consumer, org.joml.Matrix4f matrix, float x, float y, float z, double dx, double dy, double dz, int argbColor, float lineWidth) {
      float a = (argbColor >> 24 & 0xFF) / 255.0F;
      float r = (argbColor >> 16 & 0xFF) / 255.0F;
      float g = (argbColor >> 8 & 0xFF) / 255.0F;
      float b = (argbColor & 0xFF) / 255.0F;
      float len = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
      float nx = len > 0.001F ? (float)(dx / len) : 1.0F;
      float ny = len > 0.001F ? (float)(dy / len) : 0.0F;
      float nz = len > 0.001F ? (float)(dz / len) : 0.0F;
      line(consumer, matrix, x, y, z, x + dx, y + dy, z + dz, r, g, b, a, lineWidth, nx, ny, nz);
   }
}
