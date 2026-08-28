package client.render;

import org.joml.Matrix3x2fc;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;

public final class MatrixUtil {
   private MatrixUtil() {
   }

   /** 1.21.11 port: GUI matrices are JOML Matrix3x2fStack now; converts to the Matrix4f the shape shaders take. */
   public static Matrix4f toMatrix4f(Matrix3x2fc m) {
      return new Matrix4f(
         m.m00(), m.m10(), 0.0F, 0.0F,
         m.m01(), m.m11(), 0.0F, 0.0F,
         0.0F, 0.0F, 1.0F, 0.0F,
         m.m20(), m.m21(), 0.0F, 1.0F
      );
   }

   public static Matrix4f getMatrix4fByFloatFloatFloatFloatMatrixStack(float value, float value2, float value3, float value4, Matrix3x2fStack matrixStack) {
      float f = 0.0F;
      return getMatrix4fByFloatFloatFloatFloatMatrixStackFloatFloat(value4, f, value, value3, matrixStack, value2, value);
   }

   public static Matrix4f getMatrix4fByFloatFloatFloatFloatMatrixStackFloat(float value, float value2, float value3, float value4, Matrix3x2fStack matrixStack, float value5) {
      float f = 0.0F;
      return getMatrix4fByFloatFloatFloatFloatMatrixStackFloatFloat(value3, f, value5, value4, matrixStack, value, value2);
   }

   public static Matrix4f getMatrix4fByFloatFloatFloatFloatMatrixStackFloatFloat(
      float value, float value2, float value3, float value4, Matrix3x2fStack matrixStack, float value5, float value6
   ) {
      matrixStack.pushMatrix();
      matrixStack.translate(value5 + value2, value + value4);
      matrixStack.scale(value3, value6);
      matrixStack.translate(-value5, -value);
      Matrix4f matrix4f = toMatrix4f(matrixStack);
      matrixStack.popMatrix();
      return matrix4f;
   }
}
