package com.seibel.distanthorizons.common.wrappers.worldGeneration;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.api.objects.data.DhApiTerrainDataPoint;
import com.seibel.distanthorizons.api.objects.data.IDhApiFullDataSource;
import com.seibel.distanthorizons.common.wrappers.block.BiomeWrapper;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ServerLevelWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListCheckout;
import com.seibel.distanthorizons.core.util.objects.pooling.PhantomArrayList.PhantomArrayListPool;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IBiomeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IServerLevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration.IRoughGenerator;
import com.seibel.distanthorizons.coreapi.util.BitShiftUtil;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.annotation.WillNotClose;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.RandomState;
import org.jetbrains.annotations.Nullable;

public class DhRoughSurfaceGenerator implements IRoughGenerator {
   public static final DhLogger LOGGER = new DhLoggerBuilder()
      .name("LOD World Gen - Rough Surface")
      .fileLevelConfig(Config.Common.Logging.logWorldGenEventToFile)
      .build();
   private final IServerLevelWrapper serverLevelWrapper;
   private static final PhantomArrayListPool ARRAY_LIST_POOL = new PhantomArrayListPool("TestWorldGen");
   private static final int[] SANITY_CHECK_DEPTHS = new int[]{4, 8, 16};
   private static final int[] SANITY_CHECK_HEIGHTS = new int[]{4, 8, 16, 32};
   private static final int MARCH_STEP = 8;
   private static final long NO_HEIGHT_GENERATED = Long.MIN_VALUE;
   private static final int NO_WATER_HEIGHT = Integer.MIN_VALUE;
   private static final int MAX_UNDERWATER_HEIGHT_DEVIATION = 8;
   private final IBlockStateWrapper waterBlock;
   private final IBlockStateWrapper iceBlock;
   private final IBlockStateWrapper snowBlock;
   private final DhRoughSurfaceGenerator.GenParams genParams;
   private final ConcurrentHashMap<IBiomeWrapper, DhRoughSurfaceGenerator.BlockCountPair> biomeToBlockWrapper = new ConcurrentHashMap<>();

   public DhRoughSurfaceGenerator(IServerLevelWrapper serverLevelWrapper, DhChunkGenerator dhChunkGenerator) {
      this.serverLevelWrapper = serverLevelWrapper;
      this.waterBlock = BlockStateWrapper.getWaterBlockStateWrapper(this.serverLevelWrapper);
      this.iceBlock = BlockStateWrapper.getIceBlockStateWrapper(this.serverLevelWrapper);
      this.snowBlock = BlockStateWrapper.getSnowBlockStateWrapper(this.serverLevelWrapper);
      this.genParams = new DhRoughSurfaceGenerator.GenParams(dhChunkGenerator, this.serverLevelWrapper);
   }

   @Override
   public void generateSurface(
      int chunkPosMinX,
      int chunkPosMinZ,
      int posX,
      int posZ,
      byte detailLevel,
      IDhApiFullDataSource pooledFullDataSource,
      EDhApiDistantGeneratorMode generatorMode,
      Consumer<IDhApiFullDataSource> resultConsumer
   ) {
      ArrayList<DhApiTerrainDataPoint> apiDataPoints = new ArrayList<>();
      int width = pooledFullDataSource.getWidthInDataColumns();
      this.genParams.cachedDensity.createThreadLocal();

      try (PhantomArrayListCheckout checkout = ARRAY_LIST_POOL.checkoutLongArrays(3)) {
         LongArrayList heightmap = checkout.getLongArray(0, width * width);
         LongArrayList tempHeightmap = checkout.getLongArray(1, width * width);
         LongArrayList tempNeighborHeights = checkout.getLongArray(2, 8);

         for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
               heightmap.set(x + width * z, Long.MIN_VALUE);
            }
         }

         for (int x = 0; x < width; x += 2) {
            for (int z = 0; z < width; z += 2) {
               int blockX = chunkPosMinX * 16 + x * BitShiftUtil.powerOfTwo(detailLevel);
               int blockZ = chunkPosMinZ * 16 + z * BitShiftUtil.powerOfTwo(detailLevel);
               int maxHeight = findSurfaceHeight(this.genParams, this.serverLevelWrapper, blockX, blockZ);
               maxHeight -= this.serverLevelWrapper.getMinHeight();
               heightmap.set(x + width * z, maxHeight);
            }
         }

         smoothUnderwaterSpikes(width, heightmap, tempHeightmap, tempNeighborHeights, this.genParams.relativeSeaLevel, 8);

         for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
               long maxHeightLong = heightmap.getLong(x + width * z);
               if (maxHeightLong == Long.MIN_VALUE) {
                  maxHeightLong = interpHeightFromAdjacentValues(x, z, width, heightmap);
                  heightmap.set(x + width * z, maxHeightLong);
               }
            }
         }

         for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
               int blockX = chunkPosMinX * 16 + x * BitShiftUtil.powerOfTwo(detailLevel);
               int blockZ = chunkPosMinZ * 16 + z * BitShiftUtil.powerOfTwo(detailLevel);
               int surfaceHeight = (int)heightmap.getLong(x + width * z);
               int waterHeight = Integer.MIN_VALUE;
               if (surfaceHeight < this.genParams.relativeSeaLevel) {
                  waterHeight = this.genParams.relativeSeaLevel;
               }

               IBiomeWrapper biomeWrapper = getBiomeAtBlockPos(this.genParams, this.serverLevelWrapper, blockX, surfaceHeight, blockZ);
               boolean isColdBiome = biomeWrapper.isColdBiome();
               IBlockStateWrapper surfaceBlock = this.getSurfaceBlockState(biomeWrapper, blockX, blockZ);
               this.populateApiDataPoints(
                  pooledFullDataSource,
                  apiDataPoints,
                  waterHeight,
                  surfaceHeight,
                  isColdBiome,
                  surfaceBlock,
                  biomeWrapper,
                  this.genParams.relativeMaxHeight,
                  x,
                  z
               );
            }
         }
      } finally {
         this.genParams.cachedDensity.removeThreadLocal();
      }

      resultConsumer.accept(pooledFullDataSource);
   }

   private void populateApiDataPoints(
      IDhApiFullDataSource pooledFullDataSource,
      ArrayList<DhApiTerrainDataPoint> apiDataPoints,
      int waterHeight,
      int surfaceHeight,
      boolean isColdBiome,
      IBlockStateWrapper surfaceBlock,
      IBiomeWrapper biomeWrapper,
      int relativeMaxHeight,
      int x,
      int z
   ) {
      apiDataPoints.clear();
      int surfaceSkyLight = 15;
      if (waterHeight != Integer.MIN_VALUE) {
         surfaceSkyLight -= waterHeight - surfaceHeight;
         if (surfaceSkyLight < 0) {
            surfaceSkyLight = 0;
         }
      } else if (isColdBiome) {
         surfaceBlock = this.snowBlock;
      }

      if (surfaceHeight != 0) {
         apiDataPoints.add(
            DhApiTerrainDataPoint.create((byte)0, surfaceBlock.getLightEmission(), surfaceSkyLight, 0, surfaceHeight, surfaceBlock, biomeWrapper)
         );
      }

      if (waterHeight != Integer.MIN_VALUE) {
         if (isColdBiome) {
            int waterHeightDiff = waterHeight - surfaceHeight;
            if (waterHeightDiff >= 2) {
               apiDataPoints.add(DhApiTerrainDataPoint.create((byte)0, 0, 14, surfaceHeight, waterHeight - 1, this.waterBlock, biomeWrapper));
               apiDataPoints.add(DhApiTerrainDataPoint.create((byte)0, 0, 15, waterHeight - 1, waterHeight, this.iceBlock, biomeWrapper));
            } else if (waterHeightDiff == 1) {
               apiDataPoints.add(DhApiTerrainDataPoint.create((byte)0, 0, 15, surfaceHeight, waterHeight, this.iceBlock, biomeWrapper));
            }
         } else {
            apiDataPoints.add(DhApiTerrainDataPoint.create((byte)0, 0, 15, surfaceHeight, waterHeight, this.waterBlock, biomeWrapper));
         }

         surfaceHeight = waterHeight;
      }

      apiDataPoints.add(DhApiTerrainDataPoint.create((byte)0, 0, 15, surfaceHeight, relativeMaxHeight, BlockStateWrapper.AIR, biomeWrapper));
      pooledFullDataSource.setApiDataPointColumn(x, z, EDhApiWorldGenerationStep.SURFACE, apiDataPoints);
   }

   private static long interpHeightFromAdjacentValues(int x, int z, int width, LongArrayList heightmap) {
      int x0 = x / 2 * 2;
      int z0 = z / 2 * 2;
      int x1 = Math.min(x0 + 2, width - 2);
      int z1 = Math.min(z0 + 2, width - 2);
      long h00 = heightmap.getLong(x0 + width * z0);
      long h10 = heightmap.getLong(x1 + width * z0);
      long h01 = heightmap.getLong(x0 + width * z1);
      long h11 = heightmap.getLong(x1 + width * z1);
      double xLerp = x1 != x0 ? (double)(x - x0) / (x1 - x0) : 0.0;
      double zLerp = z1 != z0 ? (double)(z - z0) / (z1 - z0) : 0.0;
      double top = h00 + (h10 - h00) * xLerp;
      double bottom = h01 + (h11 - h01) * xLerp;
      double interpolated = top + (bottom - top) * zLerp;
      return Math.round(interpolated);
   }

   private static void smoothUnderwaterSpikes(
      int width, LongArrayList heightmap, LongArrayList tempHeightmap, LongArrayList neighborHeights, int relativeSeaLevel, int maxDeviation
   ) {
      LongArrayList originalHeightmap = tempHeightmap;
      originalHeightmap.clear();
      originalHeightmap.addAll(0, heightmap);
      neighborHeights.clear();

      for (int x = 0; x < width; x += 2) {
         for (int z = 0; z < width; z += 2) {
            long centerHeight = originalHeightmap.getLong(x + width * z);
            if (centerHeight != Long.MIN_VALUE && centerHeight <= relativeSeaLevel) {
               int neighborCounts = 0;

               for (int diffX = -2; diffX <= 2; diffX += 2) {
                  for (int diffZ = -2; diffZ <= 2; diffZ += 2) {
                     if (diffX != 0 || diffZ != 0) {
                        int neighborX = x + diffX;
                        int neighborZ = z + diffZ;
                        if (neighborX >= 0 && neighborX < width && neighborZ >= 0 && neighborZ < width) {
                           long neighborVal = originalHeightmap.getLong(neighborX + width * neighborZ);
                           if (neighborVal != Long.MIN_VALUE) {
                              neighborHeights.add(neighborVal);
                              neighborCounts++;
                           }
                        }
                     }
                  }
               }

               if (neighborCounts != 0) {
                  neighborHeights.sort(Long::compare);
                  long medianHeight = neighborHeights.getLong(neighborCounts / 2);
                  boolean centerIsLower = centerHeight < medianHeight;
                  if (centerIsLower) {
                     long centerDeviation = Math.abs(centerHeight - medianHeight);
                     if (centerDeviation > maxDeviation) {
                        heightmap.set(x + width * z, medianHeight);
                     }
                  }
               }
            }
         }
      }
   }

   private IBlockStateWrapper getSurfaceBlockState(IBiomeWrapper desiredBiomeWrapper, int blockX, int blockZ) {
      DhRoughSurfaceGenerator.BlockCountPair existingBlockCountPair = this.biomeToBlockWrapper.get(desiredBiomeWrapper);
      if (existingBlockCountPair != null) {
         return existingBlockCountPair.blockStateWrapper;
      }

      AtomicReference<IBlockStateWrapper> fallbackBlockRef = new AtomicReference<>(null);
      HashMap<IBiomeWrapper, HashMap<IBlockStateWrapper, Integer>> biomeBlockCounts = new HashMap<>();
      DhBlockPos2D centerBlockPos = new DhBlockPos2D(blockX, blockZ);
      DhChunkPos centerChunkPos = new DhChunkPos(centerBlockPos);
      DhChunkPos genMinChunkPos = new DhChunkPos(centerChunkPos.getX() - 1, centerChunkPos.getZ() - 1);
      ChunkGenEvent genEvent = new ChunkGenEvent(
         genMinChunkPos,
         4,
         this.genParams.dhChunkGenerator,
         EDhApiDistantGeneratorMode.SURFACE,
         EDhApiWorldGenerationStep.SURFACE,
         false,
         chunkWrapper -> {
            for (int relX = 0; relX < 16; relX++) {
               for (int relZ = 0; relZ < 16; relZ++) {
                  int height = chunkWrapper.getSolidHeightMapValue(relX, relZ);
                  IBiomeWrapper biome = chunkWrapper.getBiome(relX, height, relZ);
                  IBlockStateWrapper block = chunkWrapper.getBlockState(relX, height, relZ);
                  HashMap<IBlockStateWrapper, Integer> blockCounts = biomeBlockCounts.computeIfAbsent(biome, b -> new HashMap<>());
                  blockCounts.merge(block, 1, Integer::sum);
                  if (fallbackBlockRef.get() == null
                     && chunkWrapper.getChunkPos().equals(centerChunkPos)
                     && chunkWrapper.getChunkPos().contains(centerBlockPos)) {
                     fallbackBlockRef.set(block);
                  }
               }
            }
         }
      );
      this.genParams.dhChunkGenerator.generateChunks(genEvent);

      for (IBiomeWrapper biome : biomeBlockCounts.keySet()) {
         DhRoughSurfaceGenerator.BlockCountPair newPair = getMostCommonBlockForBiomeFromMap(biomeBlockCounts, biome);
         if (newPair != null && newPair.count >= 32) {
            if (!this.biomeToBlockWrapper.containsKey(biome)) {
               this.biomeToBlockWrapper.put(biome, newPair);
            } else {
               this.biomeToBlockWrapper
                  .compute(
                     biome,
                     (existingBiome, existingPair) -> (DhRoughSurfaceGenerator.BlockCountPair)(existingPair != null && existingPair.count >= newPair.count
                        ? existingPair
                        : newPair)
                  );
            }
         }
      }

      existingBlockCountPair = this.biomeToBlockWrapper.get(desiredBiomeWrapper);
      if (existingBlockCountPair != null) {
         return existingBlockCountPair.blockStateWrapper;
      }

      DhRoughSurfaceGenerator.BlockCountPair pair = getMostCommonBlockForBiomeFromMap(biomeBlockCounts, desiredBiomeWrapper);
      if (pair != null) {
         this.biomeToBlockWrapper.putIfAbsent(desiredBiomeWrapper, pair);
      }

      DhRoughSurfaceGenerator.BlockCountPair foundBlockPair = this.biomeToBlockWrapper.get(desiredBiomeWrapper);
      if (foundBlockPair != null) {
         return foundBlockPair.blockStateWrapper;
      } else if (fallbackBlockRef.get() != null) {
         DhRoughSurfaceGenerator.BlockCountPair var15 = new DhRoughSurfaceGenerator.BlockCountPair(fallbackBlockRef.get(), 1);
         this.biomeToBlockWrapper.putIfAbsent(desiredBiomeWrapper, var15);
         return var15.blockStateWrapper;
      } else {
         BlockStateWrapper dirtBlock = BlockStateWrapper.getDirtBlockStateWrapper(this.serverLevelWrapper);
         DhRoughSurfaceGenerator.BlockCountPair var14 = new DhRoughSurfaceGenerator.BlockCountPair(dirtBlock, 0);
         this.biomeToBlockWrapper.putIfAbsent(desiredBiomeWrapper, var14);
         return var14.blockStateWrapper;
      }
   }

   @Nullable
   private static DhRoughSurfaceGenerator.BlockCountPair getMostCommonBlockForBiomeFromMap(
      HashMap<IBiomeWrapper, HashMap<IBlockStateWrapper, Integer>> biomeBlockCounts, IBiomeWrapper biome
   ) {
      HashMap<IBlockStateWrapper, Integer> blockCounts = biomeBlockCounts.get(biome);
      if (blockCounts != null && !blockCounts.isEmpty()) {
         IBlockStateWrapper mostCommonBlock = null;
         int highestCount = -1;

         for (Entry<IBlockStateWrapper, Integer> entry : blockCounts.entrySet()) {
            if (entry.getValue() > highestCount) {
               highestCount = entry.getValue();
               mostCommonBlock = entry.getKey();
            }
         }

         return new DhRoughSurfaceGenerator.BlockCountPair(mostCommonBlock, highestCount);
      } else {
         return null;
      }
   }

   private static IBiomeWrapper getBiomeAtBlockPos(
      DhRoughSurfaceGenerator.GenParams genParams, IServerLevelWrapper serverLevelWrapper, int blockX, int blockY, int blockZ
   ) {
      Holder<Biome> biomeHolder = genParams.biomeSource
         .getNoiseBiome(QuartPos.fromBlock(blockX), QuartPos.fromBlock(blockY), QuartPos.fromBlock(blockZ), genParams.randomState.sampler());
      return BiomeWrapper.getBiomeWrapper(biomeHolder, serverLevelWrapper);
   }

   private static int findSurfaceHeight(DhRoughSurfaceGenerator.GenParams genParams, ILevelWrapper levelWrapper, int blockX, int blockZ) {
      return genParams.isSuperFlatWorld ? findSuperFlatHeight(genParams, blockX, blockZ) : findSurfaceHeightMarching(genParams, levelWrapper, blockX, blockZ);
   }

   private static int findSuperFlatHeight(DhRoughSurfaceGenerator.GenParams genParams, int blockX, int blockZ) {
      if (genParams.superFlatHeight == Integer.MIN_VALUE) {
         AtomicInteger heightSumRef = new AtomicInteger(0);
         AtomicInteger heightCountRef = new AtomicInteger(0);
         DhChunkPos chunkPos = new DhChunkPos(new DhBlockPos2D(blockX, blockZ));
         ChunkGenEvent genEvent = new ChunkGenEvent(
            chunkPos, 2, genParams.dhChunkGenerator, EDhApiDistantGeneratorMode.SURFACE, EDhApiWorldGenerationStep.SURFACE, false, chunkWrapper -> {
               for (int x = 0; x < 16; x++) {
                  for (int z = 0; z < 16; z++) {
                     int height = chunkWrapper.getSolidHeightMapValue(x, z);
                     heightSumRef.addAndGet(height);
                     heightCountRef.incrementAndGet();
                  }
               }
            }
         );
         genParams.dhChunkGenerator.generateChunks(genEvent);
         int averageHeight = heightSumRef.get() / heightCountRef.get();
         genParams.superFlatHeight = averageHeight;
      }

      return genParams.superFlatHeight;
   }

   private static int binarySearchSurfaceHeight(DhRoughSurfaceGenerator.GenParams genParams, ILevelWrapper levelWrapper, int blockX, int blockZ) {
      int nonSolidY = levelWrapper.getMaxHeight();
      int solidY = levelWrapper.getMinHeight() - 1;
      if (isNoiseSolidAtBlockPos(genParams, blockX, nonSolidY, blockZ)) {
         return nonSolidY + 1;
      }

      while (nonSolidY - solidY > 1) {
         int mid = (int)(nonSolidY / 2.0 + solidY / 2.0);
         if (isNoiseSolidAtBlockPos(genParams, blockX, mid, blockZ)) {
            solidY = mid;
         } else {
            nonSolidY = mid;
         }
      }

      return solidY + 1;
   }

   private static int findSurfaceHeightMarching(DhRoughSurfaceGenerator.GenParams genParams, ILevelWrapper levelWrapper, int blockX, int blockZ) {
      int top = levelWrapper.getMaxHeight();
      int bottom = levelWrapper.getMinHeight();
      int prevY = top;

      for (int y = top - 8; y >= bottom; y -= 8) {
         if (isNoiseSolidAtBlockPos(genParams, blockX, y, blockZ)) {
            return binaryFindSurfaceHeight(genParams, blockX, blockZ, prevY, y) + 1;
         }

         prevY = y;
      }

      return levelWrapper.getMinHeight();
   }

   private static int binaryFindSurfaceHeight(DhRoughSurfaceGenerator.GenParams genParams, int blockX, int blockZ, int highNonSolidY, int lowSolidY) {
      while (highNonSolidY - lowSolidY > 1) {
         int mid = (int)(highNonSolidY / 2.0 + lowSolidY / 2.0);
         if (isNoiseSolidAtBlockPos(genParams, blockX, mid, blockZ)) {
            lowSolidY = mid;
         } else {
            highNonSolidY = mid;
         }
      }

      return lowSolidY;
   }

   private static boolean sanityCheckSurface(
      DhRoughSurfaceGenerator.GenParams genParams, ILevelWrapper levelWrapper, int blockX, int blockZ, int candidateSurfaceY
   ) {
      int solidTopY = candidateSurfaceY - 1;
      int levelMinY = levelWrapper.getMinHeight();

      for (int depth : SANITY_CHECK_DEPTHS) {
         int checkY = solidTopY - depth;
         if (checkY < levelMinY) {
            break;
         }

         if (!isNoiseSolidAtBlockPos(genParams, blockX, checkY, blockZ)) {
            return false;
         }
      }

      int levelMaxY = levelWrapper.getMaxHeight();

      for (int height : SANITY_CHECK_HEIGHTS) {
         int checkY = solidTopY + height;
         if (checkY >= levelMaxY) {
            break;
         }

         if (isNoiseSolidAtBlockPos(genParams, blockX, checkY, blockZ)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isNoiseSolidAtBlockPos(DhRoughSurfaceGenerator.GenParams genParams, int blockX, int blockY, int blockZ) {
      return genParams.cachedDensity.sampleValue(blockX, blockY, blockZ) > 0.0;
   }

   @Override
   public void close() {
   }

   private static class BlockCountPair {
      public final IBlockStateWrapper blockStateWrapper;
      public final int count;

      public BlockCountPair(IBlockStateWrapper blockStateWrapper, int count) {
         this.blockStateWrapper = blockStateWrapper;
         this.count = count;
      }

      @Override
      public String toString() {
         return this.count + " - " + this.blockStateWrapper.getSerialString();
      }
   }

   private static class GenParams {
      @WillNotClose
      public final DhChunkGenerator dhChunkGenerator;
      public ServerLevel serverLevel;
      public RandomState randomState;
      public ChunkGenerator chunkGenerator;
      public BiomeSource biomeSource;
      public int relativeSeaLevel;
      public int relativeMaxHeight;
      public DensityFunction density;
      private final RoughSurfaceDensitySampler cachedDensity;
      public boolean isSuperFlatWorld;
      public int superFlatHeight = Integer.MIN_VALUE;

      public GenParams(DhChunkGenerator dhChunkGenerator, IServerLevelWrapper serverLevelWrapper) {
         this.dhChunkGenerator = dhChunkGenerator;
         this.serverLevel = ((ServerLevelWrapper)serverLevelWrapper).getWrappedMcObject();
         this.randomState = this.serverLevel.getChunkSource().randomState();
         this.chunkGenerator = this.serverLevel.getChunkSource().getGenerator();
         this.biomeSource = this.chunkGenerator.getBiomeSource();
         this.relativeSeaLevel = this.chunkGenerator.getSeaLevel() - serverLevelWrapper.getMinHeight();
         this.relativeMaxHeight = serverLevelWrapper.getMaxHeight() - serverLevelWrapper.getMinHeight();
         this.isSuperFlatWorld = this.chunkGenerator.getClass().equals(FlatLevelSource.class);
         if (serverLevelWrapper.hasCeiling()) {
            this.isSuperFlatWorld = true;
         }

         this.density = this.randomState.router().finalDensity();
         this.cachedDensity = new RoughSurfaceDensitySampler(this.density);
      }
   }
}
