package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.opts.dfc.common.ducks.IArrayCacheCapable;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunctions.Ap2;
import net.minecraft.world.level.levelgen.DensityFunctions.TwoArgumentSimpleFunction.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Ap2.class)
public class MixinDFTBinaryOperation {
   @Shadow
   @Final
   private Type type;
   @Shadow
   @Final
   private DensityFunction argument1;
   @Shadow
   @Final
   private DensityFunction argument2;

   @Inject(method = "fillArray", at = @At("HEAD"), cancellable = true)
   private void wrapFill(double[] densities, ContextProvider applier, CallbackInfo ci) {
      if (this.type == Type.ADD) {
         this.argument1.fillArray(densities, applier);
         ArrayCache arrayCache = applier instanceof IArrayCacheCapable arrayCacheCapable ? arrayCacheCapable.c2me$getArrayCache() : null;
         double[] ds;
         if (arrayCache != null) {
            ds = arrayCache.getDoubleArray(densities.length, false);
         } else {
            ds = new double[densities.length];
         }

         this.argument2.fillArray(ds, applier);

         for (int i = 0; i < densities.length; i++) {
            densities[i] += ds[i];
         }

         if (arrayCache != null) {
            arrayCache.recycle(ds);
         }

         ci.cancel();
      }
   }
}
