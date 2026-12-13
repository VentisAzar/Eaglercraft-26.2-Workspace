package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;
import net.minecraft.world.level.levelgen.DensityFunctions.Marker;
import net.minecraft.world.level.levelgen.DensityFunctions.MarkerOrMarked;
import net.minecraft.world.level.levelgen.DensityFunctions.Marker.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Marker.class)
public abstract class MixinDFTWrapping implements IFastCacheLike, MarkerOrMarked {
   @Mutable
   @Shadow
   @Final
   private DensityFunction wrapped;

   @Shadow
   public abstract Type type();

   @Override
   public double c2me$getCached(int x, int y, int z, EvalType evalType) {
      return Double.longBitsToDouble(9222769054270909007L);
   }

   @Override
   public boolean c2me$getCached(double[] res, int[] x, int[] y, int[] z, EvalType evalType) {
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
      return switch (this.type()) {
         case FlatCache, CacheAllInCell, Cache2D, CacheOnce -> true;
         default -> false;
      };
   }

   @Override
   public DensityFunction c2me$getDelegate() {
      return this.wrapped;
   }

   @Override
   public String c2me$describeCacheLike() {
      return "wrapping, " + this.type().getSerializedName();
   }

   @Override
   public DensityFunction c2me$withDelegate(DensityFunction delegate) {
      return new Marker(this.type(), delegate);
   }

   public DensityFunction mapAll(Visitor visitor) {
      return visitor.apply(this.c2me$withDelegate(this.wrapped().mapAll(visitor)));
   }
}
