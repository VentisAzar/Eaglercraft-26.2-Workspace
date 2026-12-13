package com.seibel.distanthorizons.common.wrappers.worldGeneration;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.SimpleFunction;
import net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;
import net.minecraft.world.level.levelgen.DensityFunctions.MarkerOrMarked;
import org.jetbrains.annotations.NotNull;

public final class RoughSurfaceDensitySampler {
   public static final DhLogger LOGGER = new DhLoggerBuilder()
      .name("LOD World Gen - Rough Surface Sampler")
      .fileLevelConfig(Config.Common.Logging.logWorldGenEventToFile)
      .build();
   private static final AtomicBoolean UNCACHED_FALLBACK_ERROR_LOGGED_REF = new AtomicBoolean(false);
   private boolean useUncachedFallback = false;
   private final DensityFunction density;
   private final ThreadLocal<RoughSurfaceDensitySampler.DhCacheContainer> cacheThreadLocal = new ThreadLocal<>();

   public RoughSurfaceDensitySampler(DensityFunction density) {
      this.density = density;
   }

   public void createThreadLocal() {
      if (!this.useUncachedFallback) {
         if (this.cacheThreadLocal.get() != null) {
            throw new IllegalStateException("Rough surface sampling is already active");
         }

         try {
            this.cacheThreadLocal.set(new RoughSurfaceDensitySampler.DhCacheContainer(this.density.mapAll(new RoughSurfaceDensitySampler.DhCacheVisitor())));
         } catch (Exception e) {
            if (!UNCACHED_FALLBACK_ERROR_LOGGED_REF.getAndSet(true)) {
               LOGGER.warn("Failed to create cached rough sampler, falling back to slower uncached version. Message: [" + e.getMessage() + "].", e);
            }

            this.useUncachedFallback = true;
         }
      }
   }

   public void removeThreadLocal() {
      this.cacheThreadLocal.remove();
   }

   public double sampleValue(int blockX, int blockY, int blockZ) {
      if (this.useUncachedFallback) {
         return this.density.compute(new SinglePointContext(blockX, blockY, blockZ));
      }

      RoughSurfaceDensitySampler.DhCacheContainer cacheContainer = this.cacheThreadLocal.get();
      if (cacheContainer == null) {
         throw new IllegalStateException("Rough surface sampling is not active");
      }

      cacheContainer.sampleContext.blockX = blockX;
      cacheContainer.sampleContext.blockY = blockY;
      cacheContainer.sampleContext.blockZ = blockZ;
      return cacheContainer.densityFunction.compute(cacheContainer.sampleContext);
   }

   private static final class DhCacheContainer {
      private final DensityFunction densityFunction;
      private final RoughSurfaceDensitySampler.DhSampleContext sampleContext = new RoughSurfaceDensitySampler.DhSampleContext();

      private DhCacheContainer(DensityFunction densityFunction) {
         this.densityFunction = densityFunction;
      }
   }

   private static final class DhCacheVisitor implements Visitor {
      private final Map<DensityFunction, DensityFunction> mapped = new HashMap<>();

      @NotNull
      public DensityFunction apply(@NotNull DensityFunction densityFunction) {
         return this.mapped
            .computeIfAbsent(
               densityFunction,
               input -> (DensityFunction)(input instanceof MarkerOrMarked
                  ? new RoughSurfaceDensitySampler.DhCachedFunction(((MarkerOrMarked)input).wrapped())
                  : input)
            );
      }
   }

   private static final class DhCachedFunction implements SimpleFunction {
      private final DensityFunction densityFunction;
      private int blockX = 0;
      private int blockY = 0;
      private int blockZ = 0;
      private double cachedValue = 0.0;
      private boolean hasCachedValue = false;
      private boolean cacheMatchesBlockY = false;

      private DhCachedFunction(DensityFunction densityFunction) {
         this.densityFunction = densityFunction;
      }

      public double compute(FunctionContext functionContext) {
         if (!(functionContext instanceof RoughSurfaceDensitySampler.DhSampleContext sampleContext)) {
            return this.densityFunction.compute(functionContext);
         } else if (this.hasCachedValue
            && this.blockX == sampleContext.blockX
            && this.blockZ == sampleContext.blockZ
            && (!this.cacheMatchesBlockY || this.blockY == sampleContext.blockY)) {
            if (this.cacheMatchesBlockY) {
               sampleContext.yReads++;
            }

            return this.cachedValue;
         } else {
            return this.sample(sampleContext);
         }
      }

      private double sample(RoughSurfaceDensitySampler.DhSampleContext point) {
         long beforeYReads = point.yReads;
         double result = this.densityFunction.compute(point);
         this.blockX = point.blockX;
         this.blockY = point.blockY;
         this.blockZ = point.blockZ;
         this.cachedValue = result;
         this.cacheMatchesBlockY = beforeYReads != point.yReads;
         this.hasCachedValue = true;
         return result;
      }

      public void fillArray(double @NotNull [] output, @NotNull ContextProvider provider) {
         this.densityFunction.fillArray(output, provider);
      }

      public double minValue() {
         return this.densityFunction.minValue();
      }

      public double maxValue() {
         return this.densityFunction.maxValue();
      }

      @NotNull
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return this.densityFunction.codec();
      }
   }

   private static final class DhSampleContext implements FunctionContext {
      private int blockX;
      private int blockY;
      private int blockZ;
      private long yReads;

      public int blockX() {
         return this.blockX;
      }

      public int blockY() {
         this.yReads++;
         return this.blockY;
      }

      public int blockZ() {
         return this.blockZ;
      }
   }
}
