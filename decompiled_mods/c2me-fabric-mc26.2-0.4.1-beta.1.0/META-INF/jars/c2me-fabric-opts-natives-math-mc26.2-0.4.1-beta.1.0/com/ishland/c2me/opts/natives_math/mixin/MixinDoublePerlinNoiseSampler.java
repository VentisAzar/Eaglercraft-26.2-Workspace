package com.ishland.c2me.opts.natives_math.mixin;

import com.ishland.c2me.opts.natives_math.common.Bindings;
import com.ishland.c2me.opts.natives_math.common.BindingsTemplate;
import com.ishland.c2me.opts.natives_math.common.ducks.INativePointer;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NormalNoise.class)
public class MixinDoublePerlinNoiseSampler implements INativePointer {
   @Shadow
   @Final
   private double valueFactor;
   @Shadow
   @Final
   private PerlinNoise first;
   @Shadow
   @Final
   private PerlinNoise second;
   @Unique
   private final Arena c2me$arena = Arena.ofAuto();
   @Unique
   private MemorySegment c2me$samplerData = null;
   @Unique
   private long c2me$samplerDataPtr;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void postInit(CallbackInfo ci) {
      this.c2me$samplerData = BindingsTemplate.double_octave_sampler_data$create(this.c2me$arena, this.first, this.second, this.valueFactor, false);
      this.c2me$samplerDataPtr = this.c2me$samplerData.address();
   }

   @Overwrite
   public double getValue(double x, double y, double z) {
      if (this.c2me$samplerDataPtr != 0L) {
         return Bindings.c2me_natives_noise_perlin_double(this.c2me$samplerDataPtr, x, y, z);
      }

      double d = x * 1.0181268882175227;
      double e = y * 1.0181268882175227;
      double f = z * 1.0181268882175227;
      return (this.first.getValue(x, y, z) + this.second.getValue(d, e, f)) * this.valueFactor;
   }

   @Override
   public long c2me$getPointer() {
      return this.c2me$samplerDataPtr;
   }
}
