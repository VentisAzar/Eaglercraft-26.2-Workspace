package ca.fxco.moreculling.api.renderers;

public interface ExtendedMapRenderState {
   default boolean moreculling$hasTransparency() {
      return true;
   }

   default void moreculling$setHasTransparency(boolean transparency) {
   }
}
