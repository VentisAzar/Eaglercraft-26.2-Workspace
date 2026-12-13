package net.caffeinemc.mods.sodium.client.render.chunk.storage;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.minecraft.core.SectionPos;

public interface SectionStorage {
   default RenderSection getCurrent(SectionPos pos) {
      return this.getCurrent(pos.asLong());
   }

   default RenderSection getCurrent(int x, int y, int z) {
      return this.getCurrent(SectionPos.asLong(x, y, z));
   }

   RenderSection getCurrent(long var1);

   RenderSection getConsistent(long var1);

   boolean hasSectionConsistent(long var1);

   void queuePut(long var1, RenderSection var3);

   RenderSection queueRemove(long var1);

   void deleteAll();

   int size();

   void startSafeReadPhase();

   void endSafeReadPhase();

   String getDebugInfo();
}
