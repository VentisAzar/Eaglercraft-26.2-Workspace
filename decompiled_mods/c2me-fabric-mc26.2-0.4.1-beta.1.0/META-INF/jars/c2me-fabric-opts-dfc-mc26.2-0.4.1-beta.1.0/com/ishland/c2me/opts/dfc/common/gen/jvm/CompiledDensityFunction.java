package com.ishland.c2me.opts.dfc.common.gen.jvm;

import com.google.common.base.Suppliers;
import com.ishland.c2me.opts.dfc.common.ducks.IBlendingAwareVisitor;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;

public class CompiledDensityFunction extends SubCompiledDensityFunction {
   private final CompiledEntry compiledEntry;

   public CompiledDensityFunction(CompiledEntry compiledEntry, DensityFunction blendingFallback) {
      super(compiledEntry, compiledEntry, blendingFallback);
      this.compiledEntry = Objects.requireNonNull(compiledEntry);
   }

   private CompiledDensityFunction(CompiledEntry compiledEntry, Supplier<DensityFunction> blendingFallback) {
      super(compiledEntry, compiledEntry, blendingFallback);
      this.compiledEntry = Objects.requireNonNull(compiledEntry);
   }

   @Override
   public DensityFunction mapChildren(Visitor visitor) {
      if (visitor instanceof IBlendingAwareVisitor blendingAwareVisitor && blendingAwareVisitor.c2me$isBlendingEnabled()) {
         DensityFunction fallback1 = this.getFallback();
         if (fallback1 == null) {
            throw new IllegalStateException("blendingFallback is no more");
         } else {
            return visitor.apply(fallback1);
         }
      } else {
         boolean modified = false;
         Object[] args = this.compiledEntry.getArgs();

         for (int i = 0; i < args.length; i++) {
            Object next = args[i];
            if (next instanceof DensityFunction df && !(df instanceof IFastCacheLike)) {
               DensityFunction applied = visitor.apply(df);
               if (df != applied) {
                  args[i] = applied;
                  modified = true;
               }
            }

            if (next instanceof NoiseHolder noise) {
               NoiseHolder applied = visitor.visitNoise(noise);
               if (noise != applied) {
                  args[i] = applied;
                  modified = true;
               }
            }
         }

         for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof IFastCacheLike cacheLike) {
               DensityFunction applied = visitor.apply(cacheLike);
               if (applied == cacheLike.c2me$getDelegate()) {
                  args[i] = null;
                  modified = true;
               } else {
                  if (!(applied instanceof IFastCacheLike newCacheLike)) {
                     throw new UnsupportedOperationException("Unsupported transformation on Wrapping node");
                  }

                  args[i] = newCacheLike;
                  modified = true;
               }
            }
         }

         Supplier<DensityFunction> fallback = this.blendingFallback != null ? Suppliers.memoize(() -> {
            DensityFunction densityFunction = this.blendingFallback.get();
            return densityFunction != null ? visitor.apply(densityFunction) : null;
         }) : null;
         if (fallback != this.blendingFallback) {
            modified = true;
         }

         return modified ? new CompiledDensityFunction(this.compiledEntry.newInstance(args), fallback) : this;
      }
   }

   @Override
   public DensityFunction mapAll(Visitor visitor) {
      if (visitor instanceof IBlendingAwareVisitor blendingAwareVisitor && blendingAwareVisitor.c2me$isBlendingEnabled()) {
         DensityFunction fallback1 = this.getFallback();
         if (fallback1 == null) {
            throw new IllegalStateException("blendingFallback is no more");
         } else {
            return fallback1.mapAll(visitor);
         }
      } else {
         boolean modified = false;
         Object[] args = this.compiledEntry.getArgs();

         for (int i = 0; i < args.length; i++) {
            Object next = args[i];
            if (next instanceof DensityFunction df && !(df instanceof IFastCacheLike)) {
               DensityFunction applied = df.mapAll(visitor);
               if (df != applied) {
                  args[i] = applied;
                  modified = true;
               }
            }

            if (next instanceof NoiseHolder noise) {
               NoiseHolder applied = visitor.visitNoise(noise);
               if (noise != applied) {
                  args[i] = applied;
                  modified = true;
               }
            }
         }

         for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof IFastCacheLike cacheLike) {
               DensityFunction applied = visitor.apply(cacheLike);
               if (applied == cacheLike.c2me$getDelegate()) {
                  args[i] = null;
                  modified = true;
               } else {
                  if (!(applied instanceof IFastCacheLike newCacheLike)) {
                     throw new UnsupportedOperationException("Unsupported transformation on Wrapping node");
                  }

                  args[i] = newCacheLike;
                  modified = true;
               }
            }
         }

         Supplier<DensityFunction> fallback = this.blendingFallback != null ? Suppliers.memoize(() -> {
            DensityFunction densityFunction = this.blendingFallback.get();
            return densityFunction != null ? densityFunction.mapAll(visitor) : null;
         }) : null;
         if (fallback != this.blendingFallback) {
            modified = true;
         }

         return modified ? new CompiledDensityFunction(this.compiledEntry.newInstance(args), fallback) : this;
      }
   }
}
