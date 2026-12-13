package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.base.mixin.access.IChunkNoiseSamplerDensityInterpolator;
import com.ishland.c2me.opts.dfc.common.ducks.IArrayCacheCapable;
import com.ishland.c2me.opts.dfc.common.ducks.ICoordinatesFilling;
import com.ishland.c2me.opts.dfc.common.ducks.IPreloadedCoordinates;
import com.ishland.c2me.opts.dfc.common.ducks.NoiseRouterExtension;
import com.ishland.c2me.opts.dfc.common.gen.DelegatingBlendingAwareVisitor;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.List;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;
import net.minecraft.world.level.levelgen.DensityFunctions.Marker;
import net.minecraft.world.level.levelgen.NoiseChunk.NoiseInterpolator;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseChunk.class)
public abstract class MixinChunkNoiseSampler implements IArrayCacheCapable, ICoordinatesFilling, IPreloadedCoordinates {
   @Shadow
   @Final
   private int cellHeight;
   @Shadow
   @Final
   private int cellWidth;
   @Shadow
   private int cellStartBlockY;
   @Shadow
   private int cellStartBlockX;
   @Shadow
   private int cellStartBlockZ;
   @Shadow
   private boolean interpolating;
   @Unique
   private int c2me$oldStartBlockX = Integer.MAX_VALUE;
   @Unique
   private int c2me$oldStartBlockY = Integer.MAX_VALUE;
   @Unique
   private int c2me$oldStartBlockZ = Integer.MAX_VALUE;
   @Unique
   private int[] c2me$cachedXArray;
   @Unique
   private int[] c2me$cachedYArray;
   @Unique
   private int[] c2me$cachedZArray;
   @Unique
   NoiseInterpolator[] c2me$interpolatorsArray;
   @Shadow
   @Final
   private List<NoiseInterpolator> interpolators;
   @Shadow
   private int inCellY;
   @Shadow
   private int inCellX;
   @Shadow
   private int inCellZ;
   @Shadow
   private long interpolationCounter;
   @Shadow
   @Final
   private Blender blender;
   private final ArrayCache c2me$arrayCache = new ArrayCache();

   @Override
   public ArrayCache c2me$getArrayCache() {
      return this.c2me$arrayCache != null ? this.c2me$arrayCache : new ArrayCache();
   }

   @Override
   public void c2me$fillCoordinates(int[] x, int[] y, int[] z) {
      int index = 0;

      for (int i = this.cellHeight - 1; i >= 0; i--) {
         int blockY = this.cellStartBlockY + i;

         for (int j = 0; j < this.cellWidth; j++) {
            int blockX = this.cellStartBlockX + j;

            for (int k = 0; k < this.cellWidth; k++) {
               int blockZ = this.cellStartBlockZ + k;
               x[index] = blockX;
               y[index] = blockY;
               z[index] = blockZ;
               index++;
            }
         }
      }
   }

   @Unique
   private void c2me$reloadCachedArrays() {
      if (this.c2me$cachedXArray == null || this.c2me$cachedYArray == null || this.c2me$cachedZArray == null) {
         int length = this.cellWidth * this.cellWidth * this.cellHeight;
         ArrayCache arrayCache = this.c2me$getArrayCache();
         this.c2me$cachedXArray = arrayCache.getIntArray(length, false);
         this.c2me$cachedYArray = arrayCache.getIntArray(length, false);
         this.c2me$cachedZArray = arrayCache.getIntArray(length, false);
      }

      if (this.c2me$oldStartBlockX != this.cellStartBlockX
         || this.c2me$oldStartBlockY != this.cellStartBlockY
         || this.c2me$oldStartBlockZ != this.cellStartBlockZ) {
         this.c2me$fillCoordinates(this.c2me$cachedXArray, this.c2me$cachedYArray, this.c2me$cachedZArray);
         this.c2me$oldStartBlockX = this.cellStartBlockX;
         this.c2me$oldStartBlockY = this.cellStartBlockY;
         this.c2me$oldStartBlockZ = this.cellStartBlockZ;
      }
   }

   @Override
   public int[] c2me$getXArray() {
      this.c2me$reloadCachedArrays();
      return this.c2me$cachedXArray;
   }

   @Override
   public int[] c2me$getYArray() {
      this.c2me$reloadCachedArrays();
      return this.c2me$cachedYArray;
   }

   @Override
   public int[] c2me$getZArray() {
      this.c2me$reloadCachedArrays();
      return this.c2me$cachedZArray;
   }

   @Inject(method = "wrapNew", at = @At("HEAD"))
   private void protectInterpolationLoop(DensityFunction function, CallbackInfoReturnable<DensityFunction> cir) {
      if (this.interpolating && function instanceof Marker) {
         throw new IllegalStateException("Cannot create more wrapping during interpolation loop");
      }
   }

   @ModifyArg(
      method = "<init>",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/levelgen/NoiseRouter;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/NoiseRouter;"
      )
   )
   private Visitor modifyVisitor1(Visitor visitor) {
      return this.c2me$getDelegatingBlendingAwareVisitor(visitor);
   }

   @Unique
   @NotNull
   private DelegatingBlendingAwareVisitor c2me$getDelegatingBlendingAwareVisitor(Visitor visitor) {
      return new DelegatingBlendingAwareVisitor(visitor, !this.blender.isEmpty());
   }

   @ModifyArg(
      method = {"<init>", "cachedClimateSampler"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/levelgen/DensityFunction;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
      ),
      require = 7,
      expect = 7
   )
   private Visitor modifyVisitor2(Visitor visitor) {
      return this.c2me$getDelegatingBlendingAwareVisitor(visitor);
   }

   @WrapOperation(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(
               id = "cacheAllInCell",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;cacheAllInCell(Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "add",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;add(Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "finalDensity",
               method = "Lnet/minecraft/world/level/levelgen/NoiseRouter;finalDensity()Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "BeardifierINSTANCE",
               field = "Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;INSTANCE:Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;"
            ),
            @Definition(
               id = "apply",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunction;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            )
      }
   )
   @Expression("cacheAllInCell(add(@(?.finalDensity()), BeardifierINSTANCE)).apply(?)")
   private DensityFunction wrapFinalFinalDensity0(
      NoiseRouter instance, Operation<DensityFunction> original, @Share("c2me-dfc:finalFinalDensity") LocalRef<DensityFunction> finalFinalDensity
   ) {
      DensityFunction densityFunction = ((NoiseRouterExtension)instance).c2me$getFinalFinalDensity();
      if (densityFunction != null) {
         finalFinalDensity.set(densityFunction);
         return null;
      } else {
         return (DensityFunction)original.call(new Object[]{instance});
      }
   }

   @WrapOperation(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(
               id = "cacheAllInCell",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;cacheAllInCell(Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "add",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;add(Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "finalDensity",
               method = "Lnet/minecraft/world/level/levelgen/NoiseRouter;finalDensity()Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "BeardifierINSTANCE",
               field = "Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;INSTANCE:Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;"
            ),
            @Definition(
               id = "apply",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunction;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            )
      }
   )
   @Expression("cacheAllInCell(@(add(?.finalDensity(), BeardifierINSTANCE))).apply(?)")
   private DensityFunction wrapFinalFinalDensity1(
      DensityFunction a,
      DensityFunction b,
      Operation<DensityFunction> original,
      @Share("c2me-dfc:finalFinalDensity") LocalRef<DensityFunction> finalFinalDensity
   ) {
      return finalFinalDensity.get() != null ? null : (DensityFunction)original.call(new Object[]{a, b});
   }

   @WrapOperation(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(
               id = "cacheAllInCell",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;cacheAllInCell(Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "add",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;add(Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "finalDensity",
               method = "Lnet/minecraft/world/level/levelgen/NoiseRouter;finalDensity()Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "BeardifierINSTANCE",
               field = "Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;INSTANCE:Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;"
            ),
            @Definition(
               id = "apply",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunction;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            )
      }
   )
   @Expression("@(cacheAllInCell(add(?.finalDensity(), BeardifierINSTANCE))).apply(?)")
   private DensityFunction wrapFinalFinalDensity2(
      DensityFunction inputFunction, Operation<DensityFunction> original, @Share("c2me-dfc:finalFinalDensity") LocalRef<DensityFunction> finalFinalDensity
   ) {
      return finalFinalDensity.get() != null ? null : (DensityFunction)original.call(new Object[]{inputFunction});
   }

   @WrapOperation(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(
               id = "cacheAllInCell",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;cacheAllInCell(Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "add",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunctions;add(Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "finalDensity",
               method = "Lnet/minecraft/world/level/levelgen/NoiseRouter;finalDensity()Lnet/minecraft/world/level/levelgen/DensityFunction;"
            ),
            @Definition(
               id = "BeardifierINSTANCE",
               field = "Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;INSTANCE:Lnet/minecraft/world/level/levelgen/DensityFunctions$BeardifierMarker;"
            ),
            @Definition(
               id = "apply",
               method = "Lnet/minecraft/world/level/levelgen/DensityFunction;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/DensityFunction;"
            )
      }
   )
   @Expression("@(cacheAllInCell(add(?.finalDensity(), BeardifierINSTANCE)).apply(?))")
   private DensityFunction wrapFinalFinalDensity3(
      DensityFunction instance,
      Visitor densityFunctionVisitor,
      Operation<DensityFunction> original,
      @Share("c2me-dfc:finalFinalDensity") LocalRef<DensityFunction> finalFinalDensity
   ) {
      return finalFinalDensity.get() != null
         ? (DensityFunction)finalFinalDensity.get()
         : (DensityFunction)original.call(new Object[]{instance, densityFunctionVisitor});
   }

   private NoiseInterpolator[] c2me$initInterpolatorsArray() {
      NoiseInterpolator[] interpolatorsArray = this.c2me$interpolatorsArray;
      if (interpolatorsArray == null) {
         interpolatorsArray = this.c2me$interpolatorsArray = this.interpolators.toArray(NoiseInterpolator[]::new);
      }

      return interpolatorsArray;
   }

   @Overwrite
   public void updateForY(int blockY, double deltaY) {
      this.inCellY = blockY - this.cellStartBlockY;

      for (NoiseInterpolator densityInterpolator : this.c2me$initInterpolatorsArray()) {
         ((IChunkNoiseSamplerDensityInterpolator)densityInterpolator).invokeInterpolateY(deltaY);
      }
   }

   @Overwrite
   public void updateForX(int blockX, double deltaX) {
      this.inCellX = blockX - this.cellStartBlockX;

      for (NoiseInterpolator densityInterpolator : this.c2me$initInterpolatorsArray()) {
         ((IChunkNoiseSamplerDensityInterpolator)densityInterpolator).invokeInterpolateX(deltaX);
      }
   }

   @Overwrite
   public void updateForZ(int blockZ, double deltaZ) {
      this.inCellZ = blockZ - this.cellStartBlockZ;
      this.interpolationCounter++;

      for (NoiseInterpolator densityInterpolator : this.c2me$initInterpolatorsArray()) {
         ((IChunkNoiseSamplerDensityInterpolator)densityInterpolator).invokeInterpolateZ(deltaZ);
      }
   }

   @Overwrite
   public void swapSlices() {
      for (NoiseInterpolator densityInterpolator : this.c2me$initInterpolatorsArray()) {
         ((IChunkNoiseSamplerDensityInterpolator)densityInterpolator).invokeSwapBuffers();
      }
   }
}
