package net.fabricmc.fabric.api.event.registry;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface FabricRegistry {
   default void addAlias(Identifier old, Identifier newId) {
      throw new UnsupportedOperationException("implemented via mixin");
   }
}
