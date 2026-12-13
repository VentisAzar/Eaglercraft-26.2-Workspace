package eu.pb4.placeholders.impl.color;

import eu.pb4.placeholders.impl.GeneralUtils;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public record OkLab(float l, float a, float b) {
   public static OkLab fromRgb(int rgb) {
      return fromLinearSRGB(ARGB.red(rgb) / 255.0F, ARGB.green(rgb) / 255.0F, ARGB.blue(rgb) / 255.0F);
   }

   static float f(float x) {
      return x >= 0.0031308 ? (float)(1.055 * Math.pow(x, 0.4166666666666667) - 0.055) : (float)(12.92 * x);
   }

   static float f_inv(float x) {
      return x >= 0.04045 ? (float)Math.pow((x + 0.055) / 1.055, 2.4) : x / 12.92F;
   }

   private static OkLab fromLinearSRGB(float r, float g, float b) {
      float l = 0.41222146F * r + 0.53633255F * g + 0.051445995F * b;
      float m = 0.2119035F * r + 0.6806995F * g + 0.10739696F * b;
      float s = 0.08830246F * r + 0.28171885F * g + 0.6299787F * b;
      float l_ = (float)Math.cbrt(l);
      float m_ = (float)Math.cbrt(m);
      float s_ = (float)Math.cbrt(s);
      return new OkLab(
         0.21045426F * l_ + 0.7936178F * m_ - 0.004072047F * s_,
         1.9779985F * l_ - 2.4285922F * m_ + 0.4505937F * s_,
         0.025904037F * l_ + 0.78277177F * m_ - 0.80867577F * s_
      );
   }

   public int toRgb() {
      return toRgb(this.l, this.a, this.b);
   }

   public static int toRgb(float cL, float ca, float cb) {
      float l_ = cL + 0.39633778F * ca + 0.21580376F * cb;
      float m_ = cL - 0.105561346F * ca - 0.06385417F * cb;
      float s_ = cL - 0.08948418F * ca - 1.2914855F * cb;
      float l = l_ * l_ * l_;
      float m = m_ * m_ * m_;
      float s = s_ * s_ * s_;
      float r = 4.0767417F * l - 3.3077116F * m + 0.23096994F * s;
      float g = -1.268438F * l + 2.6097574F * m - 0.34131938F * s;
      float b = -0.0041960864F * l - 0.7034186F * m + 1.7076147F * s;
      float max = Math.max(Math.max(Math.max(r, g), b), 1.0F);
      float min = Math.min(Math.min(Math.min(r, g), b), 0.0F);
      float mult = 1.0F;
      if (!(max > 1.0F) && min < 0.0F) {
      }

      return GeneralUtils.rgbToInt(Mth.clamp(r * mult, 0.0F, 1.0F), Mth.clamp(g * mult, 0.0F, 1.0F), Mth.clamp(b * mult, 0.0F, 1.0F));
   }
}
