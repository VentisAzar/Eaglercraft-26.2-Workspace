package malte0811.ferritecore.fastmap;

public record CompactFastMapKey(int mapFactor, int numValues) implements FastMapKey {
   @Override
   public int replaceIn(int mapIndex, int valueIndex) {
      if (valueIndex >= this.numValues) {
         return -1;
      }

      int lowerData = mapIndex % this.mapFactor;
      int upperFactor = this.mapFactor * this.numValues;
      int upperData = mapIndex - mapIndex % upperFactor;
      return lowerData + this.toPartialMapIndex(valueIndex) + upperData;
   }

   @Override
   public int toPartialMapIndex(int internalIndex) {
      return this.mapFactor * internalIndex;
   }

   @Override
   public int getFactorToNext() {
      return this.numValues;
   }

   @Override
   public int getIndexIn(int mapIndex) {
      return mapIndex / this.mapFactor % this.numValues;
   }
}
