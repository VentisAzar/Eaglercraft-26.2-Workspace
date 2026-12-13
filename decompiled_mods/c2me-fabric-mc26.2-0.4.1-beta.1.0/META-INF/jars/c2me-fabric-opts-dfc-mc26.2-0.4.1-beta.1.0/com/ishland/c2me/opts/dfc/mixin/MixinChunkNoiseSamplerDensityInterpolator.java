package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.base.mixin.access.IChunkNoiseSampler;
import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import com.ishland.c2me.opts.dfc.common.vif.NoisePosVanillaInterface;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.NoiseChunk.NoiseInterpolator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(NoiseInterpolator.class)
public abstract class MixinChunkNoiseSamplerDensityInterpolator implements IFastCacheLike {
   @Shadow
   @Final
   private NoiseChunk this$0;
   @Shadow
   private double noise000;
   @Shadow
   private double noise100;
   @Shadow
   private double noise010;
   @Shadow
   private double noise110;
   @Shadow
   private double noise001;
   @Shadow
   private double noise101;
   @Shadow
   private double noise011;
   @Shadow
   private double noise111;
   @Shadow
   private double value;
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
         boolean isSamplingForCaches = ((IChunkNoiseSampler)this.this$0).getIsSamplingForCaches();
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
         return isSamplingForCaches
            ? Mth.lerp3(
               (double)cellBlockX / horizontalCellBlockCount,
               (double)cellBlockY / verticalCellBlockCount,
               (double)cellBlockZ / horizontalCellBlockCount,
               this.noise000,
               this.noise100,
               this.noise010,
               this.noise110,
               this.noise001,
               this.noise101,
               this.noise011,
               this.noise111
            )
            : this.value;
      } else {
         return (Double)original.call(new Object[]{pos});
      }
   }

   @Override
   public double c2me$getCached(int x, int y, int z, EvalType evalType) {
      if (evalType == EvalType.INTERPOLATION) {
         boolean isInInterpolationLoop = ((IChunkNoiseSampler)this.this$0).getIsInInterpolationLoop();
         if (isInInterpolationLoop) {
            if (((IChunkNoiseSampler)this.this$0).getIsSamplingForCaches()) {
               int startBlockX = ((IChunkNoiseSampler)this.this$0).getStartBlockX();
               int startBlockY = ((IChunkNoiseSampler)this.this$0).getStartBlockY();
               int startBlockZ = ((IChunkNoiseSampler)this.this$0).getStartBlockZ();
               int horizontalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getHorizontalCellBlockCount();
               int verticalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getVerticalCellBlockCount();
               int cellBlockX = x - startBlockX;
               int cellBlockY = y - startBlockY;
               int cellBlockZ = z - startBlockZ;
               return Mth.lerp3(
                  (double)cellBlockX / horizontalCellBlockCount,
                  (double)cellBlockY / verticalCellBlockCount,
                  (double)cellBlockZ / horizontalCellBlockCount,
                  this.noise000,
                  this.noise100,
                  this.noise010,
                  this.noise110,
                  this.noise001,
                  this.noise101,
                  this.noise011,
                  this.noise111
               );
            } else {
               return this.value;
            }
         } else {
            throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
         }
      } else {
         return Double.longBitsToDouble(9222769054270909007L);
      }
   }

   @Override
   public boolean c2me$getCached(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
      if (evalType == EvalType.INTERPOLATION) {
         boolean isInInterpolationLoop = ((IChunkNoiseSampler)this.this$0).getIsInInterpolationLoop();
         if (isInInterpolationLoop) {
            if (!((IChunkNoiseSampler)this.this$0).getIsSamplingForCaches()) {
               return false;
            }

            int startBlockX = ((IChunkNoiseSampler)this.this$0).getStartBlockX();
            int startBlockY = ((IChunkNoiseSampler)this.this$0).getStartBlockY();
            int startBlockZ = ((IChunkNoiseSampler)this.this$0).getStartBlockZ();
            double horizontalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getHorizontalCellBlockCount();
            double verticalCellBlockCount = ((IChunkNoiseSampler)this.this$0).getVerticalCellBlockCount();

            for (int i = 0; i < res.length; i++) {
               int cellBlockX = x[i] - startBlockX;
               int cellBlockY = y[i] - startBlockY;
               int cellBlockZ = z[i] - startBlockZ;
               res[i] = Mth.lerp3(
                  cellBlockX / horizontalCellBlockCount,
                  cellBlockY / verticalCellBlockCount,
                  cellBlockZ / horizontalCellBlockCount,
                  this.noise000,
                  this.noise100,
                  this.noise010,
                  this.noise110,
                  this.noise001,
                  this.noise101,
                  this.noise011,
                  this.noise111
               );
            }

            return true;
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
      return false;
   }

   @Override
   public String c2me$describeCacheLike() {
      return "interpolated";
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
