package net.caffeinemc.mods.lithium.common.tracking.entity;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.ArrayList;
import net.caffeinemc.mods.lithium.common.util.tuples.WorldSectionBox;
import net.caffeinemc.mods.lithium.common.world.LithiumData;
import net.caffeinemc.mods.lithium.mixin.util.entity_movement_tracking.PersistentEntitySectionManagerAccessor;
import net.caffeinemc.mods.lithium.mixin.util.entity_movement_tracking.ServerLevelAccessor;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;

public abstract class SectionedEntityMovementTracker<E extends EntityAccess> {
   final WorldSectionBox trackedWorldSections;
   final Object clazz;
   private final int trackedIndex;
   ArrayList<EntitySection<E>> sortedSections;
   boolean[] sectionVisible;
   private int timesRegistered;
   private final ArrayList<EntityMovementTrackerSection> sectionsNotListeningTo;
   private long maxChangeTime;
   private ReferenceOpenHashSet<SectionedEntityMovementListener> sectionedEntityMovementListeners;

   public SectionedEntityMovementTracker(WorldSectionBox interactionChunks, Object entityType) {
      this.clazz = entityType;
      this.trackedWorldSections = interactionChunks;
      this.trackedIndex = MovementTrackerHelper.getTrackerIndex(entityType);
      assert this.trackedIndex != -1;
      this.sectionedEntityMovementListeners = null;
      this.sectionsNotListeningTo = new ArrayList<>();
   }

   @Override
   public int hashCode() {
      return HashCommon.mix(this.trackedWorldSections.hashCode()) ^ HashCommon.mix(this.trackedIndex) ^ this.getClass().hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return obj.getClass() == this.getClass()
         && this.clazz == ((SectionedEntityMovementTracker)obj).clazz
         && this.trackedWorldSections.equals(((SectionedEntityMovementTracker)obj).trackedWorldSections);
   }

   public boolean isUnchangedSince(long lastCheckedTime) {
      if (lastCheckedTime <= this.maxChangeTime) {
         return false;
      } else if (!this.sectionsNotListeningTo.isEmpty()) {
         this.setChanged(this.listenToAllSectionsAndGetMaxChangeTime());
         return lastCheckedTime > this.maxChangeTime;
      } else {
         return true;
      }
   }

   private long listenToAllSectionsAndGetMaxChangeTime() {
      long maxChangeTime = Long.MIN_VALUE;
      ArrayList<EntityMovementTrackerSection> notListeningTo = this.sectionsNotListeningTo;

      for (int i = notListeningTo.size() - 1; i >= 0; i--) {
         EntityMovementTrackerSection entityMovementTrackerSection = notListeningTo.remove(i);
         entityMovementTrackerSection.lithium$listenToMovementOnce(this, this.trackedIndex);
         maxChangeTime = Math.max(maxChangeTime, entityMovementTrackerSection.lithium$getChangeTime(this.trackedIndex));
      }

      return maxChangeTime;
   }

   public void register(ServerLevel world) {
      assert world == this.trackedWorldSections.world();
      if (this.timesRegistered == 0) {
         EntitySectionStorage<E> cache = ((PersistentEntitySectionManagerAccessor)((ServerLevelAccessor)world).getEntityManager()).getCache();
         WorldSectionBox trackedSections = this.trackedWorldSections;
         int size = trackedSections.numSections();
         assert size > 0;
         this.sortedSections = new ArrayList<>(size);
         this.sectionVisible = new boolean[size];

         for (int x = trackedSections.chunkX1(); x < trackedSections.chunkX2(); x++) {
            for (int z = trackedSections.chunkZ1(); z < trackedSections.chunkZ2(); z++) {
               for (int y = trackedSections.chunkY1(); y < trackedSections.chunkY2(); y++) {
                  EntitySection<E> section = cache.getOrCreateSection(SectionPos.asLong(x, y, z));
                  EntityMovementTrackerSection sectionAccess = (EntityMovementTrackerSection)section;
                  this.sortedSections.add(section);
                  sectionAccess.lithium$addListener(this);
               }
            }
         }

         this.setChanged(world.getGameTime());
      }

      this.timesRegistered++;
   }

   public void unRegister(ServerLevel world) {
      assert world == this.trackedWorldSections.world();
      if (--this.timesRegistered <= 0) {
         assert this.timesRegistered == 0;
         EntitySectionStorage<E> cache = ((PersistentEntitySectionManagerAccessor)((ServerLevelAccessor)world).getEntityManager()).getCache();
         ((LithiumData)world).lithium$getData().entityMovementTrackers().deleteCanonical(this);
         ArrayList<EntitySection<E>> sections = this.sortedSections;

         for (int i = sections.size() - 1; i >= 0; i--) {
            EntitySection<E> section = sections.get(i);
            EntityMovementTrackerSection sectionAccess = (EntityMovementTrackerSection)section;
            sectionAccess.lithium$removeListener(cache, this);
            if (!this.sectionsNotListeningTo.remove(section)) {
               ((EntityMovementTrackerSection)section).lithium$removeListenToMovementOnce(this, this.trackedIndex);
            }
         }

         this.setChanged(world.getGameTime());
      }
   }

   public void onSectionEnteredRange(EntityMovementTrackerSection section) {
      this.setChanged(this.trackedWorldSections.world().getGameTime());
      int sectionIndex = this.sortedSections.lastIndexOf(section);
      this.sectionVisible[sectionIndex] = true;
      this.sectionsNotListeningTo.add(section);
      this.notifyAllListeners();
   }

   public void onSectionLeftRange(EntityMovementTrackerSection section) {
      this.setChanged(this.trackedWorldSections.world().getGameTime());
      int sectionIndex = this.sortedSections.lastIndexOf(section);
      this.sectionVisible[sectionIndex] = false;
      if (!this.sectionsNotListeningTo.remove(section)) {
         section.lithium$removeListenToMovementOnce(this, this.trackedIndex);
         this.notifyAllListeners();
      }
   }

   private void setChanged(long atTime) {
      if (atTime > this.maxChangeTime) {
         this.maxChangeTime = atTime;
      }
   }

   public void listenToEntityMovementOnce(SectionedEntityMovementListener listener) {
      if (this.sectionedEntityMovementListeners == null) {
         this.sectionedEntityMovementListeners = new ReferenceOpenHashSet();
      }

      this.sectionedEntityMovementListeners.add(listener);
      if (!this.sectionsNotListeningTo.isEmpty()) {
         this.setChanged(this.listenToAllSectionsAndGetMaxChangeTime());
      }
   }

   public void emitEntityMovement(int classMask, EntityMovementTrackerSection section) {
      if ((classMask & 1 << this.trackedIndex) != 0) {
         this.notifyAllListeners();
         this.sectionsNotListeningTo.add(section);
      }
   }

   private void notifyAllListeners() {
      ReferenceOpenHashSet<SectionedEntityMovementListener> listeners = this.sectionedEntityMovementListeners;
      if (listeners != null && !listeners.isEmpty()) {
         ObjectIterator var2 = listeners.iterator();

         while (var2.hasNext()) {
            SectionedEntityMovementListener listener = (SectionedEntityMovementListener)var2.next();
            listener.lithium$handleEntityMovement(this.clazz);
         }

         listeners.clear();
      }
   }
}
