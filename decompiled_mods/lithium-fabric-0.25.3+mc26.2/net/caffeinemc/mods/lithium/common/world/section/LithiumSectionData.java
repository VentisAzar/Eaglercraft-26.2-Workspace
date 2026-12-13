package net.caffeinemc.mods.lithium.common.world.section;

import java.util.Arrays;
import net.caffeinemc.mods.lithium.common.tracking.block.ChunkSectionChangeCallback;
import net.minecraft.world.level.chunk.LevelChunkSection;

public interface LithiumSectionData {
   LithiumSectionData.SectionData lithium$getSectionData();

   LithiumSectionData.SectionData lithium$getSectionDataDirect();

   class SectionData {
      private short[] countsByFlag = null;
      private ChunkSectionChangeCallback changeListener = null;
      private byte[] randomTickableBlocksByY;

      public SectionData(LevelChunkSection chunkSection) {
      }

      public void setCountsByFlag(short[] countsByFlag) {
         this.countsByFlag = countsByFlag;
      }

      public short[] getCountsByFlag() {
         return this.countsByFlag;
      }

      public void setChangeListener(ChunkSectionChangeCallback changeListener) {
         this.changeListener = changeListener;
      }

      public ChunkSectionChangeCallback getChangeListener() {
         return this.changeListener;
      }

      public byte[] getRandomTickableBlocksByY() {
         return this.randomTickableBlocksByY;
      }

      public void setRandomTickableBlocksByY(byte[] randomTickableBlocksByY) {
         if (randomTickableBlocksByY.length != RandomTickingSectionDataHelper.BYTE_COUNT) {
            throw new IllegalArgumentException(
               "Invalid randomTickableBlocksByY length: " + randomTickableBlocksByY.length + ", expected " + RandomTickingSectionDataHelper.BYTE_COUNT
            );
         }

         this.randomTickableBlocksByY = randomTickableBlocksByY;
      }

      @Override
      public String toString() {
         return "SectionData[countsByFlag="
            + Arrays.toString(this.countsByFlag)
            + ", changeListener="
            + this.changeListener
            + ", randomTickableBlocksByY="
            + Arrays.toString(this.randomTickableBlocksByY)
            + "]";
      }
   }
}
