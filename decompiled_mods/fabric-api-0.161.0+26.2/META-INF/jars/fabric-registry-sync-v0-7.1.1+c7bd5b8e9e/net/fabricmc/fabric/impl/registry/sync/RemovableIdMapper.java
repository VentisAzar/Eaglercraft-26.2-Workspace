package net.fabricmc.fabric.impl.registry.sync;

import it.unimi.dsi.fastutil.ints.Int2IntMap;

public interface RemovableIdMapper<T> {
   void fabric_clear();

   void fabric_remove(T var1);

   void fabric_removeId(int var1);

   void fabric_remapId(int var1, int var2);

   void fabric_remapIds(Int2IntMap var1);
}
