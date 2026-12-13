package com.seibel.distanthorizons.common.wrappers.worldGeneration.chunkFileHandling;

import com.mojang.serialization.Codec;
import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.ChunkLightStorage;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;

public class ChunkCompoundTagParser {
   public static final DhLogger LOGGER = new DhLoggerBuilder()
      .name("LOD Chunk Reader")
      .fileLevelConfig(Config.Common.Logging.logWorldGenChunkLoadEventToFile)
      .build();
   public static final DhLogger RATE_LIMITED_LOGGER = new DhLoggerBuilder()
      .name("LOD Chunk Reader")
      .fileLevelConfig(Config.Common.Logging.logWorldGenChunkLoadEventToFile)
      .maxCountPerSecond(1)
      .build();
   private static final AtomicBoolean ZERO_CHUNK_POS_ERROR_LOGGED_REF = new AtomicBoolean(false);
   private static final ConcurrentHashMap<String, Object> LOGGED_ERROR_MESSAGE_MAP = new ConcurrentHashMap<>();
   private static boolean lightingSectionErrorLogged = false;

   public static ChunkWrapper createFromTag(WorldGenLevel mcWorldGenLevel, IDhServerLevel dhServerLevel, ChunkPos chunkPos, CompoundTag chunkData) {
      CompoundTag tagLevel = chunkData;
      int chunkX = CompoundTagUtil.getInt(tagLevel, "xPos");
      int chunkZ = CompoundTagUtil.getInt(tagLevel, "zPos");
      ChunkPos actualChunkPos = new ChunkPos(chunkX, chunkZ);
      if (!Objects.equals(chunkPos, actualChunkPos)) {
         if (chunkX != 0 || chunkZ != 0) {
            LOGGER.error(
               "Chunk file at ["
                  + chunkPos.toString()
                  + "] is in the wrong location. \nPlease try optimizing your world to fix this issue. \nWorld optimization can be done from the singleplayer world selection screen. \n(Expected pos: ["
                  + chunkPos.toString()
                  + "], actual ["
                  + actualChunkPos.toString()
                  + "]) "
            );
            return null;
         }

         if (!ZERO_CHUNK_POS_ERROR_LOGGED_REF.getAndSet(true)) {
            LOGGER.warn(
               "Chunk file at ["
                  + chunkPos.toString()
                  + "] doesn't have a chunk pos. \nThis might happen if the world was created using an external program. \nDH will attempt to parse the chunk anyway and won't log this message again.\nIf issues arise please try optimizing your world to fix this issue. \nWorld optimization can be done from the singleplayer world selection screen. "
            );
         }
      }

      LevelChunkTicks<Block> blockTicks = new LevelChunkTicks();
      LevelChunkTicks<Fluid> fluidTicks = new LevelChunkTicks();
      int sectionYCount = mcWorldGenLevel.getSectionsCount();
      LevelChunkSection[] chunkSections = new LevelChunkSection[sectionYCount];
      boolean hasBlocks = readAndPopulateSections(mcWorldGenLevel, chunkPos, tagLevel, chunkSections);
      if (!hasBlocks) {
         return null;
      }

      long inhabitedTime = CompoundTagUtil.getLong(tagLevel, "InhabitedTime");
      boolean isLightOn = CompoundTagUtil.getBoolean(tagLevel, "isLightOn");
      LevelChunk chunk = new LevelChunk((Level)mcWorldGenLevel, chunkPos, UpgradeData.EMPTY, blockTicks, fluidTicks, inhabitedTime, chunkSections, null, null);
      chunk.setLightCorrect(isLightOn);
      boolean hasHeightmapData = readHeightmaps(chunk, chunkData);
      ChunkWrapper chunkWrapper = new ChunkWrapper(chunk, dhServerLevel.getServerLevelWrapper());
      chunkWrapper.createDhHeightMaps();
      boolean chunkHasBlocks = false;
      int serverMinHeight = dhServerLevel.getServerLevelWrapper().getMinHeight();

      for (int x = 0; x < 16 && !chunkHasBlocks; x++) {
         for (int z = 0; z < 16 && !chunkHasBlocks; z++) {
            int heightMap = Math.max(chunkWrapper.getLightBlockingHeightMapValue(x, z), chunkWrapper.getSolidHeightMapValue(x, z));
            if (heightMap != serverMinHeight) {
               chunkHasBlocks = true;
            }
         }
      }

      return chunkHasBlocks ? chunkWrapper : null;
   }

   private static boolean readAndPopulateSections(LevelAccessor level, ChunkPos chunkPos, CompoundTag chunkData, LevelChunkSection[] chunkSections) {
      int sectionYCount = level.getSectionsCount();
      ListTag tagSections = CompoundTagUtil.getListTag(chunkData, "Sections", 10);
      if (tagSections == null || tagSections.isEmpty()) {
         tagSections = CompoundTagUtil.getListTag(chunkData, "sections", 10);
      }

      boolean blocksFound = false;
      if (tagSections != null) {
         for (int i = 0; i < tagSections.size(); i++) {
            CompoundTag tagSection = CompoundTagUtil.getCompoundTag(tagSections, i);
            if (tagSection != null) {
               int sectionYPos = CompoundTagUtil.getByte(tagSection, "Y");
               int sectionId = level.getSectionIndexFromSectionY(sectionYPos);
               if (sectionId >= 0 && sectionId < chunkSections.length) {
                  boolean containsBlockStates = CompoundTagUtil.contains(tagSection, "block_states", 10);
                  PalettedContainer<BlockState> blockStateContainer;
                  if (containsBlockStates) {
                     Codec<PalettedContainer<BlockState>> blockStateCodec = getBlockStateCodec(level);
                     blockStateContainer = (PalettedContainer<BlockState>)blockStateCodec.parse(
                           NbtOps.INSTANCE, CompoundTagUtil.getCompoundTag(tagSection, "block_states")
                        )
                        .promotePartial(string -> logBlockDeserializationWarning(chunkPos, sectionYPos, string))
                        .getOrThrow(message -> logErrorAndReturnException(message));
                     blocksFound = true;
                  } else {
                     blockStateContainer = PalettedContainerFactory.create(level.registryAccess()).createForBlockStates();
                  }

                  Registry<Biome> biomeRegistry = getBiomeRegistry(level);
                  Codec<PalettedContainer<Holder<Biome>>> biomeCodec = getBiomeCodec(level, biomeRegistry);
                  CompoundTag biomeTag = CompoundTagUtil.getCompoundTag(tagSection, "biomeRegistry");
                  if (biomeTag == null || biomeTag.isEmpty()) {
                     biomeTag = CompoundTagUtil.getCompoundTag(tagSection, "biomes");
                  }

                  PalettedContainer<Holder<Biome>> biomeContainer;
                  if (biomeTag != null && !biomeTag.isEmpty()) {
                     biomeContainer = (PalettedContainer<Holder<Biome>>)biomeCodec.parse(NbtOps.INSTANCE, biomeTag)
                        .promotePartial(string -> logBiomeDeserializationWarning(chunkPos, sectionYCount, string))
                        .getOrThrow(message -> logErrorAndReturnException(message));
                  } else {
                     biomeContainer = PalettedContainerFactory.create(level.registryAccess()).createForBiomes();
                  }

                  chunkSections[sectionId] = new LevelChunkSection(blockStateContainer, biomeContainer);
               }
            }
         }
      }

      return blocksFound;
   }

   private static Codec<PalettedContainer<BlockState>> getBlockStateCodec(LevelAccessor level) {
      return PalettedContainerFactory.create(level.registryAccess()).blockStatesContainerCodec();
   }

   private static Registry<Biome> getBiomeRegistry(LevelAccessor level) {
      return level.registryAccess().lookupOrThrow(Registries.BIOME);
   }

   private static Codec<PalettedContainer<Holder<Biome>>> getBiomeCodec(LevelAccessor level, Registry<Biome> biomeRegistry) {
      return PalettedContainer.codecRW(
         biomeRegistry.holderByNameCodec(), PalettedContainerFactory.create(level.registryAccess()).biomeStrategy(), biomeRegistry.getOrThrow(Biomes.PLAINS)
      );
   }

   private static boolean readHeightmaps(LevelChunk chunk, CompoundTag chunkData) {
      CompoundTag tagHeightmaps = CompoundTagUtil.getCompoundTag(chunkData, "Heightmaps");
      if (tagHeightmaps == null) {
         return false;
      }

      for (Types type : ChunkStatus.FULL.heightmapsAfter()) {
         String heightmapKey = type.getSerializationKey();
         if (tagHeightmaps.contains(heightmapKey)) {
            Optional<long[]> optionalHeightmap = tagHeightmaps.getLongArray(heightmapKey);
            if (optionalHeightmap.isPresent()) {
               chunk.setHeightmap(type, optionalHeightmap.get());
            }
         }
      }

      Heightmap.primeHeightmaps(chunk, ChunkStatus.FULL.heightmapsAfter());
      return true;
   }

   public static ChunkCompoundTagParser.CombinedChunkLightStorage readLight(ChunkAccess chunk, CompoundTag chunkData) {
      ChunkCompoundTagParser.CombinedChunkLightStorage combinedStorage = new ChunkCompoundTagParser.CombinedChunkLightStorage(
         ChunkWrapper.getInclusiveMinBuildHeight(chunk), ChunkWrapper.getExclusiveMaxBuildHeight(chunk)
      );
      ChunkLightStorage blockLightStorage = combinedStorage.blockLightStorage;
      ChunkLightStorage skyLightStorage = combinedStorage.skyLightStorage;
      boolean foundSkyLight = false;
      Tag chunkSectionTags = chunkData.get("sections");
      if (chunkSectionTags == null) {
         if (!lightingSectionErrorLogged) {
            lightingSectionErrorLogged = true;
            LOGGER.error("No sections found for chunk at pos [" + chunk.getPos() + "] chunk data may be out of date.");
         }

         return null;
      } else if (!(chunkSectionTags instanceof ListTag chunkSectionListTag)) {
         if (!lightingSectionErrorLogged) {
            lightingSectionErrorLogged = true;
            LOGGER.error(
               "Chunk section tag list have unexpected type [" + chunkSectionTags.getClass().getName() + "], expected [" + ListTag.class.getName() + "]."
            );
         }

         return null;
      } else {
         for (int sectionIndex = 0; sectionIndex < chunkSectionListTag.size(); sectionIndex++) {
            Tag chunkSectionTag = chunkSectionListTag.get(sectionIndex);
            if (!(chunkSectionTag instanceof CompoundTag chunkSectionCompoundTag)) {
               if (!lightingSectionErrorLogged) {
                  lightingSectionErrorLogged = true;
                  LOGGER.error(
                     "Chunk section tag has an unexpected type [" + chunkSectionTag.getClass().getName() + "], expected [" + CompoundTag.class.getName() + "]."
                  );
               }

               return null;
            }

            byte[] blockLightNibbleArray = CompoundTagUtil.getByteArray(chunkSectionCompoundTag, "BlockLight");
            byte[] skyLightNibbleArray = CompoundTagUtil.getByteArray(chunkSectionCompoundTag, "SkyLight");
            if (blockLightNibbleArray != null && skyLightNibbleArray != null) {
               if (skyLightNibbleArray.length != 0) {
                  foundSkyLight = true;
               }

               for (int relX = 0; relX < 16; relX++) {
                  for (int relZ = 0; relZ < 16; relZ++) {
                     for (int relY = 0; relY < 16; relY++) {
                        int blockPosIndex = relY * 16 * 16 + relZ * 16 + relX;
                        byte blockLight = blockLightNibbleArray.length == 0 ? 0 : getNibbleAtIndex(blockLightNibbleArray, blockPosIndex);
                        byte skyLight = skyLightNibbleArray.length == 0 ? 0 : getNibbleAtIndex(skyLightNibbleArray, blockPosIndex);
                        if (skyLightNibbleArray.length == 0 && foundSkyLight) {
                           skyLight = 15;
                        }

                        int y = relY + sectionIndex * 16 + ChunkWrapper.getInclusiveMinBuildHeight(chunk);
                        blockLightStorage.set(relX, y, relZ, blockLight);
                        skyLightStorage.set(relX, y, relZ, skyLight);
                     }
                  }
               }
            }
         }

         return combinedStorage;
      }
   }

   private static byte getNibbleAtIndex(byte[] arr, int index) {
      return index % 2 == 0 ? (byte)(arr[index / 2] & 15) : (byte)(arr[index / 2] >> 4 & 15);
   }

   private static void logBlockDeserializationWarning(ChunkPos chunkPos, int sectionYIndex, String message) {
      LOGGED_ERROR_MESSAGE_MAP.computeIfAbsent(
         message,
         newMessage -> {
            DhChunkPos dhChunkPos = McObjectConverter.convert(chunkPos);
            RATE_LIMITED_LOGGER.warn(
               "Unable to deserialize blocks for chunk section ["
                  + dhChunkPos.getX()
                  + ", "
                  + sectionYIndex
                  + ", "
                  + dhChunkPos.getZ()
                  + "], error: ["
                  + newMessage
                  + "]. This can probably be ignored, although if your world looks wrong, optimizing it via the single player menu then deleting your DH database(s) should fix the problem."
            );
            return (Object)newMessage;
         }
      );
   }

   private static void logBiomeDeserializationWarning(ChunkPos chunkPos, int sectionYIndex, String message) {
      LOGGED_ERROR_MESSAGE_MAP.computeIfAbsent(
         message,
         newMessage -> {
            DhChunkPos dhChunkPos = McObjectConverter.convert(chunkPos);
            LOGGER.warn(
               "Unable to deserialize biomes for chunk section ["
                  + dhChunkPos.getX()
                  + ", "
                  + sectionYIndex
                  + ", "
                  + dhChunkPos.getZ()
                  + "], error: ["
                  + newMessage
                  + "]. This can probably be ignored, although if your world looks wrong, optimizing it via the single player menu then deleting your DH database(s) should fix the problem."
            );
            return (Object)newMessage;
         }
      );
   }

   private static void logParsingWarningOnce(String message) {
      logParsingWarningOnce(message, null);
   }

   private static void logParsingWarningOnce(String message, Exception e) {
      if (message != null) {
         LOGGED_ERROR_MESSAGE_MAP.computeIfAbsent(
            message,
            newMessage -> {
               LOGGER.warn(
                  "Parsing error: ["
                     + newMessage
                     + "]. This can probably be ignored, although if your world looks wrong, optimizing it via the single player menu then deleting your DH database(s) should fix the problem.",
                  e
               );
               return (Object)newMessage;
            }
         );
      }
   }

   private static RuntimeException logErrorAndReturnException(String message) {
      LOGGED_ERROR_MESSAGE_MAP.computeIfAbsent(
         message,
         newMessage -> {
            LOGGER.warn(
               "Parsing error: ["
                  + newMessage
                  + "]. This can probably be ignored, although if your world looks wrong, optimizing it via the single player menu then deleting your DH database(s) should fix the problem."
            );
            return (Object)newMessage;
         }
      );
      return null;
   }

   public static class CombinedChunkLightStorage {
      public ChunkLightStorage blockLightStorage;
      public ChunkLightStorage skyLightStorage;

      public CombinedChunkLightStorage(int minY, int maxY) {
         this.blockLightStorage = ChunkLightStorage.createBlockLightStorage(minY, maxY);
         this.skyLightStorage = ChunkLightStorage.createSkyLightStorage(minY, maxY);
      }
   }
}
