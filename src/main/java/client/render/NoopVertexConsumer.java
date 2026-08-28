package client.render;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.joml.Vector3f;

/** No-op consumer; conforms to the 1.21.11 VertexConsumer interface (all members implemented). */
public final class NoopVertexConsumer implements VertexConsumer {
   public NoopVertexConsumer() {
   }

   public VertexConsumer vertex(float value, float value2, float value3) {
      return this;
   }

   public VertexConsumer vertex(Matrix4fc matrix4fc, float value, float value2, float value3) {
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

   public VertexConsumer color(int count) {
      return this;
   }

   public VertexConsumer color(int count, int count2, int count3, int count4) {
      return this;
   }

   public VertexConsumer color(float value, float value2, float value3, float value4) {
      return this;
   }

   public VertexConsumer texture(float value, float value2) {
      return this;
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

   public VertexConsumer normal(float value, float value2, float value3) {
      return this;
   }

   public VertexConsumer lineWidth(float value) {
      return this;
   }
}
