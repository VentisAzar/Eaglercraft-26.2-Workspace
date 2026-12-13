package net.caffeinemc.mods.lithium.common.world.section;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlagHolder;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.FluidState;

public class RandomTickingSectionDataHelper {
   public static final int MINISECTION_SIZE = 248;
   public static final int MINISECTION_BITS = Mth.ceillog2(248);
   public static final int MINISECTION_COUNT = Mth.ceil(16.516129F);
   public static final int LAST_MINISECTION_SIZE = 4096 - 248 * (MINISECTION_COUNT - 1);
   public static final int MINISECTIONS_PER_BYTE = 8 / MINISECTION_BITS;
   public static final int BYTE_COUNT = Mth.ceil((float)MINISECTION_COUNT / MINISECTIONS_PER_BYTE);
   public static final int RANDOM_TICKING_FLAG_MASK = 1 << BlockStateFlags.RANDOM_TICKING.getIndex();

   public static void naiveInitializeData(PalettedContainer<BlockState> states, byte[] data) {
      if (data.length != BYTE_COUNT) {
         throw new IllegalArgumentException("Invalid data length: " + data.length + ", expected " + BYTE_COUNT);
      }

      Arrays.fill(data, 0, BYTE_COUNT, (byte)0);
      if (states.maybeHas(blockStatex -> blockStatex.isRandomlyTicking() || blockStatex.getFluidState().isRandomlyTicking())) {
         for (int blockIndex = 0; blockIndex < 4096; blockIndex++) {
            BlockState blockState = (BlockState)states.get(unpackX(blockIndex), unpackY(blockIndex), unpackZ(blockIndex));
            if ((((BlockStateFlagHolder)blockState).lithium$getAllFlags() & RANDOM_TICKING_FLAG_MASK) != 0) {
               int byteIndex = blockIndex / 248;
               data[byteIndex]++;
            }
         }
      }
   }

   public static void handleSectionSingleBlockState(BlockState state, byte[] randomTickData) {
      if (!state.isRandomlyTicking() && !state.getFluidState().isRandomlyTicking()) {
         initNonRandomTickingSection(randomTickData);
      } else {
         initDataForAllRandomTickingSection(randomTickData);
      }
   }

   public static void initDataForAllRandomTickingSection(LithiumSectionData.SectionData sectionData) {
      initDataForAllRandomTickingSection(sectionData.getRandomTickableBlocksByY());
   }

   public static void initDataForAllRandomTickingSection(byte[] randomTickableBlocksByY) {
      Arrays.fill(randomTickableBlocksByY, (byte)-8);
      randomTickableBlocksByY[randomTickableBlocksByY.length - 1] = (byte)LAST_MINISECTION_SIZE;
   }

   public static void initNonRandomTickingSection(LithiumSectionData.SectionData sectionData) {
      initNonRandomTickingSection(sectionData.getRandomTickableBlocksByY());
   }

   public static void initNonRandomTickingSection(byte[] randomTickableBlocksByY) {
      Arrays.fill(randomTickableBlocksByY, (byte)0);
   }

   public static void randomTickNthBlock(
      LevelChunkSection section,
      int randomBlockIndex,
      byte[] data,
      ServerLevel level,
      int sectionBlockX,
      int sectionBlockY,
      int sectionBlockZ,
      RandomSource random
   ) {
      assert data.length == BYTE_COUNT;
      assert (sectionBlockX & 15) == 0;
      assert (sectionBlockY & 15) == 0;
      assert (sectionBlockZ & 15) == 0;

      int minisectionIndex;
      for (minisectionIndex = 0; minisectionIndex < data.length; minisectionIndex++) {
         int countInMinisection = Byte.toUnsignedInt(data[minisectionIndex]);
         if (randomBlockIndex < countInMinisection) {
            break;
         }

         randomBlockIndex -= countInMinisection;
      }

      for (int blockIndex = minisectionIndex * 248; blockIndex < 4096; blockIndex++) {
         int x = unpackX(blockIndex);
         int y = unpackY(blockIndex);
         int z = unpackZ(blockIndex);
         BlockState blockState = section.getBlockState(x, y, z);
         if ((((BlockStateFlagHolder)blockState).lithium$getAllFlags() & RANDOM_TICKING_FLAG_MASK) != 0 && randomBlockIndex-- == 0) {
            BlockPos immutableRandomTickPos = new BlockPos(sectionBlockX | x, sectionBlockY | y, sectionBlockZ | z);
            if (blockState.isRandomlyTicking()) {
               blockState.randomTick(level, immutableRandomTickPos, random);
            }

            FluidState fluidState = blockState.getFluidState();
            if (fluidState.isRandomlyTicking()) {
               fluidState.randomTick(level, immutableRandomTickPos, random);
            }

            return;
         }
      }

      throw new IllegalStateException(
         "Failed to find random tickable position! This means lithium's random tickable block optimization encountered inconsistent data, hinting at a mod compatibility issue."
      );
   }

   public static void addAt(int x, int y, int z, byte[] data) {
      data[getMinisectionIndex(x, y, z)]++;
   }

   public static void removeAt(int x, int y, int z, byte[] data) {
      data[getMinisectionIndex(x, y, z)]--;
   }

   public static int getMinisectionIndex(int x, int y, int z) {
      return pack(x, y, z) / 248;
   }

   private static int pack(int x, int y, int z) {
      return (y << 4 | z) << 4 | x;
   }

   public static int unpackX(int index) {
      return index & 15;
   }

   public static int unpackY(int index) {
      return index >> 8 & 15;
   }

   public static int unpackZ(int index) {
      return index >> 4 & 15;
   }

   public interface LithiumRandomTickingBlockCounter {
      void lithium$initRandomTickingBlockCounter(byte[] var1);

      void lithium$finishedCountingMinisection(Int2IntOpenHashMap var1, short[] var2, Palette<BlockState> var3);

      <T> void lithium$wholeSectionSingleBlock(T var1, int var2);

      void lithium$handleAfterCounting(LevelChunkSection var1);
   }
}
