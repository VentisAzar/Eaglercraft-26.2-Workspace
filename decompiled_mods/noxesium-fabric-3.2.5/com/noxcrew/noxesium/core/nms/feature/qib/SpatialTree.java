package com.noxcrew.noxesium.core.nms.feature.qib;

import com.noxcrew.noxesium.api.NoxesiumApi;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.khelekore.prtree.MBRConverter;
import org.khelekore.prtree.PRTree;
import org.khelekore.prtree.SimpleMBR;

public abstract class SpatialTree {
   protected static final int DEFAULT_BRANCHING_FACTOR = 30;
   protected final Map<Integer, AABB> pendingEntities = new ConcurrentHashMap<>();
   protected final Set<Integer> removedEntities = ConcurrentHashMap.newKeySet();
   protected final AtomicBoolean rebuilding = new AtomicBoolean();
   protected final AtomicBoolean pendingRebuild = new AtomicBoolean();
   protected final AtomicReference<Future<?>> rebuildTask = new AtomicReference<>();
   protected final MBRConverter<Entity> converter;
   protected HashSet<Integer> staticEntities = new HashSet<>();
   protected PRTree<Entity> staticModel;

   public SpatialTree(MBRConverter<Entity> converter) {
      this.converter = converter;
      this.staticModel = new PRTree(converter, 30);
   }

   public HashSet<Integer> getStaticEntities() {
      return this.staticEntities;
   }

   public Map<Integer, AABB> getPendingEntities() {
      return this.pendingEntities;
   }

   public Set<Integer> getRemovedEntities() {
      return this.removedEntities;
   }

   @Nullable
   public abstract Entity getEntity(int var1);

   public boolean needsRebuild() {
      return this.pendingRebuild.get();
   }

   protected void mark() {
      this.pendingRebuild.set(true);
      if (this.rebuildTask.get() == null) {
         this.rebuildTask.set(NoxesiumApi.getInstance().getThreadPool().schedule(this::rebuild, 100L, TimeUnit.MILLISECONDS));
      }
   }

   protected void rebuild() {
      if (this.rebuilding.compareAndSet(false, true)) {
         try {
            if (this.pendingRebuild.get()) {
               PRTree<Entity> newModel = new PRTree(this.converter, 30);
               HashSet<Integer> newStaticEntities = new HashSet<>(this.staticEntities);
               HashSet<Integer> addedEntities = new HashSet<>(this.pendingEntities.keySet());
               HashSet<Integer> removingEntities = new HashSet<>(this.removedEntities);
               this.pendingRebuild.set(false);
               newStaticEntities.addAll(addedEntities);
               newStaticEntities.removeAll(removingEntities);
               HashSet<Entity> foundEntities = new HashSet<>();
               Iterator<Integer> iterator = newStaticEntities.iterator();

               while (iterator.hasNext()) {
                  Integer id = iterator.next();
                  Entity entity = this.getEntity(id);
                  if (entity != null && !entity.isRemoved()) {
                     foundEntities.add(entity);
                  } else {
                     iterator.remove();
                  }
               }

               newModel.load(foundEntities);
               this.staticModel = newModel;
               this.staticEntities = newStaticEntities;
               this.pendingEntities.keySet().removeAll(addedEntities);
               this.removedEntities.removeAll(removingEntities);
               return;
            }
         } finally {
            this.rebuilding.set(false);
            this.rebuildTask.set(null);
            if (this.pendingRebuild.get()) {
               this.mark();
            }
         }
      }
   }

   public AABB getHitbox(Entity entity) {
      return entity.getBoundingBox();
   }

   public Set<Entity> findEntities(AABB hitbox) {
      double[] values = new double[]{hitbox.minX, hitbox.maxX, hitbox.minY, hitbox.maxY, hitbox.minZ, hitbox.maxZ};
      SimpleMBR mbr = new SimpleMBR(values);
      HashSet<Entity> collisions = new HashSet<>();
      if (this.removedEntities.isEmpty()) {
         for (Entity entity : this.staticModel.find(mbr)) {
            collisions.add(entity);
         }
      } else {
         for (Entity entity : this.staticModel.find(mbr)) {
            if (!this.removedEntities.contains(entity.getId())) {
               collisions.add(entity);
            }
         }
      }

      for (Entry<Integer, AABB> pair : this.pendingEntities.entrySet()) {
         if (pair.getValue().intersects(hitbox)) {
            Entity entity = this.getEntity(pair.getKey());
            if (entity != null && !entity.isRemoved()) {
               collisions.add(entity);
            }
         }
      }

      return collisions;
   }

   public void update(Interaction entity) {
      if (entity.isRemoved()) {
         this.remove(entity);
      } else {
         if (this.removedEntities.remove(entity.getId()) || !this.staticEntities.contains(entity.getId())) {
            this.pendingEntities.put(entity.getId(), this.getHitbox(entity));
         }

         this.mark();
      }
   }

   public void remove(Interaction entity) {
      if (this.pendingEntities.remove(entity.getId()) != null || this.staticEntities.contains(entity.getId())) {
         this.removedEntities.add(entity.getId());
         this.mark();
      }
   }

   public void clear() {
      this.pendingEntities.clear();
      this.removedEntities.addAll(this.staticEntities);
      this.mark();
   }
}
