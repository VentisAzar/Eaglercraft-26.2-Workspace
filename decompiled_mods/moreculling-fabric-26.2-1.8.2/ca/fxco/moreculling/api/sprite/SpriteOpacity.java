package ca.fxco.moreculling.api.sprite;

import ca.fxco.moreculling.api.data.QuadBounds;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import org.jetbrains.annotations.Nullable;

public interface SpriteOpacity {
   NativeImage moreculling$getUnmipmappedImage();

   default boolean moreculling$hasTransparency() {
      return true;
   }

   default boolean moreculling$hasTransparency(QuadBounds bounds) {
      return true;
   }

   default boolean moreculling$hasTranslucency() {
      return true;
   }

   default boolean moreculling$hasTranslucency(QuadBounds bounds) {
      return true;
   }

   default boolean moreculling$hasTranslucency(@Nullable List<NativeImage> quadNatives) {
      return true;
   }

   default boolean moreculling$hasTranslucency(QuadBounds bounds, @Nullable List<NativeImage> quadNatives) {
      return true;
   }
}
