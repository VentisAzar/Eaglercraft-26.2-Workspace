package com.ishland.c2me.opts.natives_math.mixin;

import com.ishland.c2me.base.mixin.access.ISimplexNoiseSampler;
import com.ishland.c2me.opts.natives_math.common.Bindings;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.VarHandle;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunctions.EndIslandDensityFunction;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndIslandDensityFunction.class)
public abstract class MixinDFTypesEndIslands {
   @Shadow
   @Final
   private SimplexNoise islandNoise;
   @Unique
   private final Arena c2me$arena = Arena.ofAuto();
   @Unique
   private MemorySegment c2me$samplerData = null;
   @Unique
   private long c2me$samplerDataPtr;

   @Shadow
   protected static float getHeightValue(SimplexNoise sampler, int x, int z) {
      return 0.0F;
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void postInit(CallbackInfo ci) {
      int[] permutation = ((ISimplexNoiseSampler)this.islandNoise).getPermutation();
      MemorySegment segment = this.c2me$arena.allocate(permutation.length * 4L, 64L);
      MemorySegment.copy(MemorySegment.ofArray(permutation), 0L, segment, 0L, permutation.length * 4L);
      VarHandle.fullFence();
      this.c2me$samplerData = segment;
      this.c2me$samplerDataPtr = segment.address();
   }

   @Overwrite
   public double compute(FunctionContext pos) {
      return this.c2me$samplerDataPtr != 0L
         ? (Bindings.c2me_natives_end_islands_sample(this.c2me$samplerDataPtr, pos.blockX() / 8, pos.blockZ() / 8) - 8.0) / 128.0
         : (getHeightValue(this.islandNoise, pos.blockX() / 8, pos.blockZ() / 8) - 8.0) / 128.0;
   }
}
