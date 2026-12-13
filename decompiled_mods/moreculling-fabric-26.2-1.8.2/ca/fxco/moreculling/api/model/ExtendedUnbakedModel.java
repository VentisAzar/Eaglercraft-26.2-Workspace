package ca.fxco.moreculling.api.model;

import java.util.List;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;

public interface ExtendedUnbakedModel {
   default void moreculling$setCullShapeElements(List<CullShapeElement> cullShapeElements) {
   }

   default List<CullShapeElement> moreculling$getCullShapeElements(ResolvedModel parent) {
      return List.of();
   }

   default void moreculling$setUseModelShape(boolean useModelShape) {
   }

   default boolean moreculling$getUseModelShape(Identifier id) {
      return false;
   }

   default void moreculling$setHasAutoModelShape(boolean hasAutoModelShape) {
   }

   default boolean moreculling$getHasAutoModelShape() {
      return false;
   }
}
