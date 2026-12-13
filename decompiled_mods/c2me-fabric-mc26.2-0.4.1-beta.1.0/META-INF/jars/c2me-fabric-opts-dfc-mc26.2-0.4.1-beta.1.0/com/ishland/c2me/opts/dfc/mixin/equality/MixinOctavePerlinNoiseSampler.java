package com.ishland.c2me.opts.dfc.mixin.equality;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PerlinNoise.class)
public class MixinOctavePerlinNoiseSampler {
   @Shadow
   @Final
   private ImprovedNoise[] noiseLevels;
   @Shadow
   @Final
   private DoubleList amplitudes;
   @Shadow
   @Final
   private double lowestFreqValueFactor;
   @Shadow
   @Final
   private double lowestFreqInputFactor;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MixinOctavePerlinNoiseSampler that = (MixinOctavePerlinNoiseSampler)object;
         return Double.compare(this.lowestFreqValueFactor, that.lowestFreqValueFactor) == 0
            && Double.compare(this.lowestFreqInputFactor, that.lowestFreqInputFactor) == 0
            && Arrays.equals(this.noiseLevels, that.noiseLevels)
            && Arrays.equals(this.amplitudes.toDoubleArray(), that.amplitudes.toDoubleArray());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + Arrays.hashCode(this.noiseLevels);
      result = 31 * result + Arrays.hashCode(this.amplitudes.toDoubleArray());
      result = 31 * result + Double.hashCode(this.lowestFreqValueFactor);
      return 31 * result + Double.hashCode(this.lowestFreqInputFactor);
   }
}
