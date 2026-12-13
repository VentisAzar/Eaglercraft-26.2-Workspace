package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import com.ishland.c2me.opts.dfc.common.vif.EachApplierVanillaInterface;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.NoiseChunk.CacheOnce;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CacheOnce.class)
public abstract class MixinChunkNoiseSamplerCacheOnce implements IFastCacheLike {
   @Mutable
   @Shadow
   @Final
   private DensityFunction function;
   private double c2me$lastValue = Double.NaN;
   private int c2me$lastX = Integer.MIN_VALUE;
   private int c2me$lastY = Integer.MIN_VALUE;
   private int c2me$lastZ = Integer.MIN_VALUE;
   private int[] c2me$lastXa;
   private int[] c2me$lastYa;
   private int[] c2me$lastZa;
   private double[] c2me$lastValuea;

   @WrapMethod(method = "compute")
   private double wrapSample(FunctionContext pos, Operation<Double> original) {
      if (pos instanceof NoiseChunk) {
         return (Double)original.call(new Object[]{pos});
      }

      int blockX = pos.blockX();
      int blockY = pos.blockY();
      int blockZ = pos.blockZ();
      if (this.c2me$lastValuea != null) {
         for (int i = 0; i < this.c2me$lastValuea.length; i++) {
            if (this.c2me$lastXa[i] == blockX && this.c2me$lastYa[i] == blockY && this.c2me$lastZa[i] == blockZ) {
               return this.c2me$lastValuea[i];
            }
         }
      }

      if (!Double.isNaN(this.c2me$lastValue) && this.c2me$lastX == blockX && this.c2me$lastY == blockY && this.c2me$lastZ == blockZ) {
         return this.c2me$lastValue;
      }

      double sample = this.function.compute(pos);
      this.c2me$lastValue = sample;
      this.c2me$lastX = blockX;
      this.c2me$lastY = blockY;
      this.c2me$lastZ = blockZ;
      return sample;
   }

   @WrapMethod(method = "fillArray")
   private void wrapFill(double[] densities, ContextProvider applier, Operation<Void> original) {
      if (applier instanceof NoiseChunk) {
         original.call(new Object[]{densities, applier});
      } else if (!(applier instanceof EachApplierVanillaInterface ap)) {
         this.function.fillArray(densities, applier);
      } else {
         if (this.c2me$lastValuea != null
            && Arrays.equals(ap.getY(), this.c2me$lastYa)
            && Arrays.equals(ap.getX(), this.c2me$lastXa)
            && Arrays.equals(ap.getZ(), this.c2me$lastZa)) {
            System.arraycopy(this.c2me$lastValuea, 0, densities, 0, this.c2me$lastValuea.length);
         } else {
            this.function.fillArray(densities, applier);
            this.c2me$lastValuea = Arrays.copyOf(densities, densities.length);
            this.c2me$lastXa = ap.getX();
            this.c2me$lastYa = ap.getY();
            this.c2me$lastZa = ap.getZ();
         }
      }
   }

   @Override
   public double c2me$getCached(int x, int y, int z, EvalType evalType) {
      if (this.c2me$lastValuea != null) {
         for (int i = 0; i < this.c2me$lastValuea.length; i++) {
            if (this.c2me$lastXa[i] == x && this.c2me$lastYa[i] == y && this.c2me$lastZa[i] == z) {
               return this.c2me$lastValuea[i];
            }
         }
      }

      return !Double.isNaN(this.c2me$lastValue) && this.c2me$lastX == x && this.c2me$lastY == y && this.c2me$lastZ == z
         ? this.c2me$lastValue
         : Double.longBitsToDouble(9222769054270909007L);
   }

   @Override
   public boolean c2me$getCached(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
      if (this.c2me$lastValuea != null && Arrays.equals(y, this.c2me$lastYa) && Arrays.equals(x, this.c2me$lastXa) && Arrays.equals(z, this.c2me$lastZa)) {
         System.arraycopy(this.c2me$lastValuea, 0, res, 0, this.c2me$lastValuea.length);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void c2me$cache(int x, int y, int z, EvalType evalType, double cached) {
      this.c2me$lastValue = cached;
      this.c2me$lastX = x;
      this.c2me$lastY = y;
      this.c2me$lastZ = z;
   }

   @Override
   public void c2me$cache(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
      if (this.c2me$lastValuea != null && this.c2me$lastValuea.length == res.length) {
         System.arraycopy(res, 0, this.c2me$lastValuea, 0, this.c2me$lastValuea.length);
         System.arraycopy(x, 0, this.c2me$lastXa, 0, this.c2me$lastValuea.length);
         System.arraycopy(y, 0, this.c2me$lastYa, 0, this.c2me$lastValuea.length);
         System.arraycopy(z, 0, this.c2me$lastZa, 0, this.c2me$lastValuea.length);
      } else {
         this.c2me$lastValuea = Arrays.copyOf(res, res.length);
         this.c2me$lastXa = Arrays.copyOf(x, x.length);
         this.c2me$lastYa = Arrays.copyOf(y, y.length);
         this.c2me$lastZa = Arrays.copyOf(z, z.length);
      }
   }

   @Override
   public String c2me$describeCacheLike() {
      return "cache_once";
   }

   @Override
   public boolean c2me$isActualCache() {
      return true;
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
