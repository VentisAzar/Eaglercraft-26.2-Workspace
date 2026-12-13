package com.ishland.c2me.opts.natives_math.mixin.df;

import com.ishland.c2me.opts.natives_math.common.Bindings;
import com.ishland.c2me.opts.natives_math.common.ducks.INativePointer;
import java.lang.foreign.MemorySegment;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import net.minecraft.world.level.levelgen.DensityFunctions.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Noise.class)
public abstract class MixinDFTNoise {
   @Shadow
   @Final
   private NoiseHolder noise;

   @Shadow
   @Deprecated
   public abstract double xzScale();

   @Shadow
   public abstract double yScale();

   @Overwrite
   public void fillArray(double[] densities, ContextProvider applier) {
      NormalNoise noise = this.noise.noise();
      if (noise == null) {
         Arrays.fill(densities, 0.0);
      } else {
         long ptr = ((INativePointer)noise).c2me$getPointer();
         if (ptr == 0L) {
            applier.fillAllDirectly(densities, (DensityFunction)this);
         } else {
            double[] x = new double[densities.length];
            double[] y = new double[densities.length];
            double[] z = new double[densities.length];

            for (int i = 0; i < densities.length; i++) {
               FunctionContext pos = applier.forIndex(i);
               x[i] = pos.blockX() * this.xzScale();
               y[i] = pos.blockY() * this.yScale();
               z[i] = pos.blockZ() * this.xzScale();
            }

            Bindings.c2me_natives_noise_perlin_double_batch(
               ptr, MemorySegment.ofArray(densities), MemorySegment.ofArray(x), MemorySegment.ofArray(y), MemorySegment.ofArray(z), densities.length
            );
         }
      }
   }
}
