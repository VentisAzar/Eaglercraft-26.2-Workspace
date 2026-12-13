package com.ishland.c2me.opts.dfc.mixin.equality;

import java.util.Objects;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlendedNoise.class)
public class MixinInterpolatedNoiseSampler {
   @Shadow
   @Final
   private PerlinNoise minLimitNoise;
   @Shadow
   @Final
   private PerlinNoise maxLimitNoise;
   @Shadow
   @Final
   private PerlinNoise mainNoise;
   @Shadow
   @Final
   private double xzMultiplier;
   @Shadow
   @Final
   private double yMultiplier;
   @Shadow
   @Final
   private double xzFactor;
   @Shadow
   @Final
   private double yFactor;
   @Shadow
   @Final
   private double smearScaleMultiplier;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MixinInterpolatedNoiseSampler that = (MixinInterpolatedNoiseSampler)object;
         return Double.compare(this.xzMultiplier, that.xzMultiplier) == 0
            && Double.compare(this.yMultiplier, that.yMultiplier) == 0
            && Double.compare(this.xzFactor, that.xzFactor) == 0
            && Double.compare(this.yFactor, that.yFactor) == 0
            && Double.compare(this.smearScaleMultiplier, that.smearScaleMultiplier) == 0
            && Objects.equals(this.minLimitNoise, that.minLimitNoise)
            && Objects.equals(this.maxLimitNoise, that.maxLimitNoise)
            && Objects.equals(this.mainNoise, that.mainNoise);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + Objects.hashCode(this.minLimitNoise);
      result = 31 * result + Objects.hashCode(this.maxLimitNoise);
      result = 31 * result + Objects.hashCode(this.mainNoise);
      result = 31 * result + Double.hashCode(this.xzMultiplier);
      result = 31 * result + Double.hashCode(this.yMultiplier);
      result = 31 * result + Double.hashCode(this.xzFactor);
      result = 31 * result + Double.hashCode(this.yFactor);
      return 31 * result + Double.hashCode(this.smearScaleMultiplier);
   }
}
