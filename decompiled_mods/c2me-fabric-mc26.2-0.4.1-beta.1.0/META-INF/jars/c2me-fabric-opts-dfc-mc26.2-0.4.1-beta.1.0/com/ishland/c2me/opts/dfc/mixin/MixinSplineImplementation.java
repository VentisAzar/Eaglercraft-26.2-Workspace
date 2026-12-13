package com.ishland.c2me.opts.dfc.mixin;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.BoundedFloatFunction;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.CubicSpline.Multipoint;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Multipoint.class)
public abstract class MixinSplineImplementation<I extends BoundedFloatFunction<?>> {
   @Shadow
   @Final
   private I coordinate;
   @Shadow
   @Final
   private float[] locations;
   @Shadow
   @Final
   private List<CubicSpline<I>> values;
   @Shadow
   @Final
   private float[] derivatives;

   @Overwrite
   private static int findIntervalStart(float[] locations, float x) {
      int min = 0;
      int i = locations.length;

      while (i > 0) {
         int j = i / 2;
         int k = min + j;
         if (x < locations[k]) {
            i = j;
         } else {
            min = k + 1;
            i -= j + 1;
         }
      }

      return min - 1;
   }

   @Shadow
   protected static float linearExtend(float point, float[] locations, float value, float[] derivatives, int i) {
      throw new AbstractMethodError();
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Multipoint<?> that = (Multipoint<?>)o;
         return Objects.equals(this.coordinate, that.coordinate())
            && Arrays.equals(this.locations, that.locations())
            && Objects.equals(this.values, that.values())
            && Arrays.equals(this.derivatives, that.derivatives());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + Objects.hashCode(this.coordinate);
      result = 31 * result + Arrays.hashCode(this.locations);
      result = 31 * result + Objects.hashCode(this.values);
      return 31 * result + Arrays.hashCode(this.derivatives);
   }
}
