package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.base.mixin.access.IChunkNoiseSampler;
import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseChunk.FlatCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FlatCache.class)
public abstract class MixinChunkNoiseSamplerFlatCache implements IFastCacheLike {
   @Shadow
   @Final
   private NoiseChunk this$0;
   @Shadow
   @Final
   private double[] values;
   @Mutable
   @Shadow
   @Final
   private DensityFunction noiseFiller;
   @Shadow
   @Final
   private int sizeXZ;

   @Override
   public double c2me$getCached(int x, int y, int z, EvalType evalType) {
      int i = QuartPos.fromBlock(x);
      int j = QuartPos.fromBlock(z);
      int k = i - ((IChunkNoiseSampler)this.this$0).getStartBiomeX();
      int l = j - ((IChunkNoiseSampler)this.this$0).getStartBiomeZ();
      int m = this.sizeXZ;
      return k >= 0 && l >= 0 && k < m && l < m ? this.values[k + l * this.sizeXZ] : Double.longBitsToDouble(9222769054270909007L);
   }

   @Override
   public boolean c2me$getCached(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
      for (int i = 0; i < res.length; i++) {
         int i1 = QuartPos.fromBlock(x[i]);
         int j1 = QuartPos.fromBlock(z[i]);
         int k = i1 - ((IChunkNoiseSampler)this.this$0).getStartBiomeX();
         int l = j1 - ((IChunkNoiseSampler)this.this$0).getStartBiomeZ();
         int m = this.sizeXZ;
         if (k < 0 || l < 0 || k >= m || l >= m) {
            System.out.println("partial flat cache hit");
            return false;
         }

         res[i] = this.values[k + l * this.sizeXZ];
      }

      return true;
   }

   @Override
   public void c2me$cache(int x, int y, int z, EvalType evalType, double cached) {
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
      return "flat_cache";
   }

   @Override
   public DensityFunction c2me$getDelegate() {
      return this.noiseFiller;
   }

   @Override
   public DensityFunction c2me$withDelegate(DensityFunction delegate) {
      this.noiseFiller = delegate;
      return this;
   }
}
