package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.Aquifer.FluidPicker;
import net.minecraft.world.level.levelgen.Aquifer.NoiseBasedAquifer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NoiseBasedAquifer.class)
public interface IAquiferSamplerImpl {
   @Accessor("minGridX")
   int getStartX();

   @Accessor("minGridY")
   int getStartY();

   @Accessor("minGridZ")
   int getStartZ();

   @Accessor("gridSizeX")
   int getSizeX();

   @Accessor("gridSizeZ")
   int getSizeZ();

   @Accessor("aquiferLocationCache")
   long[] getBlockPositions();

   @Accessor("positionalRandomFactory")
   PositionalRandomFactory getRandomDeriver();

   @Accessor("globalFluidPicker")
   FluidPicker getFluidLevelSampler();

   @Accessor("skipSamplingAboveY")
   int getSamplingYLowPassCutoff();

   @Invoker("gridX")
   static int invokeGetLocalX(int i) {
      throw new AbstractMethodError();
   }

   @Invoker("gridY")
   static int invokeGetLocalY(int i) {
      throw new AbstractMethodError();
   }

   @Invoker("gridZ")
   static int invokeGetLocalZ(int i) {
      throw new AbstractMethodError();
   }
}
