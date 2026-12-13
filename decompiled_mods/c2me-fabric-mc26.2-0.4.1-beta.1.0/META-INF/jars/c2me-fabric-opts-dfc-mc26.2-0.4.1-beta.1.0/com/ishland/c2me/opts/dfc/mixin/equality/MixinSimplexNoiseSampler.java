package com.ishland.c2me.opts.dfc.mixin.equality;

import java.util.Arrays;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SimplexNoise.class)
public class MixinSimplexNoiseSampler {
   @Shadow
   @Final
   private int[] p;
   @Shadow
   @Final
   public double xo;
   @Shadow
   @Final
   public double yo;
   @Shadow
   @Final
   public double zo;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MixinSimplexNoiseSampler that = (MixinSimplexNoiseSampler)object;
         return Double.compare(this.xo, that.xo) == 0
            && Double.compare(this.yo, that.yo) == 0
            && Double.compare(this.zo, that.zo) == 0
            && Arrays.equals(this.p, that.p);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + Arrays.hashCode(this.p);
      result = 31 * result + Double.hashCode(this.xo);
      result = 31 * result + Double.hashCode(this.yo);
      return 31 * result + Double.hashCode(this.zo);
   }
}
