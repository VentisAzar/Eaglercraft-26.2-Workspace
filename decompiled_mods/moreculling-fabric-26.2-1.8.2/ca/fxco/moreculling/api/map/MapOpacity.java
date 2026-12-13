package ca.fxco.moreculling.api.map;

public interface MapOpacity {
   default boolean moreculling$hasTransparency() {
      return true;
   }
}
