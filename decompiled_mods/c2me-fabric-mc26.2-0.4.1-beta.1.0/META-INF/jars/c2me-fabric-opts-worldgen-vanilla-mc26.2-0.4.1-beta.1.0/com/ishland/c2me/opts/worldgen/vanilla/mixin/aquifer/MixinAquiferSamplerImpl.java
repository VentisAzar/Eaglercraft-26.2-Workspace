package com.ishland.c2me.opts.worldgen.vanilla.mixin.aquifer;

import com.ishland.c2me.opts.worldgen.general.common.random_instances.RandomUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.Aquifer.FluidPicker;
import net.minecraft.world.level.levelgen.Aquifer.FluidStatus;
import net.minecraft.world.level.levelgen.Aquifer.NoiseBasedAquifer;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBasedAquifer.class)
public abstract class MixinAquiferSamplerImpl {
   @Shadow
   @Final
   private int minGridX;
   @Shadow
   @Final
   private int minGridY;
   @Shadow
   @Final
   private int minGridZ;
   @Shadow
   @Final
   private int gridSizeZ;
   @Shadow
   @Final
   private int gridSizeX;
   @Shadow
   @Final
   private long[] aquiferLocationCache;
   @Shadow
   @Final
   private PositionalRandomFactory positionalRandomFactory;
   @Shadow
   @Final
   private FluidStatus[] aquiferCache;
   @Shadow
   @Final
   private static int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS;
   @Shadow
   @Final
   private NoiseChunk noiseChunk;
   @Shadow
   @Final
   private DensityFunction barrierNoise;
   @Shadow
   @Final
   private DensityFunction fluidLevelFloodednessNoise;
   @Shadow
   @Final
   private DensityFunction fluidLevelSpreadNoise;
   @Shadow
   @Final
   private DensityFunction lavaNoise;
   @Shadow
   @Final
   private static double FLOWING_UPDATE_SIMULARITY;
   @Shadow
   private boolean shouldScheduleFluidUpdate;
   @Shadow
   @Final
   private FluidPicker globalFluidPicker;
   @Shadow
   @Final
   private DensityFunction erosion;
   @Shadow
   @Final
   private DensityFunction depth;
   @Shadow
   @Final
   private int skipSamplingAboveY;
   @Unique
   private int c2me$packed1;
   @Unique
   private int c2me$packed2;
   @Unique
   private int c2me$packed3;
   @Unique
   private int c2me$packed4;
   @Unique
   private double c2me$mutableDoubleThingy;
   @Unique
   private short[] c2me$packedBlockPositions;

   @Shadow
   protected abstract int getIndex(int var1, int var2, int var3);

   @Shadow
   protected static double similarity(int i, int a) {
      throw new AbstractMethodError();
   }

   @Shadow
   protected abstract int computeRandomizedFluidSurfaceLevel(int var1, int var2, int var3, int var4);

   @Shadow
   protected abstract FluidStatus getAquiferStatus(int var1);

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo info) {
      if (this.aquiferLocationCache.length % (this.gridSizeX * this.gridSizeZ) != 0) {
         throw new AssertionError("Array length");
      }

      int sizeY = this.aquiferLocationCache.length / (this.gridSizeX * this.gridSizeZ);
      this.c2me$packedBlockPositions = new short[this.aquiferLocationCache.length];
      RandomSource random = RandomUtils.getRandom(this.positionalRandomFactory);

      for (int y = 0; y < sizeY; y++) {
         for (int z = 0; z < this.gridSizeZ; z++) {
            for (int x = 0; x < this.gridSizeX; x++) {
               int x1 = x + this.minGridX;
               int y1 = y + this.minGridY;
               int z1 = z + this.minGridZ;
               RandomUtils.derive(this.positionalRandomFactory, random, x1, y1, z1);
               int r0 = random.nextInt(10);
               int r1 = random.nextInt(9);
               int r2 = random.nextInt(10);
               int x2 = x1 * 16 + r0;
               int y2 = y1 * 12 + r1;
               int z2 = z1 * 16 + r2;
               int index = this.getIndex(x1, y1, z1);
               this.aquiferLocationCache[index] = BlockPos.asLong(x2, y2, z2);
               this.c2me$packedBlockPositions[index] = (short)(r0 << 8 | r1 << 4 | r2);
            }
         }
      }

      for (long blockPosition : this.aquiferLocationCache) {
         if (blockPosition == Long.MAX_VALUE) {
            throw new AssertionError("Array initialization");
         }
      }
   }

   @Unique
   private static int c2me$unpackPackedX(int packed) {
      return packed >> 8;
   }

   @Unique
   private static int c2me$unpackPackedY(int packed) {
      return packed >> 4 & 15;
   }

   @Unique
   private static int c2me$unpackPackedZ(int packed) {
      return packed & 15;
   }

   @Unique
   private static int c2me$unpackPackedDist(int packed) {
      return packed >> 20;
   }

   private static int c2me$unpackPackedPosIdx(int packed) {
      return packed & 65535;
   }

   @Overwrite
   public BlockState computeSubstance(FunctionContext pos, double density) {
      int i = pos.blockX();
      int j = pos.blockY();
      int k = pos.blockZ();
      if (density > 0.0) {
         this.shouldScheduleFluidUpdate = false;
         return null;
      } else {
         FluidStatus fluidLevel = this.globalFluidPicker.computeFluid(i, j, k);
         if (j > this.skipSamplingAboveY) {
            this.shouldScheduleFluidUpdate = false;
            return fluidLevel.at(j);
         } else if (fluidLevel.at(j).is(Blocks.LAVA)) {
            this.shouldScheduleFluidUpdate = false;
            return Blocks.LAVA.defaultBlockState();
         } else {
            this.aquiferExtracted$refreshDistPosIdx(i, j, k);
            return this.aquiferExtracted$applyPost(pos, density, j, i, k);
         }
      }
   }

   @Unique
   @Nullable
   private BlockState aquiferExtracted$applyPost(FunctionContext pos, double density, int j, int i, int k) {
      FluidStatus fluidLevel2 = this.c2me$getWaterLevelIndexed(c2me$unpackPackedPosIdx(this.c2me$packed1));
      double d = similarity(c2me$unpackPackedDist(this.c2me$packed1), c2me$unpackPackedDist(this.c2me$packed2));
      BlockState blockState = fluidLevel2.at(j);
      if (d <= 0.0) {
         if (d >= FLOWING_UPDATE_SIMULARITY) {
            FluidStatus fluidLevel3 = this.c2me$getWaterLevelIndexed(c2me$unpackPackedPosIdx(this.c2me$packed2));
            this.shouldScheduleFluidUpdate = !fluidLevel2.equals(fluidLevel3);
         } else {
            this.shouldScheduleFluidUpdate = false;
         }

         return blockState;
      } else if (blockState.is(Blocks.WATER) && this.globalFluidPicker.computeFluid(i, j - 1, k).at(j - 1).is(Blocks.LAVA)) {
         this.shouldScheduleFluidUpdate = true;
         return blockState;
      } else {
         this.c2me$mutableDoubleThingy = Double.NaN;
         FluidStatus fluidLevel3 = this.c2me$getWaterLevelIndexed(c2me$unpackPackedPosIdx(this.c2me$packed2));
         double e = d * this.c2me$calculateDensityModified(pos, fluidLevel2, fluidLevel3);
         if (density + e > 0.0) {
            this.shouldScheduleFluidUpdate = false;
            return null;
         } else {
            return this.aquiferExtracted$getFinalBlockState(pos, density, d, fluidLevel2, fluidLevel3, blockState);
         }
      }
   }

   @Unique
   private BlockState aquiferExtracted$getFinalBlockState(
      FunctionContext pos, double density, double d, FluidStatus fluidLevel2, FluidStatus fluidLevel3, BlockState blockState
   ) {
      FluidStatus fluidLevel4 = this.c2me$getWaterLevelIndexed(c2me$unpackPackedPosIdx(this.c2me$packed3));
      int dist1 = c2me$unpackPackedDist(this.c2me$packed1);
      int dist2 = c2me$unpackPackedDist(this.c2me$packed2);
      int dist3 = c2me$unpackPackedDist(this.c2me$packed3);
      int dist4 = c2me$unpackPackedDist(this.c2me$packed4);
      double f = similarity(dist1, dist3);
      if (this.aquiferExtracted$extractedCheckFG(pos, density, d, fluidLevel2, f, fluidLevel4)) {
         return null;
      }

      double h = similarity(dist2, dist3);
      if (this.aquiferExtracted$extractedCheckFG(pos, density, d, fluidLevel3, h, fluidLevel4)) {
         return null;
      }

      boolean bl = !fluidLevel2.equals(fluidLevel3);
      boolean bl2 = h >= FLOWING_UPDATE_SIMULARITY && !fluidLevel3.equals(fluidLevel4);
      boolean bl3 = f >= FLOWING_UPDATE_SIMULARITY && !fluidLevel2.equals(fluidLevel4);
      if (!bl && !bl2 && !bl3) {
         this.shouldScheduleFluidUpdate = f >= FLOWING_UPDATE_SIMULARITY
            && similarity(dist1, dist4) >= FLOWING_UPDATE_SIMULARITY
            && !fluidLevel2.equals(this.c2me$getWaterLevelIndexed(c2me$unpackPackedPosIdx(this.c2me$packed4)));
      } else {
         this.shouldScheduleFluidUpdate = true;
      }

      return blockState;
   }

   @Unique
   private boolean aquiferExtracted$extractedCheckFG(FunctionContext pos, double density, double d, FluidStatus fluidLevel2, double f, FluidStatus fluidLevel4) {
      if (f > 0.0) {
         double g = d * f * this.c2me$calculateDensityModified(pos, fluidLevel2, fluidLevel4);
         if (density + g > 0.0) {
            this.shouldScheduleFluidUpdate = false;
            return true;
         }
      }

      return false;
   }

   @Unique
   private void aquiferExtracted$refreshDistPosIdx(int x, int y, int z) {
      int gx = x - 5 >> 4;
      int gy = Math.floorDiv(y + 1, 12);
      int gz = z - 5 >> 4;
      int A = Integer.MAX_VALUE;
      int B = Integer.MAX_VALUE;
      int C = Integer.MAX_VALUE;
      int D = Integer.MAX_VALUE;
      int index = 12;

      for (int offY = -1; offY <= 1; offY++) {
         int gymul = (gy + offY) * 12;

         for (int offZ = 0; offZ <= 1; offZ++) {
            int gzmul = gz + offZ << 4;
            int index0 = index - 1;
            int posIdx0 = this.getIndex(gx, gy + offY, gz + offZ);
            int position0 = this.c2me$packedBlockPositions[posIdx0];
            int dx0 = (gx << 4) + c2me$unpackPackedX(position0) - x;
            int dy0 = gymul + c2me$unpackPackedY(position0) - y;
            int dz0 = gzmul + c2me$unpackPackedZ(position0) - z;
            int dist_0 = dx0 * dx0 + dy0 * dy0 + dz0 * dz0;
            int index1 = index - 2;
            int posIdx1 = posIdx0 + 1;
            int position1 = this.c2me$packedBlockPositions[posIdx1];
            int dx1 = (gx + 1 << 4) + c2me$unpackPackedX(position1) - x;
            int dy1 = gymul + c2me$unpackPackedY(position1) - y;
            int dz1 = gzmul + c2me$unpackPackedZ(position1) - z;
            int dist_1 = dx1 * dx1 + dy1 * dy1 + dz1 * dz1;
            int p0 = dist_0 << 20 | index0 << 16 | posIdx0;
            if (p0 <= C) {
               int n01 = Math.max(A, p0);
               A = Math.min(A, p0);
               int n02 = Math.max(B, n01);
               B = Math.min(B, n01);
               int n03 = Math.max(C, n02);
               C = Math.min(C, n02);
               D = Math.min(D, n03);
            }

            int p1 = dist_1 << 20 | index1 << 16 | posIdx1;
            if (p1 <= C) {
               int n11 = Math.max(A, p1);
               A = Math.min(A, p1);
               int n12 = Math.max(B, n11);
               B = Math.min(B, n11);
               int n13 = Math.max(C, n12);
               C = Math.min(C, n12);
               D = Math.min(D, n13);
            }

            index -= 2;
         }
      }

      this.c2me$packed1 = A;
      this.c2me$packed2 = B;
      this.c2me$packed3 = C;
      this.c2me$packed4 = D;
   }

   @Unique
   private FluidStatus c2me$getWaterLevelIndexed(int index) {
      return this.getAquiferStatus(index);
   }

   @Overwrite
   private int computeSurfaceLevel(int blockX, int blockY, int blockZ, FluidStatus defaultFluidLevel, int surfaceHeightEstimate, boolean bl) {
      SinglePointContext unblendedNoisePos = new SinglePointContext(blockX, blockY, blockZ);
      double d;
      double e;
      if (OverworldBiomeBuilder.isDeepDarkRegion(this.erosion, this.depth, unblendedNoisePos)) {
         d = -1.0;
         e = -1.0;
      } else {
         int i = surfaceHeightEstimate + 8 - blockY;
         double f = bl ? Mth.clampedLerp(i / 64.0, 1.0, 0.0) : 0.0;
         double g = Mth.clamp(this.fluidLevelFloodednessNoise.compute(unblendedNoisePos), -1.0, 1.0);
         d = g + 0.8 + (f - 1.0) * 1.2;
         e = g + 0.3 + (f - 1.0) * 1.1;
      }

      int i;
      if (e > 0.0) {
         i = defaultFluidLevel.fluidLevel;
      } else if (d > 0.0) {
         i = this.computeRandomizedFluidSurfaceLevel(blockX, blockY, blockZ, surfaceHeightEstimate);
      } else {
         i = DimensionType.WAY_BELOW_MIN_Y;
      }

      return i;
   }

   @Overwrite
   private double calculatePressure(FunctionContext pos, MutableDouble mutableDouble, FluidStatus fluidLevel, FluidStatus fluidLevel2) {
      int i = pos.blockY();
      BlockState blockState = fluidLevel.at(i);
      BlockState blockState2 = fluidLevel2.at(i);
      if ((!blockState.is(Blocks.LAVA) || !blockState2.is(Blocks.WATER)) && (!blockState.is(Blocks.WATER) || !blockState2.is(Blocks.LAVA))) {
         int j = Math.abs(fluidLevel.fluidLevel - fluidLevel2.fluidLevel);
         if (j == 0) {
            return 0.0;
         }

         double d = 0.5 * (fluidLevel.fluidLevel + fluidLevel2.fluidLevel);
         double q = aquiferExtracted$getQ(i, d, j);
         return this.aquiferExtracted$postCalculateDensity(pos, mutableDouble, q);
      } else {
         return 2.0;
      }
   }

   private double c2me$calculateDensityModified(FunctionContext pos, FluidStatus fluidLevel, FluidStatus fluidLevel2) {
      int i = pos.blockY();
      BlockState blockState = fluidLevel.at(i);
      BlockState blockState2 = fluidLevel2.at(i);
      if ((!blockState.is(Blocks.LAVA) || !blockState2.is(Blocks.WATER)) && (!blockState.is(Blocks.WATER) || !blockState2.is(Blocks.LAVA))) {
         int j = Math.abs(fluidLevel.fluidLevel - fluidLevel2.fluidLevel);
         if (j == 0) {
            return 0.0;
         }

         double d = 0.5 * (fluidLevel.fluidLevel + fluidLevel2.fluidLevel);
         double q = aquiferExtracted$getQ(i, d, j);
         return this.aquiferExtracted$postCalculateDensityModified(pos, q);
      } else {
         return 2.0;
      }
   }

   @Unique
   private double aquiferExtracted$postCalculateDensity(FunctionContext pos, MutableDouble mutableDouble, double q) {
      double r;
      if (!(q < -2.0) && !(q > 2.0)) {
         double s = mutableDouble.getValue();
         if (Double.isNaN(s)) {
            double t = this.barrierNoise.compute(pos);
            mutableDouble.setValue(t);
            r = t;
         } else {
            r = s;
         }
      } else {
         r = 0.0;
      }

      return 2.0 * (r + q);
   }

   @Unique
   private double aquiferExtracted$postCalculateDensityModified(FunctionContext pos, double q) {
      double r;
      if (!(q < -2.0) && !(q > 2.0)) {
         double s = this.c2me$mutableDoubleThingy;
         if (Double.isNaN(s)) {
            double t = this.barrierNoise.compute(pos);
            this.c2me$mutableDoubleThingy = t;
            r = t;
         } else {
            r = s;
         }
      } else {
         r = 0.0;
      }

      return 2.0 * (r + q);
   }

   @Unique
   private static double aquiferExtracted$getQ(double i, double d, double j) {
      double e = i + 0.5 - d;
      double f = j / 2.0;
      double o = f - Math.abs(e);
      double q;
      if (e > 0.0) {
         if (o > 0.0) {
            q = o / 1.5;
         } else {
            q = o / 2.5;
         }
      } else {
         double p = 3.0 + o;
         if (p > 0.0) {
            q = p / 3.0;
         } else {
            q = p / 10.0;
         }
      }

      return q;
   }

   @Overwrite
   private BlockState computeFluidType(int blockX, int blockY, int blockZ, FluidStatus defaultFluidLevel, int fluidLevel) {
      BlockState blockState = defaultFluidLevel.fluidType;
      if (fluidLevel <= -10 && fluidLevel != DimensionType.WAY_BELOW_MIN_Y && defaultFluidLevel.fluidType != Blocks.LAVA.defaultBlockState()) {
         int k = blockX >> 6;
         int l = Math.floorDiv(blockY, 40);
         int m = blockZ >> 6;
         double d = this.lavaNoise.compute(new SinglePointContext(k, l, m));
         if (Math.abs(d) > 0.3) {
            blockState = Blocks.LAVA.defaultBlockState();
         }
      }

      return blockState;
   }
}
