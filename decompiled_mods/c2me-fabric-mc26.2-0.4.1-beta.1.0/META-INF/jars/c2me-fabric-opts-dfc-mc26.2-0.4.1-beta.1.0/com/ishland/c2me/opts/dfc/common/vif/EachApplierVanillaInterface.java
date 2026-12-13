package com.ishland.c2me.opts.dfc.common.vif;

import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ducks.IArrayCacheCapable;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import java.util.Objects;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;

public class EachApplierVanillaInterface implements ContextProvider, IArrayCacheCapable {
   private final int[] x;
   private final int[] y;
   private final int[] z;
   private final EvalType type;
   private final ArrayCache cache;

   public EachApplierVanillaInterface(int[] x, int[] y, int[] z, EvalType type) {
      this(x, y, z, type, new ArrayCache());
   }

   public EachApplierVanillaInterface(int[] x, int[] y, int[] z, EvalType type, ArrayCache cache) {
      this.x = Objects.requireNonNull(x);
      this.y = Objects.requireNonNull(y);
      this.z = Objects.requireNonNull(z);
      this.type = Objects.requireNonNull(type);
      this.cache = Objects.requireNonNull(cache);
   }

   public FunctionContext forIndex(int index) {
      return new NoisePosVanillaInterface(this.x[index], this.y[index], this.z[index], this.type);
   }

   public void fillAllDirectly(double[] densities, DensityFunction densityFunction) {
      for (int i = 0; i < this.x.length; i++) {
         densities[i] = densityFunction.compute(this.forIndex(i));
      }
   }

   public int[] getX() {
      return this.x;
   }

   public int[] getY() {
      return this.y;
   }

   public int[] getZ() {
      return this.z;
   }

   public EvalType getType() {
      return this.type;
   }

   @Override
   public ArrayCache c2me$getArrayCache() {
      return this.cache;
   }
}
