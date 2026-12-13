package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk.Cache2D;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Cache2D.class)
public abstract class MixinChunkNoiseSamplerCache2D implements IFastCacheLike {
   @Shadow
   private long lastPos2D;
   @Shadow
   private double lastValue;
   @Mutable
   @Shadow
   @Final
   private DensityFunction function;

   @Override
   public double c2me$getCached(int x, int y, int z, EvalType evalType) {
      long l = ChunkPos.pack(x, z);
      return this.lastPos2D == l ? this.lastValue : Double.longBitsToDouble(9222769054270909007L);
   }

   @Override
   public boolean c2me$getCached(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
      return false;
   }

   @Override
   public void c2me$cache(int x, int y, int z, EvalType evalType, double cached) {
      this.lastPos2D = ChunkPos.pack(x, z);
      this.lastValue = cached;
   }

   @Override
   public void c2me$cache(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
   }

   @Override
   public boolean c2me$isActualCache() {
      return true;
   }

   @Override
   public String c2me$describeCacheLike() {
      return "cache_2d";
   }

   @Override
   public DensityFunction c2me$getDelegate() {
      return this.function;
   }

   @Override
   public DensityFunction c2me$withDelegate(DensityFunction delegate) {
      this.function = delegate;
      return this;
   }
}
