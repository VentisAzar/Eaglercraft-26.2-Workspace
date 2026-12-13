package net.fabricmc.fabric.api.client.rendering.v1;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface FabricModel<S> {
   default @Nullable ModelPart getChildPart(String name) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default void copyTransforms(Model<?> model) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
