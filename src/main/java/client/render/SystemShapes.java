package client.render;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;

/**
 * Geometry replacement for the mod's SDF shape shaders (1.21.11 port).
 *
 * The 1.21.4 "rect/gradient/colorbox/huestrip/ring" fragment shaders evaluated signed-distance
 * fields with per-draw uniforms; custom core-shader uniforms are not reachable in the
 * RenderPass era, so the same visuals are produced by tessellation here:
 * corner colors interpolate linearly (matching the shaders' bilinear mixes), the hue strip is
 * piecewise-linear with breakpoints at multiples of 1/6 (6 slices reproduce it exactly), and
 * rounded corners are arc fans. Only the 1-px analytic AA edge differs (hard geometric edge).
 * All colors are ARGB ints; every draw is premultiplied by {@code alpha} (the GlobalAlpha uniform).
 */
public final class SystemShapes {
   private static final int CORNER_SEGMENTS = 6;
   private static final int SHADOW_LAYERS = 5;

   private SystemShapes() {
   }

   private static BufferBuilder begin() {
      return Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
   }

   private static void draw(BufferBuilder builder) {
      BuiltBuffer builtbuffer = builder.endNullable();
      if (builtbuffer != null) {
         SystemDraw.quads(true).draw(builtbuffer);
      }
   }

   private static int rgba(int argb, float alphaScale) {
      int a = (int)((argb >>> 24 & 0xFF) * Math.clamp(alphaScale, 0.0F, 1.0F));
      return argb & 0xFFFFFF | a << 24;
   }

   /** lerp of two ARGB ints (t in 0..1) */
   private static int lerp(int c0, int c1, float t) {
      int a0 = c0 >>> 24 & 0xFF;
      int r0 = c0 >> 16 & 0xFF;
      int g0 = c0 >> 8 & 0xFF;
      int b0 = c0 & 0xFF;
      int a1 = c1 >>> 24 & 0xFF;
      int r1 = c1 >> 16 & 0xFF;
      int g1 = c1 >> 8 & 0xFF;
      int b1 = c1 & 0xFF;
      int a = (int)(a0 + (a1 - a0) * t);
      int r = (int)(r0 + (r1 - r0) * t);
      int g = (int)(g0 + (g1 - g0) * t);
      int b = (int)(b0 + (b1 - b0) * t);
      return a << 24 | r << 16 | g << 8 | b;
   }

   /** Single quad with four corner colors (order: TL, BL, BR, TR matching vertex emission). */
   public static void gradientQuad(Matrix4f m, float x, float y, float w, float h, int tl, int tr, int br, int bl, float alpha) {
      BufferBuilder b = begin();
      quad(b, m, x, y, x, y + h, x + w, y + h, x + w, y, rgba(tl, alpha), rgba(bl, alpha), rgba(br, alpha), rgba(tr, alpha));
      draw(b);
   }

   /** Hue strip: hue runs left→right; 6 slices reproduce hueToRGB exactly (piecewise linear). */
   public static void hueStrip(Matrix4f m, float x, float y, float w, float h, float alpha) {
      BufferBuilder b = begin();
      int prev = rgba(hueToRgb(0.0F), alpha);

      for (int i = 1; i <= 6; i++) {
         int next = rgba(hueToRgb(i / 6.0F), alpha);
         float x0 = x + w * (i - 1) / 6.0F;
         float x1 = x + w * i / 6.0F;
         quad(b, m, x0, y, x0, y + h, x1, y + h, x1, y, prev, prev, next, next);
         prev = next;
      }

      draw(b);
   }

   /** Rounded rect filled with a bilinear 4-corner gradient (same math as gradient.fsh). */
   public static void gradientRoundRect(
      Matrix4f m, float x, float y, float w, float h, float radius, int tl, int tr, int br, int bl, float alpha
   ) {
      BufferBuilder b = begin();
      emitRoundRect(b, m, x, y, w, h, radius, radius, radius, radius, rgba(tl, alpha), rgba(tr, alpha), rgba(br, alpha), rgba(bl, alpha));
      draw(b);
   }

   /** Color-picker SV box: white→hue across, →black downwards. */
   public static void colorBox(Matrix4f m, float x, float y, float w, float h, float radius, int hueArgb, float alpha) {
      gradientRoundRect(m, x, y, w, h, radius, 0xFFFFFFFF, hueArgb | 0xFF000000, 0xFF000000, 0xFF000000, alpha);
   }

   /** Progress ring, starting at 12 o'clock, clockwise (same convention as ring.fsh). */
   public static void ring(Matrix4f m, float cx, float cy, float outerR, float thickness, float progress, int argb, float alpha) {
      if (thickness <= 0.0F || outerR <= 0.0F) {
         return;
      }

      float halfW = thickness * 0.5F;
      float midR = outerR - halfW;
      float inR = Math.max(midR - halfW, 0.0F);
      float outR = midR + halfW;
      float sweep = Math.clamp(progress, 0.0F, 1.0F) * (float)(Math.PI * 2);
      if (sweep <= 0.0F) {
         return;
      }

      int segments = Math.max(16, (int)(sweep * outerR / 2.0F));
      int color = rgba(argb, alpha);
      BufferBuilder b = begin();

      for (int i = 0; i < segments; i++) {
         float a0 = (float)(-Math.PI / 2) + sweep * i / segments;
         float a1 = (float)(-Math.PI / 2) + sweep * (i + 1) / segments;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float c1 = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         quad(
            b,
            m,
            cx + inR * c0,
            cy + inR * s0,
            cx + outR * c0,
            cy + outR * s0,
            cx + outR * c1,
            cy + outR * s1,
            cx + inR * c1,
            cy + inR * s1,
            color,
            color,
            color,
            color
         );
      }

      draw(b);
   }

   /** Solid rounded-rect fill with per-corner radii (TL, TR, BR, BL). */
   public static void fillRoundRect(
      Matrix4f m, float x, float y, float w, float h, float rtl, float rtr, float rbr, float rbl, int argb, float alpha
   ) {
      BufferBuilder b = begin();
      int c = rgba(argb, alpha);
      emitRoundRect(b, m, x, y, w, h, rtl, rtr, rbr, rbl, c, c, c, c);
      draw(b);
   }

   /** Inner border of a rounded rect (border lies inside the box, like rect.fsh). */
   public static void strokeRoundRect(
      Matrix4f m, float x, float y, float w, float h, float rtl, float rtr, float rbr, float rbl, float borderWidth, int argb, float alpha
   ) {
      if (borderWidth <= 0.0F || w <= 0.0F || h <= 0.0F) {
         return;
      }

      float bw = Math.min(borderWidth, Math.min(w, h) * 0.5F);
      BufferBuilder b = begin();
      int c = rgba(argb, alpha);

      // top / bottom edge strips
      quad(b, m, x + rtl, y, x + rtl, y + bw, x + w - rtr, y + bw, x + w - rtr, y, c, c, c, c);
      quad(b, m, x + rbl, y + h - bw, x + rbl, y + h, x + w - rbr, y + h, x + w - rbr, y + h - bw, c, c, c, c);
      // left / right edge strips
      quad(b, m, x, y + rtl, x + bw, y + rtl, x + bw, y + h - rbl, x, y + h - rbl, c, c, c, c);
      quad(b, m, x + w - bw, y + rtr, x + w, y + rtr, x + w, y + h - rbr, x + w - bw, y + h - rbr, c, c, c, c);

      // corner arcs (outer radius r, inner radius r - bw)
      arcStrip(b, m, x + w - rtr, y + rtr, rtr, rtr - bw, 1.5F * (float)Math.PI, 2.0F * (float)Math.PI, c);
      arcStrip(b, m, x + w - rbr, y + h - rbr, rbr, rbr - bw, 0.0F, 0.5F * (float)Math.PI, c);
      arcStrip(b, m, x + rbl, y + h - rbl, rbl, rbl - bw, 0.5F * (float)Math.PI, (float)Math.PI, c);
      arcStrip(b, m, x + rtl, y + rtl, rtl, rtl - bw, (float)Math.PI, 1.5F * (float)Math.PI, c);
      draw(b);
   }

   /** Approximation of the gaussian drop shadow: stacked translucent inflations. */
   public static void shadowRoundRect(
      Matrix4f m,
      float x,
      float y,
      float w,
      float h,
      float rtl,
      float rtr,
      float rbr,
      float rbl,
      float offsetX,
      float offsetY,
      float blur,
      int argb,
      float alpha
   ) {
      if ((argb >>> 24) == 0 || blur <= 0.0F && offsetX == 0.0F && offsetY == 0.0F) {
         return;
      }

      float baseA = (argb >>> 24 & 0xFF) / 255.0F * Math.clamp(alpha, 0.0F, 1.0F);
      int rgb = argb & 0xFFFFFF;

      for (int i = 1; i <= SHADOW_LAYERS; i++) {
         float t = i / (float)SHADOW_LAYERS;
         float grow = blur * t;
         float a = baseA * (1.0F - t) * (1.0F - t) * 0.9F;
         if (a <= 0.003F) {
            continue;
         }

         int c = rgb | (int)(a * 255.0F) << 24;
         fillRoundRect(
            m,
            x - grow + offsetX * t,
            y - grow + offsetY * t,
            w + grow * 2.0F,
            h + grow * 2.0F,
            rtl + grow,
            rtr + grow,
            rbr + grow,
            rbl + grow,
            c,
            1.0F
         );
      }
   }

   private static void arcStrip(BufferBuilder b, Matrix4f m, float cx, float cy, float r0, float r1, float a0, float a1, int c) {
      if (r0 <= 0.5F) {
         return;
      }

      for (int i = 0; i < CORNER_SEGMENTS; i++) {
         float t0 = a0 + (a1 - a0) * i / CORNER_SEGMENTS;
         float t1 = a0 + (a1 - a0) * (i + 1) / CORNER_SEGMENTS;
         float c0 = (float)Math.cos(t0);
         float s0 = (float)Math.sin(t0);
         float c1 = (float)Math.cos(t1);
         float s1 = (float)Math.sin(t1);
         quad(
            b,
            m,
            cx + r1 * c0,
            cy + r1 * s0,
            cx + r0 * c0,
            cy + r0 * s0,
            cx + r0 * c1,
            cy + r0 * s1,
            cx + r1 * c1,
            cy + r1 * s1,
            c,
            c,
            c,
            c
         );
      }
   }

   private static float clampRadius(float r, float w, float h) {
      return Math.clamp(r, 0.0F, Math.min(w, h) * 0.5F);
   }

   /** Rounded-rect fill with per-corner radii and per-corner colors (bilinear across bands/strips, constant on fans). */
   private static void emitRoundRect(
      BufferBuilder b, Matrix4f m, float x, float y, float w, float h, float rtl, float rtr, float rbr, float rbl, int ctl, int ctr, int cbr, int cbl
   ) {
      rtl = clampRadius(rtl, w, h);
      rtr = clampRadius(rtr, w, h);
      rbr = clampRadius(rbr, w, h);
      rbl = clampRadius(rbl, w, h);
      float topR = Math.max(rtl, rtr);
      float botR = Math.max(rbl, rbr);
      if (topR + botR > h) {
         float half = h * 0.5F;
         topR = half;
         botR = half;
      }

      // middle band: left/right edge colors lerped vertically
      float midY0 = y + topR;
      float midY1 = y + h - botR;
      if (midY1 - midY0 > 0.0F) {
         int l0 = lerp(ctl, cbl, (midY0 - y) / h);
         int r0 = lerp(ctr, cbr, (midY0 - y) / h);
         int l1 = lerp(ctl, cbl, (midY1 - y) / h);
         int r1 = lerp(ctr, cbr, (midY1 - y) / h);
         quad(b, m, x, midY0, x, midY1, x + w, midY1, x + w, midY0, l0, l1, r1, r0);
      }

      // top strip: colors along the top edge
      if (w - rtl - rtr > 0.0F && topR > 0.0F) {
         int cA = lerp(ctl, ctr, rtl / w);
         int cB = lerp(ctl, ctr, (w - rtr) / w);
         int cA2 = lerp(cA, lerp(cbl, cbr, rtl / w), topR / h);
         int cB2 = lerp(cB, lerp(cbl, cbr, (w - rtr) / w), topR / h);
         quad(b, m, x + rtl, y, x + rtl, y + topR, x + w - rtr, y + topR, x + w - rtr, y, cA, cA2, cB2, cB);
      }

      // bottom strip
      if (w - rbl - rbr > 0.0F && botR > 0.0F) {
         int cA = lerp(cbl, cbr, rbl / w);
         int cB = lerp(cbl, cbr, (w - rbr) / w);
         int cA2 = lerp(cA, ctl, botR / h);
         int cB2 = lerp(cB, ctr, botR / h);
         quad(b, m, x + rbl, y + h - botR, x + rbl, y + h, x + w - rbr, y + h, x + w - rbr, y + h - botR, cA2, cA, cB, cB2);
      }

      // corner fans (degenerate quads = triangles from the arc center)
      fanCorner(b, m, x + rtl, y + rtl, rtl, ctl, (float)Math.PI, 1.5F * (float)Math.PI);
      fanCorner(b, m, x + w - rtr, y + rtr, rtr, ctr, 1.5F * (float)Math.PI, 2.0F * (float)Math.PI);
      fanCorner(b, m, x + w - rbr, y + h - rbr, rbr, cbr, 0.0F, 0.5F * (float)Math.PI);
      fanCorner(b, m, x + rbl, y + h - rbl, rbl, cbl, 0.5F * (float)Math.PI, (float)Math.PI);
   }

   private static void fanCorner(BufferBuilder b, Matrix4f m, float cx, float cy, float r, int color, float a0, float a1) {
      if (r <= 0.5F) {
         return;
      }

      for (int i = 0; i < CORNER_SEGMENTS; i++) {
         float t0 = a0 + (a1 - a0) * i / CORNER_SEGMENTS;
         float t1 = a0 + (a1 - a0) * (i + 1) / CORNER_SEGMENTS;
         float c0 = (float)Math.cos(t0);
         float s0 = (float)Math.sin(t0);
         float c1 = (float)Math.cos(t1);
         float s1 = (float)Math.sin(t1);
         // triangle as degenerate quad (4th vertex repeats the center)
         quad(b, m, cx, cy, cx + r * c0, cy + r * s0, cx + r * c1, cy + r * s1, cx, cy, color, color, color, color);
      }
   }

   /** 1:1 port of hueToRGB from huestrip.fsh. */
   public static int hueToRgb(float h) {
      float hh = Math.clamp(h, 0.0F, 1.0F) * 6.0F;
      float r = Math.abs(hh - 3.0F) - 1.0F;
      float g = 2.0F - Math.abs(hh - 2.0F);
      float b = 2.0F - Math.abs(hh - 4.0F);
      int ri = (int)(Math.clamp(r, 0.0F, 1.0F) * 255.0F);
      int gi = (int)(Math.clamp(g, 0.0F, 1.0F) * 255.0F);
      int bi = (int)(Math.clamp(b, 0.0F, 1.0F) * 255.0F);
      return 0xFF000000 | ri << 16 | gi << 8 | bi;
   }

   private static void quad(
      BufferBuilder b, Matrix4f m, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int c0, int c1, int c2, int c3
   ) {
      b.vertex(m, x0, y0, 0.0F).color(c0);
      b.vertex(m, x1, y1, 0.0F).color(c1);
      b.vertex(m, x2, y2, 0.0F).color(c2);
      b.vertex(m, x3, y3, 0.0F).color(c3);
   }
   /**
    * Geometry replacement for svg.fsh: flattened segments of an SVG path (svg units, packed x1,y1,x2,y2)
    * rendered either stroked (thickness in svg units, round caps/joins like the distance field) or filled
    * (ear-clipped triangulation per subpath; nonzero-winding holes degrade to filled).
    *
    * @param x,y,w,h the padded screen rect the shader quad used (svg viewbox + padding mapped linearly)
    */
   public static void svgIcon(
      Matrix4f m,
      float[] segs,
      int segCount,
      float vbW,
      float vbH,
      float padSvg,
      float strokeWidthSvg,
      boolean filled,
      int argb,
      float alpha,
      float x,
      float y,
      float w,
      float h
   ) {
      if (segCount <= 0 || w <= 0.0F || h <= 0.0F || vbW <= 0.0F || vbH <= 0.0F) {
         return;
      }

      float spanX = vbW + padSvg * 2.0F;
      float spanY = vbH + padSvg * 2.0F;
      float scale = Math.min(w / spanX, h / spanY);
      int color = rgba(argb, alpha);
      BufferBuilder b = begin();

      if (filled) {
         fillSvgPolygon(b, m, segs, segCount, x, y, w, h, padSvg, spanX, spanY, color);
      } else {
         float t = Math.max(strokeWidthSvg * (w / spanX), 1.0F);
         strokeSvgPath(b, m, segs, segCount, x, y, w, h, padSvg, spanX, spanY, t, color);
      }

      draw(b);
   }

   private static float toScreenX(float sx, float x, float w, float padSvg, float spanX) {
      return x + (sx + padSvg) / spanX * w;
   }

   private static float toScreenY(float sy, float y, float h, float padSvg, float spanY) {
      return y + (sy + padSvg) / spanY * h;
   }

   private static void strokeSvgPath(
      BufferBuilder b, Matrix4f m, float[] segs, int n, float x, float y, float w, float h, float padSvg, float spanX, float spanY, float t, int color
   ) {
      float half = t * 0.5F;

      for (int i = 0; i < n; i++) {
         float ax = toScreenX(segs[i * 4], x, w, padSvg, spanX);
         float ay = toScreenY(segs[i * 4 + 1], y, h, padSvg, spanY);
         float bx = toScreenX(segs[i * 4 + 2], x, w, padSvg, spanX);
         float by = toScreenY(segs[i * 4 + 3], y, h, padSvg, spanY);
         float dx = bx - ax;
         float dy = by - ay;
         float len = (float)Math.sqrt(dx * dx + dy * dy);
         if (len < 1.0E-4F) {
            continue;
         }

         float px = -dy / len * half;
         float py = dx / len * half;
         quad(b, m, ax + px, ay + py, bx + px, by + py, bx - px, by - py, ax - px, ay - py, color, color, color, color);
         capFan(b, m, ax, ay, half, color);
         capFan(b, m, bx, by, half, color);
      }
   }

   private static void capFan(BufferBuilder b, Matrix4f m, float cx, float cy, float r, int color) {
      for (int i = 0; i < 6; i++) {
         float a0 = (float)(Math.PI * 2) * i / 6.0F;
         float a1 = (float)(Math.PI * 2) * (i + 1) / 6.0F;
         quad(
            b,
            m,
            cx,
            cy,
            cx + r * (float)Math.cos(a0),
            cy + r * (float)Math.sin(a0),
            cx + r * (float)Math.cos(a1),
            cy + r * (float)Math.sin(a1),
            cx,
            cy,
            color,
            color,
            color,
            color
         );
      }
   }

   private static void fillSvgPolygon(
      BufferBuilder b, Matrix4f m, float[] segs, int n, float x, float y, float w, float h, float padSvg, float spanX, float spanY, int color
   ) {
      // rebuild subpaths by endpoint continuity
      float[] px = new float[n + 1];
      float[] py = new float[n + 1];
      int idx = 0;
      float lastX = 0.0F;
      float lastY = 0.0F;
      boolean open = false;

      for (int i = 0; i < n; i++) {
         float ax = segs[i * 4];
         float ay = segs[i * 4 + 1];
         float bx = segs[i * 4 + 2];
         float by = segs[i * 4 + 3];
         if (!open || Math.abs(ax - lastX) > 0.01F || Math.abs(ay - lastY) > 0.01F) {
            if (open && idx >= 3) {
               earClip(b, m, px, py, idx, color);
            }

            idx = 0;
            px[idx] = toScreenX(ax, x, w, padSvg, spanX);
            py[idx] = toScreenY(ay, y, h, padSvg, spanY);
            idx++;
         }

         px[idx] = toScreenX(bx, x, w, padSvg, spanX);
         py[idx] = toScreenY(by, y, h, padSvg, spanY);
         idx++;
         lastX = bx;
         lastY = by;
         open = true;
      }

      if (open && idx >= 3) {
         earClip(b, m, px, py, idx, color);
      }
   }

   private static void earClip(BufferBuilder b, Matrix4f m, float[] px, float py[], int n, int color) {
      float[] sx = new float[n];
      float[] sy = new float[n];

      for (int i = 0; i < n; i++) {
         sx[i] = px[i];
         sy[i] = py[i];
      }

      int[] index = new int[n];

      for (int i = 0; i < n; i++) {
         index[i] = i;
      }

      int count = n;
      int guard = 0;
      while (count >= 3 && guard++ < n * n) {
         boolean clipped = false;
         for (int i = 0; i < count; i++) {
            int ia = index[(i + count - 1) % count];
            int ib = index[i];
            int ic = index[(i + 1) % count];
            if (isEar(sx, sy, index, count, ia, ib, ic)) {
               tri(b, m, sx[ia], sy[ia], sx[ib], sy[ib], sx[ic], sy[ic], color);
               System.arraycopy(index, i + 1, index, i, count - i - 1);
               count--;
               clipped = true;
               break;
            }
         }

         if (!clipped) {
            break;
         }
      }
   }

   private static boolean isEar(float[] sx, float[] sy, int[] index, int count, int ia, int ib, int ic) {
      float cross = (sx[ib] - sx[ia]) * (sy[ic] - sy[ia]) - (sy[ib] - sy[ia]) * (sx[ic] - sx[ia]);
      if (cross <= 0.0F) {
         return false; // convex only (screen coords, y down)
      } else {
         for (int j = 0; j < count; j++) {
            int ip = index[j];
            if (ip == ia || ip == ib || ip == ic) {
               continue;
            }

            if (pointInTriangle(sx[ip], sy[ip], sx[ia], sy[ia], sx[ib], sy[ib], sx[ic], sy[ic])) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean pointInTriangle(float px, float py, float ax, float ay, float bx, float by, float cx, float cy) {
      float d1 = (bx - ax) * (py - ay) - (by - ay) * (px - ax);
      float d2 = (cx - bx) * (py - by) - (cy - by) * (px - bx);
      float d3 = (ax - cx) * (py - cy) - (ay - cy) * (px - cx);
      return d1 >= 0.0F && d2 >= 0.0F && d3 >= 0.0F;
   }

   private static void tri(BufferBuilder b, Matrix4f m, float x0, float y0, float x1, float y1, float x2, float y2, int color) {
      quad(b, m, x0, y0, x1, y1, x2, y2, x0, y0, color, color, color, color);
   }
}
