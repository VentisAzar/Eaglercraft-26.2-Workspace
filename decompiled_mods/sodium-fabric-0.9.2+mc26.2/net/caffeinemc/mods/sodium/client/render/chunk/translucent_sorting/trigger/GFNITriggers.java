package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.trigger;

import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.DynamicData;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.data.TranslucentData;
import net.minecraft.core.SectionPos;
import org.joml.Vector3fc;

class GFNITriggers implements SortTriggering.SectionTriggers<DynamicData> {
   private final Object2ReferenceMap<Vector3fc, NormalList> normalLists = new Object2ReferenceOpenHashMap();

   int getUniqueNormalCount() {
      return this.normalLists.size();
   }

   @Override
   public void processTriggers(SortTriggering ts, CameraMovement movement) {
      ObjectIterator var3 = this.normalLists.values().iterator();

      while (var3.hasNext()) {
         NormalList normalList = (NormalList)var3.next();
         normalList.processMovement(ts, movement);
      }
   }

   private void addSectionInNewNormalLists(NormalPlanes normalPlanes) {
      Vector3fc normal = normalPlanes.normal;
      NormalList normalList = (NormalList)this.normalLists.get(normal);
      if (normalList == null) {
         normalList = new NormalList(normal, normalPlanes.alignedDirection);
         this.normalLists.put(normal, normalList);
         normalList.addSection(normalPlanes, normalPlanes.sectionPos.asLong());
      }
   }

   private boolean removeSectionFromList(NormalList normalList, long sectionPos) {
      normalList.removeSection(sectionPos);
      return normalList.isEmpty();
   }

   @Override
   public void removeSection(long sectionPos, TranslucentData data) {
      this.normalLists.values().removeIf(normalList -> this.removeSectionFromList(normalList, sectionPos));
   }

   public void integrateSection(SortTriggering ts, SectionPos pos, GeometryPlanes geometryPlanes, CameraMovement movement) {
      long sectionPos = pos.asLong();
      ObjectIterator<NormalList> iterator = this.normalLists.values().iterator();

      while (iterator.hasNext()) {
         NormalList normalList = (NormalList)iterator.next();
         NormalPlanes normalPlanes = geometryPlanes.getPlanesForNormal(normalList);
         if (normalList.hasSection(sectionPos)) {
            if (normalPlanes == null) {
               if (this.removeSectionFromList(normalList, sectionPos)) {
                  iterator.remove();
               }
            } else {
               normalList.updateSection(normalPlanes, sectionPos);
            }
         } else if (normalPlanes != null) {
            normalList.addSection(normalPlanes, sectionPos);
         }
      }

      NormalPlanes[] aligned = geometryPlanes.getAligned();
      if (aligned != null) {
         for (NormalPlanes normalPlane : aligned) {
            if (normalPlane != null) {
               this.addSectionInNewNormalLists(normalPlane);
            }
         }
      }

      Collection<NormalPlanes> unaligned = geometryPlanes.getUnaligned();
      if (unaligned != null) {
         for (NormalPlanes normalPlane : unaligned) {
            this.addSectionInNewNormalLists(normalPlane);
         }
      }

      if (movement.hasChanged()) {
         ObjectIterator var17 = this.normalLists.values().iterator();

         while (var17.hasNext()) {
            NormalList normalList = (NormalList)var17.next();
            normalList.processCatchup(ts, movement, sectionPos);
         }
      }
   }
}
