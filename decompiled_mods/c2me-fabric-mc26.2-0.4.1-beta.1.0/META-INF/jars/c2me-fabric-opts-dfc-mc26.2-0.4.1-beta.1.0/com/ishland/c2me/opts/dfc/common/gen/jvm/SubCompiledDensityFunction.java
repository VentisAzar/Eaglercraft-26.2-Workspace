package com.ishland.c2me.opts.dfc.common.gen.jvm;

import com.google.common.base.Suppliers;
import com.ishland.c2me.base.mixin.access.IChunkNoiseSampler;
import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IArrayCacheCapable;
import com.ishland.c2me.opts.dfc.common.ducks.IBlendingAwareVisitor;
import com.ishland.c2me.opts.dfc.common.ducks.ICoordinatesFilling;
import com.ishland.c2me.opts.dfc.common.ducks.IPreloadedCoordinates;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import com.ishland.c2me.opts.dfc.common.vif.EachApplierVanillaInterface;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SubCompiledDensityFunction implements DensityFunction {
   private static final Logger LOGGER = LoggerFactory.getLogger(SubCompiledDensityFunction.class);
   private final ISingleMethod singleMethod;
   private final IMultiMethod multiMethod;
   protected final Supplier<DensityFunction> blendingFallback;

   public SubCompiledDensityFunction(ISingleMethod singleMethod, IMultiMethod multiMethod, DensityFunction blendingFallback) {
      this(singleMethod, multiMethod, unwrap(blendingFallback));
   }

   protected SubCompiledDensityFunction(ISingleMethod singleMethod, IMultiMethod multiMethod, Supplier<DensityFunction> blendingFallback) {
      this.singleMethod = Objects.requireNonNull(singleMethod);
      this.multiMethod = Objects.requireNonNull(multiMethod);
      this.blendingFallback = blendingFallback;
   }

   private static Supplier<DensityFunction> unwrap(DensityFunction densityFunction) {
      if (densityFunction instanceof SubCompiledDensityFunction scdf) {
         return scdf.blendingFallback;
      } else {
         return densityFunction != null ? Suppliers.ofInstance(densityFunction) : null;
      }
   }

   public double compute(FunctionContext pos) {
      if (pos instanceof NoiseChunk sampler && !((IChunkNoiseSampler)sampler).getBlender().isEmpty()) {
         DensityFunction fallback = this.getFallback();
         if (fallback == null) {
            throw new IllegalStateException("blendingFallback is no more");
         } else {
            return fallback.compute(pos);
         }
      } else {
         return this.singleMethod.evalSingle(pos.blockX(), pos.blockY(), pos.blockZ(), EvalType.from(pos));
      }
   }

   public void fillArray(double[] densities, ContextProvider applier) {
      if (applier instanceof NoiseChunk sampler && !((IChunkNoiseSampler)sampler).getBlender().isEmpty()) {
         DensityFunction fallback = this.getFallback();
         if (fallback == null) {
            throw new IllegalStateException("blendingFallback is no more");
         }

         fallback.fillArray(densities, applier);
      } else if (applier instanceof EachApplierVanillaInterface vanillaInterface) {
         this.multiMethod
            .evalMulti(
               densities,
               vanillaInterface.getX(),
               vanillaInterface.getY(),
               vanillaInterface.getZ(),
               EvalType.from(applier),
               vanillaInterface.c2me$getArrayCache()
            );
      } else {
         ArrayCache cache = applier instanceof IArrayCacheCapable cacheCapable ? cacheCapable.c2me$getArrayCache() : new ArrayCache();
         int[] y;
         int[] z;
         int[] x;
         if (applier instanceof IPreloadedCoordinates preloadedCoordinates) {
            x = preloadedCoordinates.c2me$getXArray();
            y = preloadedCoordinates.c2me$getYArray();
            z = preloadedCoordinates.c2me$getZArray();
         } else {
            x = cache.getIntArray(densities.length, false);
            y = cache.getIntArray(densities.length, false);
            z = cache.getIntArray(densities.length, false);
            if (applier instanceof ICoordinatesFilling coordinatesFilling) {
               coordinatesFilling.c2me$fillCoordinates(x, y, z);
            } else {
               for (int i = 0; i < densities.length; i++) {
                  FunctionContext pos = applier.forIndex(i);
                  x[i] = pos.blockX();
                  y[i] = pos.blockY();
                  z[i] = pos.blockZ();
               }
            }
         }

         this.multiMethod.evalMulti(densities, x, y, z, EvalType.from(applier), cache);
      }
   }

   public DensityFunction mapChildren(Visitor visitor) {
      if (this.getClass() != SubCompiledDensityFunction.class) {
         throw new AbstractMethodError();
      }

      if (visitor instanceof IBlendingAwareVisitor blendingAwareVisitor && blendingAwareVisitor.c2me$isBlendingEnabled()) {
         DensityFunction fallback1 = this.getFallback();
         if (fallback1 == null) {
            throw new IllegalStateException("blendingFallback is no more");
         } else {
            return visitor.apply(fallback1);
         }
      } else {
         boolean modified = false;
         Supplier<DensityFunction> fallback = this.blendingFallback != null ? Suppliers.memoize(() -> {
            DensityFunction densityFunction = this.blendingFallback.get();
            return densityFunction != null ? visitor.apply(densityFunction) : null;
         }) : null;
         if (fallback != this.blendingFallback) {
            modified = true;
         }

         return modified ? new SubCompiledDensityFunction(this.singleMethod, this.multiMethod, fallback) : this;
      }
   }

   public DensityFunction mapAll(Visitor visitor) {
      if (this.getClass() != SubCompiledDensityFunction.class) {
         throw new AbstractMethodError();
      }

      if (visitor instanceof IBlendingAwareVisitor blendingAwareVisitor && blendingAwareVisitor.c2me$isBlendingEnabled()) {
         DensityFunction fallback1 = this.getFallback();
         if (fallback1 == null) {
            throw new IllegalStateException("blendingFallback is no more");
         } else {
            return fallback1.mapAll(visitor);
         }
      } else {
         boolean modified = false;
         Supplier<DensityFunction> fallback = this.blendingFallback != null ? Suppliers.memoize(() -> {
            DensityFunction densityFunction = this.blendingFallback.get();
            return densityFunction != null ? densityFunction.mapAll(visitor) : null;
         }) : null;
         if (fallback != this.blendingFallback) {
            modified = true;
         }

         return modified ? new SubCompiledDensityFunction(this.singleMethod, this.multiMethod, fallback) : this;
      }
   }

   public double minValue() {
      return Double.MIN_VALUE;
   }

   public double maxValue() {
      return Double.MAX_VALUE;
   }

   public KeyDispatchDataCodec<? extends DensityFunction> codec() {
      throw new UnsupportedOperationException();
   }

   protected DensityFunction getFallback() {
      return this.blendingFallback != null ? this.blendingFallback.get() : null;
   }
}
