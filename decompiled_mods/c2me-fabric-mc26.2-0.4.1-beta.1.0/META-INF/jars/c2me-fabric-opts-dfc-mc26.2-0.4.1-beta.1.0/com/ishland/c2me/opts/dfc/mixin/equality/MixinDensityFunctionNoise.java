package com.ishland.c2me.opts.dfc.mixin.equality;

import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise.NoiseParameters;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(NoiseHolder.class)
public class MixinDensityFunctionNoise {
   @Shadow
   @Final
   @Nullable
   private NormalNoise noise;
   @Shadow
   @Final
   private Holder<NoiseParameters> noiseData;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MixinDensityFunctionNoise that = (MixinDensityFunctionNoise)object;
         return this.noise == null && that.noise == null ? Objects.equals(this.noiseData, that.noiseData) : Objects.equals(this.noise, that.noise);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.noise != null ? this.noise.hashCode() : Objects.hashCode(this.noiseData);
   }
}
