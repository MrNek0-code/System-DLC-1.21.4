package client.render;

import org.joml.Matrix4f;

public class ShapeShader {
   public static final int value = 0;
   // 1.21.11 port: the SDF shape shaders (rect/liquidglass_rect/gradient/colorbox/huestrip/ring)
   // were replaced by geometry tessellation in SystemShapes; per-draw uniforms are not reachable
   // for custom core pipelines in the RenderPass era.
   private static int value2 = 0;
   private static long time = 0L;
   private static float value3 = 0.0F;

   public static void update() {
      if (value2 != 0) {
         if (--value2 == 0) {
         }
      }
   }

   public static int getIntByIntIntIntInt(int count, int count2, int count3, int count4) {
      return getIntByInt(count4) << 24 | getIntByInt(count2) << 16 | getIntByInt(count) << 8 | getIntByInt(count3);
   }

   public static int getIntByIntIntFloatInt(int count, int count2, float value, int count3) {
      int i = Math.round(getFloatByFloat(value) * 255.0F);
      return getIntByIntIntIntInt(count2, count, count3, i);
   }

   public static int getIntByIntFloat(int count, float value) {
      int i = Math.round((count >>> 24 & 0xFF) * getFloatByFloat(value));
      return count & 16777215 | i << 24;
   }

   private static int getIntByInt(int count) {
      return Math.clamp((long)count, 0, 255);
   }

   public static void onFloatIntFloatFloatFloatFloatFloatIntMatrix4f(
      int count, float value, float value2, float value3, float value4, float value5, float value6, float value7, Matrix4f matrix4f, float value8
   ) {
      if (!(value7 <= 0.0F) && !(value4 <= 0.0F) && !(value3 <= 0.0F) && !(getFloatByIntFloat(count, value6) <= 0.0F)) {
         float thickness = Math.min(value4, value7 * 0.5F);
         SystemShapes.ring(matrix4f, value5 + value7 * 0.5F, value + value7 * 0.5F, value7 * 0.5F, thickness, Math.clamp(value3, 0.0F, 1.0F), count, value6);
      }
   }

   private static float getFloatByIntFloat(int count, float value) {
      return ShaderUniforms.getFloatByInt3(count) * value;
   }

   public static void onFloatFloatMatrix4fFloatFloatFloatFloat(float value, float value3, Matrix4f matrix4f, float value4, float value5, float value6, float value7) {
      if (!(value6 <= 0.0F) && !(value <= 0.0F) && !(value7 <= 0.0F)) {
         // 1.21.11: 6 slices reproduce hueToRGB exactly (piecewise linear); corner radius degrades to square.
         SystemShapes.hueStrip(matrix4f, value5, value3, value6, value, value7);
      }
   }

   public static void onFloatMatrix4fFloatFloatFloatFloatFloatInt(
      float value, Matrix4f matrix4f, float value3, float value4, float value5, float value6, float value7, int count
   ) {
      if (!(value6 <= 0.0F) && !(value3 <= 0.0F) && !(value <= 0.0F)) {
         SystemShapes.colorBox(matrix4f, value5, value7, value6, value3, value4, count, value);
      }
   }

   private static float getFloatByFloat(float value) {
      return Math.clamp(value, 0.0F, 1.0F);
   }

   public static void onFloatFloatFloatIntFloatArrayFloatFloatArrayFloatMatrix4fFloatFloatFloatFloatFloatFloatIntFloatFloatIntFloat(
      float value,
      float value2,
      float value3,
      int count,
      float[] valueArray,
      float value4,
      float[] valueArray2,
      float value5,
      Matrix4f matrix4f,
      float value6,
      float value7,
      float value8,
      float value9,
      float value10,
      float value11,
      int count2,
      float value12,
      float value13,
      int count3,
      float value14
   ) {
      float f1 = 0.0F;
      float f = 0.0F;
      Object object3 = null;
      Object object2 = null;
      Object object1 = null;
      Object object = null;
      onIntFloatArrayFloatFloatArrayFloatFloatFloatFloatFloatFloatArrayFloatArrayFloatArrayFloatFloatFloatIntIntFloatFloatFloatFloatFloatArrayMatrix4fFloatFloatFloat(
         count3,
         valueArray2,
         value14,
         (float[])object2,
         f1,
         value10,
         value2,
         value4,
         value5,
         (float[])object1,
         (float[])object3,
         valueArray,
         value13,
         f,
         value8,
         count,
         count2,
         value7,
         value11,
         value,
         value12,
         (float[])object,
         matrix4f,
         value6,
         value3,
         value9
      );
   }

   public static void onFloatArrayFloatFloatFloatIntFloatArrayFloatFloatFloatFloatFloatIntFloatMatrix4fFloatIntFloatFloatArrayFloatArray(
      float[] valueArray,
      float value,
      float value2,
      float value3,
      int count,
      float[] valueArray2,
      float value4,
      float value5,
      float value6,
      float value7,
      float value8,
      int count2,
      float value9,
      Matrix4f matrix4f,
      float value10,
      int count3,
      float value11,
      float[] valueArray3,
      float[] valueArray4
   ) {
      float f4 = 0.0F;
      Object object1 = null;
      Object object = null;
      float f3 = 0.0F;
      float f2 = 0.0F;
      float f1 = 0.0F;
      float f = 0.0F;
      onIntFloatArrayFloatFloatArrayFloatFloatFloatFloatFloatFloatArrayFloatArrayFloatArrayFloatFloatFloatIntIntFloatFloatFloatFloatFloatArrayMatrix4fFloatFloatFloat(
         count,
         (float[])object,
         f4,
         valueArray4,
         value5,
         f1,
         value10,
         f,
         f3,
         valueArray2,
         valueArray,
         (float[])object1,
         value7,
         value11,
         value6,
         count2,
         count3,
         value9,
         value,
         value3,
         value2,
         valueArray3,
         matrix4f,
         f2,
         value4,
         value8
      );
   }

   private static void onIntFloatArrayFloatFloatArrayFloatFloatFloatFloatFloatFloatArrayFloatArrayFloatArrayFloatFloatFloatIntIntFloatFloatFloatFloatFloatArrayMatrix4fFloatFloatFloat(
      int count,
      float[] valueArray,
      float value,
      float[] valueArray2,
      float value3,
      float value4,
      float value5,
      float value6,
      float value7,
      float[] valueArray3,
      float[] valueArray4,
      float[] valueArray5,
      float value8,
      float value9,
      float value10,
      int count2,
      int count3,
      float value11,
      float value12,
      float value13,
      float value14,
      float[] valueArray6,
      Matrix4f matrix4f,
      float value15,
      float value16,
      float value17
   ) {
      if (!(value12 <= 0.0F) && !(value8 <= 0.0F) && !(value14 <= 0.0F)) {
         float fillA = getFloatByIntFloat(count3, value14);
         float borderA = value13 > 0.0F ? getFloatByIntFloat(count, value14) : 0.0F;
         boolean hasShadow = (value17 > 0.0F || value10 != 0.0F || value11 != 0.0F) && getFloatByIntFloat(count2, value14) > 0.0F;
         if (fillA > 0.0F || borderA > 0.0F || hasShadow) {
            // 1.21.11 port: rect/liquidglass SDF -> geometry (SystemShapes). Segmented pills,
            // dual-box fillet unions and the liquid-glass screen distortion degrade to the
            // plain rounded-rect form; fill/border/shadow keep their exact colors and geometry.
            // Radius.xyzw = (TL, BL, TR, BR) via GlUniform.set(value4, value2, value3, value)
            float rtl = value6;
            float rtr = value15;
            float rbr = value7;
            float rbl = value4;
            if (hasShadow) {
               SystemShapes.shadowRoundRect(matrix4f, value5, value16, value12, value8, rtl, rtr, rbr, rbl, value10, value11, value17, count2, value14);
            }

            if (fillA > 0.0F) {
               SystemShapes.fillRoundRect(matrix4f, value5, value16, value12, value8, rtl, rtr, rbr, rbl, count3, value14);
            }

            if (borderA > 0.0F) {
               SystemShapes.strokeRoundRect(matrix4f, value5, value16, value12, value8, rtl, rtr, rbr, rbl, value13, count, value14);
            }
         }
      }
   }

   public static void onFloatFloatIntMatrix4fFloatFloatFloatFloat(
      float value, float value2, int count, Matrix4f matrix4f, float value3, float value4, float value5, float value6
   ) {
      float f3 = 0.0F;
      float f2 = 0.0F;
      float f1 = 0.0F;
      byte b1 = 0;
      float f = 0.0F;
      byte b0 = 0;
      onFloatIntIntFloatFloatFloatFloatFloatFloatMatrix4fFloatIntFloatFloatFloatFloatFloat(
         value4, b1, count, value2, value6, f3, value, value3, f2, matrix4f, value5, b0, value, f, value, value, f1
      );
   }

   public static void onFloatIntIntFloatFloatFloatFloatFloatFloatMatrix4fFloatIntFloatFloatFloatFloatFloat(
      float value,
      int count,
      int count2,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      float value7,
      Matrix4f matrix4f,
      float value8,
      int count3,
      float value9,
      float value10,
      float value11,
      float value12,
      float value13
   ) {
      float f2 = 0.0F;
      float f1 = 0.0F;
      Object object5 = null;
      Object object4 = null;
      Object object3 = null;
      Object object2 = null;
      float f = 0.0F;
      Object object1 = null;
      Object object = null;
      onIntFloatArrayFloatFloatArrayFloatFloatFloatFloatFloatFloatArrayFloatArrayFloatArrayFloatFloatFloatIntIntFloatFloatFloatFloatFloatArrayMatrix4fFloatFloatFloat(
         count3,
         (float[])object,
         f,
         (float[])object4,
         f2,
         value11,
         value2,
         value5,
         value12,
         (float[])object3,
         (float[])object5,
         (float[])object1,
         value6,
         f1,
         value13,
         count,
         count2,
         value7,
         value,
         value10,
         value8,
         (float[])object2,
         matrix4f,
         value9,
         value3,
         value4
      );
   }

   public static void onFloatFloatIntIntMatrix4fFloatFloat(float value, float value2, int count, int count2, Matrix4f matrix4f, float value3, float value4) {
      onFloatIntIntFloatFloatMatrix4fIntIntFloat(value, count2, count, value3, value2, matrix4f, count, count2, value4);
   }

   public static void update2() {
      if (value2++ == 0) {
      }
   }

   public static void onFloatIntFloatFloatFloatIntMatrix4fFloatIntIntFloat(
      float value, int count, float value3, float value4, float value5, int count2, Matrix4f matrix4f, float value6, int count3, int count4, float value7
   ) {
      if (!(value5 <= 0.0F) && !(value7 <= 0.0F) && !(value3 <= 0.0F)) {
         if (!(getFloatByIntFloat(count, value3) <= 0.0F)
            || !(getFloatByIntFloat(count4, value3) <= 0.0F)
            || !(getFloatByIntFloat(count3, value3) <= 0.0F)
            || !(getFloatByIntFloat(count2, value3) <= 0.0F)) {
            SystemShapes.gradientRoundRect(matrix4f, value6, value, value5, value7, value4, count, count4, count3, count2, value3);
         }
      }
   }

   public static void onFloatFloatFloatFloatFloatMatrix4fInt(float value, float value2, float value3, float value4, float value5, Matrix4f matrix4f, int count) {
      float f = 0.0F;
      onFloatFloatIntMatrix4fFloatFloatFloatFloat(f, value3, count, matrix4f, value2, value5, value, value4);
   }

   public static void onFloatFloatMatrix4fFloatFloatIntFloatFloat(
      float value, float value2, Matrix4f matrix4f, float value3, float value4, int count, float value5, float value6
   ) {
      float f5 = 0.0F;
      float f4 = 0.0F;
      float f3 = 0.0F;
      byte b1 = 0;
      float f2 = 0.0F;
      byte b0 = 0;
      float f1 = 0.0F;
      float f = 0.0F;
      onFloatIntIntFloatFloatFloatFloatFloatFloatMatrix4fFloatIntFloatFloatFloatFloatFloat(
         value3, b1, count, value2, value5, f5, value4, value, f4, matrix4f, value6, b0, f1, f2, f, value4, f3
      );
   }

   public static void onFloatFloatFloatMatrix4fFloatIntFloatFloatIntFloat(
      float value, float value2, float value3, Matrix4f matrix4f, float value4, int count, float value5, float value6, int count2, float value7
   ) {
      float f2 = 0.0F;
      float f1 = 0.0F;
      float f = 0.0F;
      byte b0 = 0;
      onFloatIntIntFloatFloatFloatFloatFloatFloatMatrix4fFloatIntFloatFloatFloatFloatFloat(
         value2, b0, count, value6, value4, f2, value5, value7, f1, matrix4f, value3, count2, value5, value, value5, value5, f
      );
   }
}
