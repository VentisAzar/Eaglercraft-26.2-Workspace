package com.ishland.c2me.opts.natives_math.mixin.df;

import com.ishland.c2me.opts.natives_math.common.Bindings;
import com.ishland.c2me.opts.natives_math.common.ducks.INativePointer;
import java.lang.foreign.MemorySegment;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import net.minecraft.world.level.levelgen.DensityFunctions.Shift;
import net.minecraft.world.level.levelgen.DensityFunctions.ShiftNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Shift.class)
public abstract class MixinDFTShift implements ShiftNoise {
   @Shadow
   @Final
   private NoiseHolder offsetNoise;

   public void fillArray(double[] densities, ContextProvider applier) {
      NormalNoise noise = this.offsetNoise.noise();
      if (noise == null) {
         Arrays.fill(densities, 0.0);
      } else {
         long ptr = ((INativePointer)noise).c2me$getPointer();
         if (ptr == 0L) {
            applier.fillAllDirectly(densities, this);
         } else {
            double[] x = new double[densities.length];
            double[] y = new double[densities.length];
            double[] z = new double[densities.length];

            for (int i = 0; i < densities.length; i++) {
               FunctionContext pos = applier.forIndex(i);
               x[i] = pos.blockX() * 0.25;
               y[i] = pos.blockY() * 0.25;
               z[i] = pos.blockZ() * 0.25;
            }

            Bindings.c2me_natives_noise_perlin_double_batch(
               ptr, MemorySegment.ofArray(densities), MemorySegment.ofArray(x), MemorySegment.ofArray(y), MemorySegment.ofArray(z), densities.length
            );

            for (int i = 0; i < densities.length; i++) {
               densities[i] *= 4.0;
            }
         }
      }
   }
}
