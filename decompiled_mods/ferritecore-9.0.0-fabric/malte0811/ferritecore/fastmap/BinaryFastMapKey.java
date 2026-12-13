package malte0811.ferritecore.fastmap;

import com.google.common.base.Preconditions;
import net.minecraft.util.Mth;

public record BinaryFastMapKey(int numValues, byte firstBitInValue, byte firstBitAfterValue) implements FastMapKey {
   public static BinaryFastMapKey create(int mapFactor, int numValues) {
      Preconditions.checkArgument(Mth.isPowerOfTwo(mapFactor));
      int addedFactor = Mth.smallestEncompassingPowerOfTwo(numValues);
      Preconditions.checkState(numValues <= addedFactor);
      Preconditions.checkState(addedFactor < 2 * numValues);
      int setBitInBaseFactor = Mth.log2(mapFactor);
      int setBitInAddedFactor = Mth.log2(addedFactor);
      Preconditions.checkState(setBitInBaseFactor + setBitInAddedFactor <= 31);
      return new BinaryFastMapKey(numValues, (byte)setBitInBaseFactor, (byte)(setBitInBaseFactor + setBitInAddedFactor));
   }

   @Override
   public int replaceIn(int mapIndex, int valueIndex) {
      if (valueIndex >= this.numValues) {
         return -1;
      }

      int keepMask = ~lowestNBits(this.firstBitAfterValue) | lowestNBits(this.firstBitInValue);
      return keepMask & mapIndex | this.toPartialMapIndex(valueIndex);
   }

   @Override
   public int toPartialMapIndex(int internalIndex) {
      return internalIndex << this.firstBitInValue;
   }

   @Override
   public int getFactorToNext() {
      return 1 << this.firstBitAfterValue - this.firstBitInValue;
   }

   @Override
   public int getIndexIn(int mapIndex) {
      return mapIndex >> this.firstBitInValue & lowestNBits((byte)(this.firstBitAfterValue - this.firstBitInValue));
   }

   private static int lowestNBits(byte n) {
      return n >= 32 ? -1 : (1 << n) - 1;
   }
}
