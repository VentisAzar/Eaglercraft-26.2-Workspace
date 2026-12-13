package net.caffeinemc.mods.sodium.client.world.cloned;

import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import it.unimi.dsi.fastutil.ints.Int2ReferenceMaps;
import it.unimi.dsi.fastutil.ints.Int2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map.Entry;
import net.caffeinemc.mods.sodium.client.services.PlatformBlockAccess;
import net.caffeinemc.mods.sodium.client.services.PlatformLevelAccess;
import net.caffeinemc.mods.sodium.client.services.PlatformModelAccess;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.caffeinemc.mods.sodium.client.services.SodiumModelDataContainer;
import net.caffeinemc.mods.sodium.client.util.iterator.WrappedIterator;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.PalettedContainerROExtension;
import net.caffeinemc.mods.sodium.client.world.SodiumAuxiliaryLightManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ClonedChunkSection {
   private static final DataLayer DEFAULT_SKY_LIGHT_ARRAY = new DataLayer(15);
   private static final DataLayer DEFAULT_BLOCK_LIGHT_ARRAY = new DataLayer(0);
   private static final PalettedContainer<BlockState> DEFAULT_STATE_CONTAINER = new PalettedContainer(
      Blocks.AIR.defaultBlockState(), Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY)
   );
   private final SectionPos pos;
   private final @Nullable Int2ReferenceMap<BlockEntity> blockEntityMap;
   private final @Nullable Int2ReferenceMap<Object> blockEntityRenderDataMap;
   private final @Nullable DataLayer[] lightDataArrays;
   private final @Nullable SodiumAuxiliaryLightManager auxLightManager;
   private final @Nullable PalettedContainerRO<BlockState> blockData;
   private final @Nullable PalettedContainerRO<Holder<Biome>> biomeData;
   private final SodiumModelDataContainer modelMap;
   private long lastUsedTimestamp = Long.MAX_VALUE;

   public ClonedChunkSection(Level level, LevelChunk chunk, @Nullable LevelChunkSection section, SectionPos pos) {
      this.pos = pos;
      PalettedContainerRO<BlockState> blockData = null;
      PalettedContainerRO<Holder<Biome>> biomeData = null;
      Int2ReferenceMap<BlockEntity> blockEntityMap = null;
      Int2ReferenceMap<Object> blockEntityRenderDataMap = null;
      SodiumModelDataContainer modelMap = PlatformModelAccess.getInstance().getModelDataContainer(level, pos);
      this.auxLightManager = PlatformLevelAccess.INSTANCE.getLightManager(chunk, pos);
      if (section != null) {
         if (!section.hasOnlyAir()) {
            if (!level.isDebug()) {
               blockData = PalettedContainerROExtension.clone(section.getStates());
            } else {
               blockData = constructDebugWorldContainer(pos);
            }

            blockEntityMap = tryCopyBlockEntities(chunk, pos);
            if (blockEntityMap != null && PlatformBlockAccess.getInstance().platformHasBlockData()) {
               blockEntityRenderDataMap = copyBlockEntityRenderData(level, blockEntityMap);
            }
         }

         biomeData = PalettedContainerROExtension.clone(section.getBiomes());
      }

      this.blockData = blockData;
      this.biomeData = biomeData;
      this.modelMap = modelMap;
      this.blockEntityMap = blockEntityMap;
      this.blockEntityRenderDataMap = blockEntityRenderDataMap;
      this.lightDataArrays = copyLightData(level, pos);
   }

   private static @NonNull PalettedContainer<BlockState> constructDebugWorldContainer(SectionPos pos) {
      if (pos.getY() != 3 && pos.getY() != 4) {
         return DEFAULT_STATE_CONTAINER;
      }

      PalettedContainer<BlockState> container = new PalettedContainer(Blocks.AIR.defaultBlockState(), Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY));
      if (pos.getY() == 3) {
         BlockState barrier = Blocks.BARRIER.defaultBlockState();

         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               container.getAndSetUnchecked(x, 12, z, barrier);
            }
         }
      } else if (pos.getY() == 4) {
         for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
               container.getAndSetUnchecked(
                  x, 6, z, DebugLevelSource.getBlockStateFor(SectionPos.sectionToBlockCoord(pos.getX(), x), SectionPos.sectionToBlockCoord(pos.getZ(), z))
               );
            }
         }
      }

      return container;
   }

   private static @NonNull DataLayer[] copyLightData(Level level, SectionPos pos) {
      DataLayer[] arrays = new DataLayer[2];
      arrays[LightLayer.BLOCK.ordinal()] = copyLightArray(level, LightLayer.BLOCK, pos);
      if (level.dimensionType().hasSkyLight()) {
         arrays[LightLayer.SKY.ordinal()] = copyLightArray(level, LightLayer.SKY, pos);
      }

      return arrays;
   }

   private static @NonNull DataLayer copyLightArray(Level level, LightLayer type, SectionPos pos) {
      DataLayer array = level.getLightEngine().getLayerListener(type).getDataLayerData(pos);
      if (array == null) {
         array = switch (type) {
            case SKY -> DEFAULT_SKY_LIGHT_ARRAY;
            case BLOCK -> DEFAULT_BLOCK_LIGHT_ARRAY;
            default -> throw new MatchException(null, null);
         };
      }

      return array;
   }

   private static @Nullable Int2ReferenceMap<BlockEntity> tryCopyBlockEntities(LevelChunk chunk, SectionPos chunkCoord) {
      try {
         return copyBlockEntities(chunk, chunkCoord);
      } catch (WrappedIterator.Exception t) {
         if (PlatformRuntimeInformation.getInstance().isModInLoadingList("entityculling")) {
            throw new RuntimeException(
               "Failed to iterate block entities! This is *very likely* the fault of the Entity Culling mod, and cannot be fixed by Sodium. See here for more details: https://link.caffeinemc.net/help/sodium/mod-issue/entity-culling/gh-2985",
               t
            );
         } else {
            throw new RuntimeException(
               "Failed to iterate block entities! This is *very likely* the fault of another misbehaving mod, not Sodium. Please check your mods list.", t
            );
         }
      }
   }

   private static @Nullable Int2ReferenceMap<BlockEntity> copyBlockEntities(LevelChunk chunk, SectionPos chunkCoord) {
      BoundingBox box = new BoundingBox(
         chunkCoord.minBlockX(), chunkCoord.minBlockY(), chunkCoord.minBlockZ(), chunkCoord.maxBlockX(), chunkCoord.maxBlockY(), chunkCoord.maxBlockZ()
      );
      Int2ReferenceOpenHashMap<BlockEntity> blockEntities = null;
      WrappedIterator<Entry<BlockPos, BlockEntity>> it = WrappedIterator.create(chunk.getBlockEntities().entrySet());

      while (it.hasNext()) {
         Entry<BlockPos, BlockEntity> entry = it.next();
         BlockPos pos = entry.getKey();
         BlockEntity entity = entry.getValue();
         if (box.isInside(pos)) {
            if (blockEntities == null) {
               blockEntities = new Int2ReferenceOpenHashMap();
            }

            blockEntities.put(LevelSlice.getLocalBlockIndex(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15), entity);
         }
      }

      if (blockEntities != null) {
         blockEntities.trim();
      }

      return blockEntities;
   }

   private static @Nullable Int2ReferenceMap<Object> copyBlockEntityRenderData(Level level, Int2ReferenceMap<BlockEntity> blockEntities) {
      Int2ReferenceOpenHashMap<Object> blockEntityRenderDataMap = null;
      ObjectIterator var3 = Int2ReferenceMaps.fastIterable(blockEntities).iterator();

      while (var3.hasNext()) {
         it.unimi.dsi.fastutil.ints.Int2ReferenceMap.Entry<BlockEntity> entry = (it.unimi.dsi.fastutil.ints.Int2ReferenceMap.Entry<BlockEntity>)var3.next();
         Object data = PlatformLevelAccess.getInstance().getBlockEntityData((BlockEntity)entry.getValue());
         if (data != null) {
            if (blockEntityRenderDataMap == null) {
               blockEntityRenderDataMap = new Int2ReferenceOpenHashMap();
            }

            blockEntityRenderDataMap.put(entry.getIntKey(), data);
         }
      }

      if (blockEntityRenderDataMap != null) {
         blockEntityRenderDataMap.trim();
      }

      return blockEntityRenderDataMap;
   }

   public SectionPos getPosition() {
      return this.pos;
   }

   public @Nullable PalettedContainerRO<BlockState> getBlockData() {
      return this.blockData;
   }

   public @Nullable PalettedContainerRO<Holder<Biome>> getBiomeData() {
      return this.biomeData;
   }

   public @Nullable Int2ReferenceMap<BlockEntity> getBlockEntityMap() {
      return this.blockEntityMap;
   }

   public @Nullable Int2ReferenceMap<Object> getBlockEntityRenderDataMap() {
      return this.blockEntityRenderDataMap;
   }

   public SodiumModelDataContainer getModelMap() {
      return this.modelMap;
   }

   public @Nullable DataLayer getLightArray(LightLayer lightType) {
      return this.lightDataArrays[lightType.ordinal()];
   }

   public long getLastUsedTimestamp() {
      return this.lastUsedTimestamp;
   }

   public void setLastUsedTimestamp(long timestamp) {
      this.lastUsedTimestamp = timestamp;
   }

   public SodiumAuxiliaryLightManager getAuxLightManager() {
      return this.auxLightManager;
   }
}
