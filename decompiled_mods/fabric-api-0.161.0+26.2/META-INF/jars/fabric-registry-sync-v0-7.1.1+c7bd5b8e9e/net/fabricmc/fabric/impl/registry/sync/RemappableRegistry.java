package net.fabricmc.fabric.impl.registry.sync;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.resources.Identifier;

public interface RemappableRegistry {
   void remap(Object2IntMap<Identifier> var1, RemappableRegistry.RemapMode var2) throws RemapException;

   void unmap() throws RemapException;

   enum RemapMode {
      AUTHORITATIVE,
      REMOTE;
   }
}
