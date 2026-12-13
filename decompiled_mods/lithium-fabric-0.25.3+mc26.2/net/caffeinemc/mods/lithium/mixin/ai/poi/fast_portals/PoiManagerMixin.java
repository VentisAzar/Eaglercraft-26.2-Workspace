package net.caffeinemc.mods.lithium.mixin.ai.poi.fast_portals;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongArrays;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.caffeinemc.mods.lithium.common.util.Pos;
import net.caffeinemc.mods.lithium.common.world.interests.RegionBasedStorageSectionExtended;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiSection.Packed;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PoiManager.class)
public abstract class PoiManagerMixin extends SectionStorage<PoiSection, Packed> implements RegionBasedStorageSectionExtended<PoiSection> {
   @Shadow
   @Final
   private LongSet loadedChunks;
   @Unique
   private final LongSet preloadedCenterChunks = new LongOpenHashSet();
   @Unique
   private int preloadRadius = 0;

   public PoiManagerMixin(
      SimpleRegionStorage simpleRegionStorage,
      Codec<Packed> codec,
      Function<PoiSection, Packed> function,
      BiFunction<Packed, Runnable, PoiSection> biFunction,
      Function<Runnable, PoiSection> function2,
      RegistryAccess registryAccess,
      ChunkIOErrorReporter chunkIOErrorReporter,
      LevelHeightAccessor levelHeightAccessor
   ) {
      super(simpleRegionStorage, codec, function, biFunction, function2, registryAccess, chunkIOErrorReporter, levelHeightAccessor);
   }

   @Overwrite
   public void ensureLoadedAndValid(LevelReader worldView, BlockPos pos, int radius) {
      if (this.preloadRadius != radius) {
         this.preloadedCenterChunks.clear();
         this.preloadRadius = radius;
      }

      long chunkPos = ChunkPos.pack(pos);
      if (!this.preloadedCenterChunks.contains(chunkPos)) {
         int chunkX = SectionPos.blockToSectionCoord(pos.getX());
         int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
         int chunkRadius = Math.floorDiv(radius, 16);
         long[] sectionsYXPacked = new long[2 * chunkRadius + 1];
         int maxYSectionIndexExclusive = Pos.SectionYIndex.getMaxYSectionIndexExclusive(worldView);
         int z = chunkZ - chunkRadius;

         for (int zMax = chunkZ + chunkRadius; z <= zMax; z++) {
            int loadingChunkCounter = 0;
            int x = chunkX - chunkRadius;

            for (int xMax = chunkX + chunkRadius; x <= xMax; x++) {
               int lowestSection = this.lithium$getLowestEmptyOrInvalidSection(worldView, x, z);
               if (lowestSection < maxYSectionIndexExclusive && this.loadedChunks.add(ChunkPos.pack(x, z))) {
                  sectionsYXPacked[loadingChunkCounter++] = packYX(lowestSection, x);
               }
            }

            LongArrays.quickSort(sectionsYXPacked, 0, loadingChunkCounter);

            for (int chunkIndex = 0; chunkIndex < loadingChunkCounter; chunkIndex++) {
               long packedYX = sectionsYXPacked[chunkIndex];
               worldView.getChunk(unpackX(packedYX), z, ChunkStatus.EMPTY);
            }
         }

         this.preloadedCenterChunks.add(chunkPos);
      }
   }

   @Unique
   private static int unpackX(long packedYX) {
      return (int)((packedYX & 4294967295L) + -2147483648L);
   }

   @Unique
   private static long packYX(long y, long x) {
      return y << 32 | x - -2147483648L;
   }

   @Unique
   private int lithium$getLowestEmptyOrInvalidSection(LevelReader worldView, int x, int z) {
      BitSet column = this.lithium$getNonEmptyPOISections(x, z);
      int lowestUnsetSection = column.nextClearBit(0);
      int setSectionIndex = -1;

      while ((setSectionIndex = column.nextSetBit(setSectionIndex + 1)) != -1 && setSectionIndex < lowestUnsetSection) {
         Optional<PoiSection> section = this.lithium$getElementAt(SectionPos.asLong(x, Pos.SectionYCoord.fromSectionIndex(worldView, setSectionIndex), z));
         if (section.isPresent() && !section.get().isValid()) {
            return setSectionIndex;
         }
      }

      return lowestUnsetSection;
   }
}
