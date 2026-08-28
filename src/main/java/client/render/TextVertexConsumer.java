package client.render;

import client.data.VertexBatch;
import java.util.Arrays;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

/**
 * Captures transformed 2D text quads into a flat float array (x, y, z, u, v, color-bits per vertex)
 * for the MSDF font renderer. All other VertexConsumer members are no-ops.
 */
public final class TextVertexConsumer implements VertexConsumer {
   public VertexBatch vertexBatch;
   public int value;

   public TextVertexConsumer() {
   }

   public VertexConsumer normal(float value, float value2, float value3) {
      return this;
   }

   public VertexConsumer vertex(float value, float value2, float value3) {
      return this;
   }

   public VertexConsumer vertex(Matrix3x2fc matrix3x2fc, float value, float value2) {
      return this;
   }

   public VertexConsumer vertex(Vector3fc vector3fc) {
      return this;
   }

   public void vertex(
      float value,
      float value2,
      float value3,
      float value4,
      float value5,
      float value6,
      int count,
      int count2,
      float value7,
      float value8,
      float value9
   ) {
   }

   public VertexConsumer color(int count, int count2, int count3, int count4) {
      return this;
   }

   public VertexConsumer color(float value, float value2, float value3, float value4) {
      return this;
   }

   public VertexConsumer color(int count) {
      return this;
   }

   public VertexConsumer texture(float value2, float value3) {
      VertexBatch vertexbatch = this.vertexBatch;
      if (vertexbatch == null) {
         return this;
      } else {
         int i = vertexbatch.value;
         vertexbatch.floatArray[i] = value2;
         vertexbatch.floatArray[i + 1] = value3;
         vertexbatch.floatArray[i + 2] = Float.intBitsToFloat(this.value);
         vertexbatch.value = i + 3;
         return this;
      }
   }

   public VertexConsumer light(int count) {
      return this;
   }

   public VertexConsumer light(int count, int count2) {
      return this;
   }

   public VertexConsumer overlay(int count) {
      return this;
   }

   public VertexConsumer overlay(int count, int count2) {
      return this;
   }

   public VertexConsumer lineWidth(float value) {
      return this;
   }

   public VertexConsumer vertex(Matrix4fc matrix4fc, float value2, float value3, float value4) {
      VertexBatch vertexbatch = this.vertexBatch;
      if (vertexbatch == null) {
         return this;
      } else {
         if (vertexbatch.value + 6 > vertexbatch.floatArray.length) {
            vertexbatch.floatArray = Arrays.copyOf(vertexbatch.floatArray, vertexbatch.floatArray.length * 2);
         }

         int i = vertexbatch.value;
         vertexbatch.floatArray[i] = matrix4fc.m00() * value2 + matrix4fc.m10() * value3 + matrix4fc.m30();
         vertexbatch.floatArray[i + 1] = matrix4fc.m01() * value2 + matrix4fc.m11() * value3 + matrix4fc.m31();
         vertexbatch.floatArray[i + 2] = matrix4fc.m02() * value2 + matrix4fc.m12() * value3 + matrix4fc.m32();
         vertexbatch.value = i + 3;
         return this;
      }
   }
}
