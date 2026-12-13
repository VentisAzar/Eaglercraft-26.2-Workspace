package net.fabricmc.fabric.api.command.v2;

import net.minecraft.resources.Identifier;

public interface FabricEntitySelectorParser {
   default void setCustomFlag(Identifier key, boolean value) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default boolean getCustomFlag(Identifier key) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
