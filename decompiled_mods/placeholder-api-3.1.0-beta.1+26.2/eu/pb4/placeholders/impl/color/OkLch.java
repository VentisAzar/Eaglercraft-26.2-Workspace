package eu.pb4.placeholders.impl.color;

import net.minecraft.util.Mth;

public record OkLch(float l, float c, float h) {
   public static OkLch fromRgb(int rgb) {
      OkLab lab = OkLab.fromRgb(rgb);
      float c = Mth.sqrt(lab.a() * lab.a() + lab.b() + lab.b());
      float h = (float)Mth.atan2(lab.b(), lab.a());
      return new OkLch(lab.l(), c, h);
   }

   public float a() {
      return this.c * Mth.cos(this.h);
   }

   public float b() {
      return this.c * Mth.sin(this.h);
   }

   public int toRgb() {
      return OkLab.toRgb(this.l, this.a(), this.b());
   }

   public static int toRgb(float l, float c, float h) {
      return OkLab.toRgb(l, (float)(c * Math.cos(h)), (float)(c * Math.sin(h)));
   }
}
