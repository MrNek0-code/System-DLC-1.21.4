package client.render;

public class ShaderUniforms {
   // 1.21.11 port: the GlUniform upload helpers are gone (GlUniform lost its setters and
   // ShaderProgramKey/programs are now in-code RenderPipelines); only the ARGB unpack
   // helpers survive - they feed the per-vertex color attributes used by the geometry ports.

   public static float getFloatByInt(int count) {
      return (count >> 8 & 0xFF) / 255.0F;
   }

   public static float getFloatByInt2(int count) {
      return (count & 0xFF) / 255.0F;
   }

   public static float getFloatByInt3(int count) {
      return (count >>> 24 & 0xFF) / 255.0F;
   }

   public static float getFloatByInt4(int count) {
      return (count >> 16 & 0xFF) / 255.0F;
   }
}
