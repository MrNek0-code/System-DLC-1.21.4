package client.render;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

/** Forces a white full-alpha color on every vertex; other calls delegate. */
public final class ColoredVertexConsumer implements VertexConsumer {
   private final VertexConsumer vertexConsumer;

   ColoredVertexConsumer(VertexConsumer vertexConsumer2) {
      this.vertexConsumer = vertexConsumer2;
   }

   public VertexConsumer vertex(float value, float value2, float value3) {
      this.vertexConsumer.vertex(value, value2, value3).color(-1);
      return this;
   }

   public VertexConsumer vertex(Matrix4fc matrix4fc, float value, float value2, float value3) {
      this.vertexConsumer.vertex(matrix4fc, value, value2, value3).color(-1);
      return this;
   }

   public VertexConsumer vertex(Matrix3x2fc matrix3x2fc, float value, float value2) {
      this.vertexConsumer.vertex(matrix3x2fc, value, value2).color(-1);
      return this;
   }

   public VertexConsumer vertex(Vector3fc vector3fc) {
      this.vertexConsumer.vertex(vector3fc).color(-1);
      return this;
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
      this.vertexConsumer.texture(value, value2);
      return this;
   }

   public VertexConsumer light(int count) {
      this.vertexConsumer.light(count);
      return this;
   }

   public VertexConsumer light(int count, int count2) {
      this.vertexConsumer.light(count, count2);
      return this;
   }

   public VertexConsumer overlay(int count) {
      this.vertexConsumer.overlay(count);
      return this;
   }

   public VertexConsumer overlay(int count, int count2) {
      this.vertexConsumer.overlay(count, count2);
      return this;
   }

   public VertexConsumer normal(float value, float value2, float value3) {
      this.vertexConsumer.normal(value, value2, value3);
      return this;
   }

   public VertexConsumer lineWidth(float value) {
      this.vertexConsumer.lineWidth(value);
      return this;
   }
}
