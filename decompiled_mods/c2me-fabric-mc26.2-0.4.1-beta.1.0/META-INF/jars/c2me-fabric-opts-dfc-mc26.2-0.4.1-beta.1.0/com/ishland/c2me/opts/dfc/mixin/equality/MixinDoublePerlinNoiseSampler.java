package com.ishland.c2me.opts.dfc.mixin.equality;

import java.util.Objects;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(NormalNoise.class)
public class MixinDoublePerlinNoiseSampler {
   @Shadow
   @Final
   private double valueFactor;
   @Shadow
   @Final
   private PerlinNoise first;
   @Shadow
   @Final
   private PerlinNoise second;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MixinDoublePerlinNoiseSampler that = (MixinDoublePerlinNoiseSampler)object;
         return Double.compare(this.valueFactor, that.valueFactor) == 0 && Objects.equals(this.first, that.first) && Objects.equals(this.second, that.second);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + Double.hashCode(this.valueFactor);
      result = 31 * result + Objects.hashCode(this.first);
      return 31 * result + Objects.hashCode(this.second);
   }
}
