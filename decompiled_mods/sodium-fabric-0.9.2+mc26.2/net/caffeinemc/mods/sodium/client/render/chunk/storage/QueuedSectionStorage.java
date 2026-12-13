package net.caffeinemc.mods.sodium.client.render.chunk.storage;

import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.minecraft.core.SectionPos;

public class QueuedSectionStorage implements SectionStorage {
   private final Long2ReferenceMap<RenderSection> sections = new Long2ReferenceOpenHashMap();
   private final Long2ReferenceMap<RenderSection> queuedPuts = new Long2ReferenceOpenHashMap();
   private final LongSet queuedRemovals = new LongOpenHashSet();
   private boolean isQueueing = false;
   private int lastPutQueueSize = 0;
   private int lastRemoveQueueSize = 0;

   @Override
   public RenderSection getCurrent(SectionPos pos) {
      return (RenderSection)this.sections.get(pos.asLong());
   }

   @Override
   public RenderSection getCurrent(int x, int y, int z) {
      return (RenderSection)this.sections.get(SectionPos.asLong(x, y, z));
   }

   @Override
   public RenderSection getCurrent(long key) {
      return (RenderSection)this.sections.get(key);
   }

   @Override
   public RenderSection getConsistent(long key) {
      if (!this.isQueueing) {
         return (RenderSection)this.sections.get(key);
      } else {
         RenderSection queuedPut = (RenderSection)this.queuedPuts.get(key);
         if (queuedPut != null) {
            return queuedPut;
         } else {
            return this.queuedRemovals.contains(key) ? null : (RenderSection)this.sections.get(key);
         }
      }
   }

   @Override
   public boolean hasSectionConsistent(long key) {
      return this.getConsistent(key) != null;
   }

   @Override
   public void queuePut(long key, RenderSection newSection) {
      if (this.isQueueing) {
         this.queuedRemovals.remove(key);
         this.queuedPuts.put(key, newSection);
      } else {
         this.sections.put(key, newSection);
      }
   }

   @Override
   public RenderSection queueRemove(long key) {
      if (this.isQueueing) {
         RenderSection present = (RenderSection)this.sections.get(key);
         if (present != null) {
            this.queuedRemovals.add(key);
         }

         RenderSection removedPut = (RenderSection)this.queuedPuts.remove(key);
         return removedPut != null ? removedPut : present;
      } else {
         return (RenderSection)this.sections.remove(key);
      }
   }

   @Override
   public void deleteAll() {
      ObjectIterator var1 = this.sections.values().iterator();

      while (var1.hasNext()) {
         RenderSection section = (RenderSection)var1.next();
         section.delete();
      }

      var1 = this.queuedPuts.values().iterator();

      while (var1.hasNext()) {
         RenderSection section = (RenderSection)var1.next();
         section.delete();
      }

      this.sections.clear();
      this.queuedPuts.clear();
      this.queuedRemovals.clear();
   }

   @Override
   public int size() {
      return this.sections.size();
   }

   @Override
   public void startSafeReadPhase() {
      this.isQueueing = true;
   }

   @Override
   public void endSafeReadPhase() {
      if (this.isQueueing && (!this.queuedPuts.isEmpty() || !this.queuedRemovals.isEmpty())) {
         this.lastPutQueueSize = this.queuedPuts.size();
         this.lastRemoveQueueSize = this.queuedRemovals.size();
         ObjectIterator<Entry<RenderSection>> putIterator = this.queuedPuts.long2ReferenceEntrySet().iterator();
         LongIterator removeIterator = this.queuedRemovals.longIterator();
         boolean madeChange = true;

         while (madeChange) {
            madeChange = false;
            if (putIterator.hasNext()) {
               Entry<RenderSection> entry = (Entry<RenderSection>)putIterator.next();
               this.sections.put(entry.getLongKey(), (RenderSection)entry.getValue());
               madeChange = true;
            }

            if (removeIterator.hasNext()) {
               this.sections.remove(removeIterator.nextLong());
               madeChange = true;
            }
         }

         this.queuedPuts.clear();
         this.queuedRemovals.clear();
      }

      this.isQueueing = false;
   }

   @Override
   public String getDebugInfo() {
      return String.format("QD: put %03d/del %03d", this.lastPutQueueSize, this.lastRemoveQueueSize);
   }
}
