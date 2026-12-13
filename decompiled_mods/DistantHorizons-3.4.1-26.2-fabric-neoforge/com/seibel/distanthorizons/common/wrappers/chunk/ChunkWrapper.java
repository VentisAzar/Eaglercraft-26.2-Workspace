package com.seibel.distanthorizons.common.wrappers.chunk;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.common.wrappers.block.BiomeWrapper;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper;
import com.seibel.distanthorizons.common.wrappers.misc.MutableBlockPosWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.ChunkLightStorage;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IMutableBlockPosWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IBiomeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.QuartPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class ChunkWrapper implements IChunkWrapper {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final ThreadLocal<MutableBlockPos> MUTABLE_BLOCK_POS_REF = ThreadLocal.withInitial(() -> new MutableBlockPos());
   private static final ThreadLocal<MutableBlockPosWrapper> MUTABLE_BLOCK_POS_WRAPPER_REF = ThreadLocal.withInitial(() -> new MutableBlockPosWrapper());
   public static final Set<String> LOGGED_BLOCK_GET_ERRORS = Collections.newSetFromMap(new ConcurrentHashMap<>());
   private static boolean heightmapThreadWarningLogged = false;
   private final ChunkAccess chunk;
   private final DhChunkPos chunkPos;
   private final ILevelWrapper wrappedLevel;
   private boolean isDhBlockLightCorrect = false;
   private boolean isDhSkyLightCorrect = false;
   private ChunkLightStorage blockLightStorage;
   private ChunkLightStorage skyLightStorage;
   private ArrayList<DhBlockPos> blockLightPosList = null;
   private int minNonEmptyHeight = Integer.MIN_VALUE;
   private int maxNonEmptyHeight = Integer.MAX_VALUE;
   private int[][] solidHeightMap = null;
   private int[][] lightBlockingHeightMap = null;
   private int[][] nonAirHeightMap = null;

   public ChunkWrapper(ChunkAccess chunk, ILevelWrapper wrappedLevel) {
      this.chunk = chunk;
      this.wrappedLevel = wrappedLevel;
      this.chunkPos = new DhChunkPos(chunk.getPos().x(), chunk.getPos().z());
   }

   public ChunkWrapper copy() {
      return new ChunkWrapper(this.chunk, this.wrappedLevel);
   }

   public ChunkWrapper copyWithLevel(ILevelWrapper levelWrapper) {
      return new ChunkWrapper(this.chunk, levelWrapper);
   }

   @Override
   public int getHeight() {
      return getHeight(this.chunk);
   }

   public static int getHeight(ChunkAccess chunk) {
      return chunk.getHeight();
   }

   @Override
   public int getInclusiveMinBuildHeight() {
      return getInclusiveMinBuildHeight(this.chunk);
   }

   public static int getInclusiveMinBuildHeight(ChunkAccess chunk) {
      return chunk.getMinY();
   }

   @Override
   public int getExclusiveMaxBuildHeight() {
      return getExclusiveMaxBuildHeight(this.chunk);
   }

   public static int getExclusiveMaxBuildHeight(ChunkAccess chunk) {
      return chunk.getMaxY() + 1;
   }

   @Override
   public int getMinNonEmptyHeight() {
      if (this.minNonEmptyHeight != Integer.MIN_VALUE) {
         return this.minNonEmptyHeight;
      }

      this.minNonEmptyHeight = this.getInclusiveMinBuildHeight();
      LevelChunkSection[] sections = this.chunk.getSections();

      for (int index = 0; index < sections.length; index++) {
         if (sections[index] != null && !isChunkSectionEmpty(sections[index])) {
            this.minNonEmptyHeight = this.getChunkSectionMinHeight(index);
            break;
         }
      }

      return this.minNonEmptyHeight;
   }

   @Override
   public int getMaxNonEmptyHeight() {
      if (this.maxNonEmptyHeight != Integer.MAX_VALUE) {
         return this.maxNonEmptyHeight;
      }

      this.maxNonEmptyHeight = this.getExclusiveMaxBuildHeight();
      LevelChunkSection[] sections = this.chunk.getSections();

      for (int index = sections.length - 1; index >= 0; index--) {
         this.maxNonEmptyHeight = this.getChunkSectionMinHeight(index) + 16;
         if (sections[index] != null && !isChunkSectionEmpty(sections[index])) {
            break;
         }
      }

      return this.maxNonEmptyHeight;
   }

   private static boolean isChunkSectionEmpty(LevelChunkSection section) {
      return section.hasOnlyAir();
   }

   private int getChunkSectionMinHeight(int index) {
      return index * 16 + this.getInclusiveMinBuildHeight();
   }

   @Override
   public void createDhHeightMaps() {
      if (!heightmapThreadWarningLogged && !DhApi.isDhThread()) {
         heightmapThreadWarningLogged = true;
         LOGGER.warn("ChunkWrapper Height maps created on non-DH thread [" + Thread.currentThread().getName() + "]. This may cause stuttering.");
      }

      this.solidHeightMap = new int[16][16];
      this.lightBlockingHeightMap = new int[16][16];
      this.nonAirHeightMap = new int[16][16];

      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            int minInclusiveBuildHeight = this.getMinNonEmptyHeight();
            int solidHeight = minInclusiveBuildHeight;
            int lightBlockingHeight = minInclusiveBuildHeight;
            int nonAirHeight = minInclusiveBuildHeight;
            int y = this.getMaxNonEmptyHeight();

            for (IBlockStateWrapper block = this.getBlockState(x, y, z);
               y > minInclusiveBuildHeight && (solidHeight == minInclusiveBuildHeight || lightBlockingHeight == minInclusiveBuildHeight);
               block = this.getBlockState(x, --y, z)
            ) {
               if (nonAirHeight == minInclusiveBuildHeight && !block.isAir()) {
                  nonAirHeight = y;
               }

               if (solidHeight == minInclusiveBuildHeight && block.isSolid()) {
                  solidHeight = y;
               }

               if (lightBlockingHeight == minInclusiveBuildHeight && block.getOpacity() != 0) {
                  lightBlockingHeight = y;
               }
            }

            this.solidHeightMap[x][z] = solidHeight;
            this.lightBlockingHeightMap[x][z] = lightBlockingHeight;
            this.nonAirHeightMap[x][z] = nonAirHeight;
         }
      }
   }

   @Override
   public int getSolidHeightMapValue(int xRel, int zRel) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(xRel, zRel);
      return this.solidHeightMap == null
         ? this.chunk.getOrCreateHeightmapUnprimed(Types.WORLD_SURFACE).getFirstAvailable(xRel, zRel)
         : this.solidHeightMap[xRel][zRel];
   }

   @Override
   public int getLightBlockingHeightMapValue(int xRel, int zRel) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(xRel, zRel);
      return this.lightBlockingHeightMap == null
         ? this.chunk.getOrCreateHeightmapUnprimed(Types.MOTION_BLOCKING).getFirstAvailable(xRel, zRel)
         : this.lightBlockingHeightMap[xRel][zRel];
   }

   @Override
   public int getNonAirHeightMapValue(int xRel, int zRel) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(xRel, zRel);
      return this.nonAirHeightMap == null
         ? Math.max(this.getLightBlockingHeightMapValue(xRel, zRel), this.getSolidHeightMapValue(xRel, zRel))
         : this.nonAirHeightMap[xRel][zRel];
   }

   @Override
   public IBiomeWrapper getBiome(int relX, int relY, int relZ) {
      return BiomeWrapper.getBiomeWrapper(
         this.chunk.getNoiseBiome(QuartPos.fromBlock(relX), QuartPos.fromBlock(relY), QuartPos.fromBlock(relZ)), this.wrappedLevel
      );
   }

   @Override
   public IBlockStateWrapper getBlockState(int relX, int relY, int relZ) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(relX, relY, relZ);
      MutableBlockPos blockPos = MUTABLE_BLOCK_POS_REF.get();
      blockPos.setX(this.chunkPos.getMinBlockX() + relX);
      blockPos.setY(relY);
      blockPos.setZ(this.chunkPos.getMinBlockZ() + relZ);

      try {
         BlockState blockState = this.chunk.getBlockState(blockPos);
         return BlockStateWrapper.fromBlockState(blockState, this.wrappedLevel);
      } catch (Exception e) {
         if (LOGGED_BLOCK_GET_ERRORS.add(e.getMessage())) {
            LOGGER.warn(
               "Failed to get block from chunk ["
                  + this.chunkPos
                  + "] at relative block pos ["
                  + relX
                  + ","
                  + relY
                  + ","
                  + relZ
                  + "], air will be used instead. This error message will only be logged once. error: ["
                  + e.getMessage()
                  + "].",
               e
            );
         }

         return BlockStateWrapper.AIR;
      }
   }

   @Override
   public IBlockStateWrapper getBlockState(int relX, int relY, int relZ, IMutableBlockPosWrapper mcBlockPos, IBlockStateWrapper guess) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(relX, relY, relZ);
      MutableBlockPos pos = (MutableBlockPos)mcBlockPos.getWrappedMcObject();
      pos.setX(this.chunkPos.getMinBlockX() + relX);
      pos.setY(relY);
      pos.setZ(this.chunkPos.getMinBlockZ() + relZ);

      try {
         BlockState blockState = this.chunk.getBlockState(pos);
         return BlockStateWrapper.fromBlockState(blockState, this.wrappedLevel);
      } catch (Exception e) {
         if (LOGGED_BLOCK_GET_ERRORS.add(e.getMessage())) {
            LOGGER.warn(
               "Failed to get block from chunk ["
                  + this.chunkPos
                  + "] at relative block pos ["
                  + relX
                  + ","
                  + relY
                  + ","
                  + relZ
                  + "], air will be used instead. This error message will only be logged once. error: ["
                  + e.getMessage()
                  + "].",
               e
            );
         }

         return BlockStateWrapper.AIR;
      }
   }

   @Override
   public IMutableBlockPosWrapper getMutableBlockPosWrapper() {
      return MUTABLE_BLOCK_POS_WRAPPER_REF.get();
   }

   @Override
   public DhChunkPos getChunkPos() {
      return this.chunkPos;
   }

   public ChunkAccess getChunk() {
      return this.chunk;
   }

   public void trySetStatus(ChunkStatus status) {
      trySetStatus(this.getChunk(), status);
   }

   public static void trySetStatus(ChunkAccess chunk, ChunkStatus status) {
      if (chunk instanceof ProtoChunk) {
         ((ProtoChunk)chunk).setPersistedStatus(status);
      }
   }

   public ChunkStatus getStatus() {
      return getStatus(this.getChunk());
   }

   public static ChunkStatus getStatus(ChunkAccess chunk) {
      return chunk.getPersistedStatus();
   }

   @Override
   public int getMinBlockX() {
      return this.chunkPos.getMinBlockX();
   }

   @Override
   public int getMinBlockZ() {
      return this.chunkPos.getMinBlockZ();
   }

   @Override
   public void setIsDhSkyLightCorrect(boolean isDhLightCorrect) {
      this.isDhSkyLightCorrect = isDhLightCorrect;
   }

   @Override
   public void setIsDhBlockLightCorrect(boolean isDhLightCorrect) {
      this.isDhBlockLightCorrect = isDhLightCorrect;
   }

   @Override
   public boolean isDhBlockLightingCorrect() {
      return this.isDhBlockLightCorrect;
   }

   @Override
   public boolean isDhSkyLightCorrect() {
      return this.isDhSkyLightCorrect;
   }

   @Override
   public int getDhBlockLight(int relX, int y, int relZ) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(relX, y, relZ);
      return this.getBlockLightStorage().get(relX, y, relZ);
   }

   @Override
   public void setDhBlockLight(int relX, int y, int relZ, int lightValue) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(relX, y, relZ);
      this.getBlockLightStorage().set(relX, y, relZ, lightValue);
   }

   private ChunkLightStorage getBlockLightStorage() {
      if (this.blockLightStorage == null) {
         this.blockLightStorage = ChunkLightStorage.createBlockLightStorage(this);
      }

      return this.blockLightStorage;
   }

   public void setBlockLightStorage(ChunkLightStorage lightStorage) {
      this.blockLightStorage = lightStorage;
   }

   @Override
   public void clearDhBlockLighting() {
      this.getBlockLightStorage().clear();
   }

   @Override
   public int getDhSkyLight(int relX, int y, int relZ) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(relX, y, relZ);
      return this.getSkyLightStorage().get(relX, y, relZ);
   }

   @Override
   public void setDhSkyLight(int relX, int y, int relZ, int lightValue) {
      this.throwIndexOutOfBoundsIfRelativePosOutsideChunkBounds(relX, y, relZ);
      this.getSkyLightStorage().set(relX, y, relZ, lightValue);
   }

   @Override
   public void clearDhSkyLighting() {
      this.getSkyLightStorage().clear();
   }

   private ChunkLightStorage getSkyLightStorage() {
      if (this.skyLightStorage == null) {
         this.skyLightStorage = ChunkLightStorage.createSkyLightStorage(this);
      }

      return this.skyLightStorage;
   }

   public void setSkyLightStorage(ChunkLightStorage lightStorage) {
      this.skyLightStorage = lightStorage;
   }

   @Override
   public synchronized ArrayList<DhBlockPos> getWorldBlockLightPosList() {
      if (this.blockLightPosList == null) {
         this.blockLightPosList = new ArrayList<>();
         this.chunk.findBlockLightSources((blockPos, blockState) -> {
            DhBlockPos pos = new DhBlockPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.blockLightPosList.add(pos);
         });
      }

      return this.blockLightPosList;
   }

   @Override
   public String toString() {
      return this.chunk.getClass().getSimpleName() + this.chunkPos;
   }
}
