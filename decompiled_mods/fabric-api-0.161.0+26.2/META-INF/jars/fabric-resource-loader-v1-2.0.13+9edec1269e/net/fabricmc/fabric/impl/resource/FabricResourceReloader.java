package net.fabricmc.fabric.impl.resource;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public interface FabricResourceReloader extends PreparableReloadListener {
   Identifier fabric$getId();

   default String getName() {
      return this.fabric$getId() + " (" + this.getClass().getSimpleName() + ")";
   }
}
