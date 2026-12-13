package com.ishland.c2me.opts.dfc.common.gen;

import com.ishland.c2me.opts.dfc.common.ducks.IBlendingAwareVisitor;
import java.util.Objects;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;

public class DelegatingBlendingAwareVisitor implements IBlendingAwareVisitor, Visitor {
   private final Visitor delegate;
   private final boolean blendingEnabled;

   public DelegatingBlendingAwareVisitor(Visitor delegate, boolean blendingEnabled) {
      this.delegate = Objects.requireNonNull(delegate);
      this.blendingEnabled = blendingEnabled;
   }

   public DensityFunction apply(DensityFunction densityFunction) {
      return this.delegate.apply(densityFunction);
   }

   public NoiseHolder visitNoise(NoiseHolder noiseDensityFunction) {
      return this.delegate.visitNoise(noiseDensityFunction);
   }

   @Override
   public boolean c2me$isBlendingEnabled() {
      return this.blendingEnabled;
   }
}
