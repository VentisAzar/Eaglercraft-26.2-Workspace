package ca.fxco.moreculling.api.quad;

public interface QuadOpacity {
   default boolean moreculling$getTextureTranslucency() {
      return true;
   }

   default void moreculling$resetTranslucencyCache() {
   }
}
