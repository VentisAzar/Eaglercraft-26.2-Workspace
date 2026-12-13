package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.base.mixin.access.IChunkNoiseSampler;
import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import com.ishland.c2me.opts.dfc.common.vif.NoisePosVanillaInterface;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.NoiseChunk.CacheAllInCell;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CacheAllInCell.class)
public abstract class MixinChunkNoiseSamplerCellCache implements IFastCacheLike {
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

   @WrapMethod(method = "compute")
   private double wrapSample(FunctionContext pos, Operation<Double> original) {
      if (pos instanceof NoiseChunk) {
         return (Double)original.call(new Object[]{pos});
      }

      if (pos instanceof NoisePosVanillaInterface vif && vif.getType() == EvalType.INTERPOLATION) {
         boolean isInInterpolationLoop = ((IChunkNoiseSampler)this.this$0).getIsInInterpolationLoop();
         if (!isInInterpolationLoop) {
            return (Double)original.call(new Object[]{pos});
         }

         int startBlockX = ((IChunkNoiseSampler)this.this$0).getStartBlockX();
         int startBlockY = ((IChunkNoiseSampler)this.this$0).getStartBlockY();
         int startBlockZ = ((IChunkNoiseSampler)this.this$0).getStartBlockZ();
         int horizontalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getHorizontalCellBlockCount();
         int verticalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getVerticalCellBlockCount();
         int cellBlockX = pos.blockX() - startBlockX;
         int cellBlockY = pos.blockY() - startBlockY;
         int cellBlockZ = pos.blockZ() - startBlockZ;
         return cellBlockX >= 0
               && cellBlockY >= 0
               && cellBlockZ >= 0
               && cellBlockX < horizontalCellBlockCount
               && cellBlockY < verticalCellBlockCount
               && cellBlockZ < horizontalCellBlockCount
            ? this.values[((verticalCellBlockCount - 1 - cellBlockY) * horizontalCellBlockCount + cellBlockX) * horizontalCellBlockCount + cellBlockZ]
            : this.noiseFiller.compute(pos);
      } else {
         return (Double)original.call(new Object[]{pos});
      }
   }

   @Override
   public double c2me$getCached(int x, int y, int z, EvalType evalType) {
      if (evalType == EvalType.INTERPOLATION) {
         boolean isInInterpolationLoop = ((IChunkNoiseSampler)this.this$0).getIsInInterpolationLoop();
         if (isInInterpolationLoop) {
            int startBlockX = ((IChunkNoiseSampler)this.this$0).getStartBlockX();
            int startBlockY = ((IChunkNoiseSampler)this.this$0).getStartBlockY();
            int startBlockZ = ((IChunkNoiseSampler)this.this$0).getStartBlockZ();
            int horizontalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getHorizontalCellBlockCount();
            int verticalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getVerticalCellBlockCount();
            int cellBlockX = x - startBlockX;
            int cellBlockY = y - startBlockY;
            int cellBlockZ = z - startBlockZ;
            if (cellBlockX >= 0
               && cellBlockY >= 0
               && cellBlockZ >= 0
               && cellBlockX < horizontalCellBlockCount
               && cellBlockY < verticalCellBlockCount
               && cellBlockZ < horizontalCellBlockCount) {
               return this.values[((verticalCellBlockCount - 1 - cellBlockY) * horizontalCellBlockCount + cellBlockX) * horizontalCellBlockCount + cellBlockZ];
            }
         }
      }

      return Double.longBitsToDouble(9222769054270909007L);
   }

   @Override
   public boolean c2me$getCached(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
      if (evalType == EvalType.INTERPOLATION) {
         boolean isInInterpolationLoop = ((IChunkNoiseSampler)this.this$0).getIsInInterpolationLoop();
         if (isInInterpolationLoop) {
            int startBlockX = ((IChunkNoiseSampler)this.this$0).getStartBlockX();
            int startBlockY = ((IChunkNoiseSampler)this.this$0).getStartBlockY();
            int startBlockZ = ((IChunkNoiseSampler)this.this$0).getStartBlockZ();
            int horizontalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getHorizontalCellBlockCount();
            int verticalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getVerticalCellBlockCount();

            for (int i = 0; i < res.length; i++) {
               int cellBlockX = x[i] - startBlockX;
               int cellBlockY = y[i] - startBlockY;
               int cellBlockZ = z[i] - startBlockZ;
               if (cellBlockX < 0
                  || cellBlockY < 0
                  || cellBlockZ < 0
                  || cellBlockX >= horizontalCellBlockCount
                  || cellBlockY >= verticalCellBlockCount
                  || cellBlockZ >= horizontalCellBlockCount) {
                  System.out.println("partial cell cache hit");
                  return false;
               }

               res[i] = this.values[((verticalCellBlockCount - 1 - cellBlockY) * horizontalCellBlockCount + cellBlockX) * horizontalCellBlockCount + cellBlockZ];
            }
         }
      }

      return false;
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
      return "cache_all_in_cell";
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
