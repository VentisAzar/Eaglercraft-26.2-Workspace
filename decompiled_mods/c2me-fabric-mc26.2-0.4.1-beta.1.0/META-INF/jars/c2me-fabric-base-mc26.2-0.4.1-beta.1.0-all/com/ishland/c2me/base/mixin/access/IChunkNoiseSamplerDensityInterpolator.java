package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.levelgen.NoiseChunk.NoiseInterpolator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NoiseInterpolator.class)
public interface IChunkNoiseSamplerDensityInterpolator {
   @Invoker("updateForX")
   void invokeInterpolateX(double var1);

   @Invoker("updateForY")
   void invokeInterpolateY(double var1);

   @Invoker("updateForZ")
   void invokeInterpolateZ(double var1);

   @Invoker("swapSlices")
   void invokeSwapBuffers();
}
