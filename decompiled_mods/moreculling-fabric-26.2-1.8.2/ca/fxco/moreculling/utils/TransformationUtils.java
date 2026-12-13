package ca.fxco.moreculling.utils;

import net.minecraft.client.resources.model.cuboid.ItemTransform;

public class TransformationUtils {
   public static boolean canCullTransformation(ItemTransform transform) {
      if (transform.scale().x() > 1.0F || transform.scale().y() > 1.0F || transform.scale().z() > 1.0F) {
         return false;
      } else {
         return transform.rotation().x() % 90.0F != 0.0F || transform.rotation().z() % 90.0F != 0.0F || transform.rotation().y() % 90.0F != 0.0F
            ? false
            : transform.translation().x() == 0.0F && transform.translation().y() == 0.0F && transform.translation().z() == 0.0F;
      }
   }
}
