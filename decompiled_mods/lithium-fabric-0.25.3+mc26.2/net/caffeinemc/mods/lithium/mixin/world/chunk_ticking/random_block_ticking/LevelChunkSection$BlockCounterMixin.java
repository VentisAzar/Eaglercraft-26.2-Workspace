package net.caffeinemc.mods.lithium.mixin.world.chunk_ticking.random_block_ticking;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.caffeinemc.mods.lithium.common.block.BlockCountingSection;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlagHolder;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlags;
import net.caffeinemc.mods.lithium.common.world.section.LithiumSectionData;
import net.caffeinemc.mods.lithium.common.world.section.RandomTickingSectionDataHelper;
import net.caffeinemc.mods.lithium.mixin.LithiumMixinPlugin;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.Palette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunkSection$1BlockCounter")
public class LevelChunkSection$BlockCounterMixin implements RandomTickingSectionDataHelper.LithiumRandomTickingBlockCounter {
   @Unique
   private byte[] randomTickData;
   @Unique
   private byte lastRandomTickableBlockCountTotal;
   @Unique
   private int minisectionIndex;

   @Override
   public void lithium$initRandomTickingBlockCounter(byte[] randomTickData) {
      this.randomTickData = randomTickData;
      this.lastRandomTickableBlockCountTotal = 0;
      this.minisectionIndex = 0;
   }

   @Override
   public void lithium$finishedCountingMinisection(Int2IntOpenHashMap indexCounts, short[] indexCountsArray, Palette<BlockState> palette) {
      this.randomTickData[this.minisectionIndex] = (byte)(this.randomTickData[this.minisectionIndex] - this.lastRandomTickableBlockCountTotal);
      if (indexCountsArray != null) {
         for (int i = 0; i < indexCountsArray.length; i++) {
            BlockState blockState = (BlockState)palette.valueFor(i);
            if ((((BlockStateFlagHolder)blockState).lithium$getAllFlags() & RandomTickingSectionDataHelper.RANDOM_TICKING_FLAG_MASK) != 0) {
               this.randomTickData[this.minisectionIndex] = (byte)(this.randomTickData[this.minisectionIndex] + (byte)indexCountsArray[i]);
            }
         }
      } else {
         indexCounts.int2IntEntrySet().forEach(entry -> {
            BlockState blockStatex = (BlockState)palette.valueFor(entry.getIntKey());
            if ((((BlockStateFlagHolder)blockStatex).lithium$getAllFlags() & RandomTickingSectionDataHelper.RANDOM_TICKING_FLAG_MASK) != 0) {
               this.randomTickData[this.minisectionIndex] = (byte)(this.randomTickData[this.minisectionIndex] + (byte)entry.getIntValue());
            }
         });
      }

      this.lastRandomTickableBlockCountTotal = (byte)(this.lastRandomTickableBlockCountTotal + this.randomTickData[this.minisectionIndex]);
      this.minisectionIndex++;
   }

   @Override
   public <T> void lithium$wholeSectionSingleBlock(T singleBlockState, int count) {
      if (count == 4096) {
         if (singleBlockState instanceof BlockState state) {
            RandomTickingSectionDataHelper.handleSectionSingleBlockState(state, this.randomTickData);
            this.minisectionIndex = RandomTickingSectionDataHelper.MINISECTION_COUNT;
         }
      }
   }

   @Override
   public void lithium$handleAfterCounting(LevelChunkSection section) {
      if (RandomTickingSectionDataHelper.MINISECTION_COUNT != this.minisectionIndex) {
         if (this.randomTickData != ((LithiumSectionData)section).lithium$getSectionData().getRandomTickableBlocksByY()) {
            throw new IllegalArgumentException("Lithium random tick data was replaced unexpectedly!");
         }

         RandomTickingSectionDataHelper.naiveInitializeData(section.getStates(), this.randomTickData);
      }

      if (LithiumMixinPlugin.DEBUG) {
         this.sanityCheckRandomTickableBlockCount((BlockCountingSection)section);
      }
   }

   @Unique
   private void sanityCheckRandomTickableBlockCount(BlockCountingSection section) {
      int randomTickableStatesCount = section.lithium$getCount(BlockStateFlags.RANDOM_TICKING);
      int sum = 0;
      byte[] tickData = this.randomTickData;

      for (int i = 0; i < tickData.length; i++) {
         byte randomTickDatum = tickData[i];
         sum += Byte.toUnsignedInt(randomTickDatum);
         if (i == tickData.length - 1 && Byte.toUnsignedInt(randomTickDatum) > RandomTickingSectionDataHelper.LAST_MINISECTION_SIZE) {
            throw new IllegalStateException(
               "Lithium random tick data contains too large last minisection value: "
                  + randomTickDatum
                  + " > "
                  + RandomTickingSectionDataHelper.LAST_MINISECTION_SIZE
            );
         }
      }

      if (randomTickableStatesCount != sum) {
         throw new IllegalStateException("Lithium random tick data initialization calculated inconsistent results: " + randomTickableStatesCount + " != " + sum);
      }
   }
}
