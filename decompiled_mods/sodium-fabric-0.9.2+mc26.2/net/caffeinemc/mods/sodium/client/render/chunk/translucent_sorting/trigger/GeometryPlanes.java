package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.trigger;

import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.quad.TQuad;
import net.minecraft.core.SectionPos;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class GeometryPlanes {
   private NormalPlanes[] alignedPlanes;
   private Object2ReferenceMap<Vector3fc, NormalPlanes> unalignedPlanes;
   private final Vector3f unalignedNormalScratch = new Vector3f();

   public NormalPlanes[] getAligned() {
      return this.alignedPlanes;
   }

   public NormalPlanes[] getAlignedOrCreate() {
      if (this.alignedPlanes == null) {
         this.alignedPlanes = new NormalPlanes[ModelQuadFacing.DIRECTIONS];
      }

      return this.alignedPlanes;
   }

   public Collection<NormalPlanes> getUnaligned() {
      return this.unalignedPlanes == null ? null : this.unalignedPlanes.values();
   }

   public Object2ReferenceMap<Vector3fc, NormalPlanes> getUnalignedOrCreate() {
      if (this.unalignedPlanes == null) {
         this.unalignedPlanes = new Object2ReferenceOpenHashMap();
      }

      return this.unalignedPlanes;
   }

   NormalPlanes getPlanesForNormal(NormalList normalList) {
      Vector3fc normal = normalList.getNormal();
      if (normalList.isAligned()) {
         return this.alignedPlanes == null ? null : this.alignedPlanes[normalList.getAlignedDirection()];
      } else {
         return this.unalignedPlanes == null ? null : (NormalPlanes)this.unalignedPlanes.get(normal);
      }
   }

   public void addAlignedPlane(SectionPos sectionPos, int direction, float distance) {
      NormalPlanes[] alignedDistances = this.getAlignedOrCreate();
      NormalPlanes normalPlanes = alignedDistances[direction];
      if (normalPlanes == null) {
         normalPlanes = new NormalPlanes(sectionPos, direction);
         alignedDistances[direction] = normalPlanes;
      }

      normalPlanes.addPlaneMember(distance);
   }

   public void addDoubleSidedAlignedPlane(SectionPos sectionPos, int axis, float distance) {
      this.addAlignedPlane(sectionPos, axis, distance);
      this.addAlignedPlane(sectionPos, axis + 3, -distance);
   }

   public void addUnalignedPlane(SectionPos sectionPos, Vector3fc normal, float distance) {
      Object2ReferenceMap<Vector3fc, NormalPlanes> unalignedDistances = this.getUnalignedOrCreate();
      Vector3f cleanedNormal = this.cleanNormal(normal);
      NormalPlanes normalPlanes = (NormalPlanes)unalignedDistances.get(cleanedNormal);
      if (normalPlanes == null) {
         normalPlanes = new NormalPlanes(sectionPos, new Vector3f(cleanedNormal));
         unalignedDistances.put(normalPlanes.normal, normalPlanes);
      }

      normalPlanes.addPlaneMember(distance);
   }

   private Vector3f cleanNormal(Vector3fc normal) {
      Vector3f cleanedNormal = this.unalignedNormalScratch.set(normal);
      if (cleanedNormal.x == 0.0F) {
         cleanedNormal.x = 0.0F;
      }

      if (cleanedNormal.y == 0.0F) {
         cleanedNormal.y = 0.0F;
      }

      if (cleanedNormal.z == 0.0F) {
         cleanedNormal.z = 0.0F;
      }

      return cleanedNormal;
   }

   public void addDoubleSidedUnalignedPlane(SectionPos sectionPos, Vector3fc normal, float distance) {
      this.addUnalignedPlane(sectionPos, normal, distance);
      this.addUnalignedPlane(sectionPos, normal.negate(new Vector3f()), -distance);
   }

   public void addQuadPlane(SectionPos sectionPos, TQuad quad) {
      ModelQuadFacing facing = quad.useQuantizedFacing();
      if (facing.isAligned()) {
         this.addAlignedPlane(sectionPos, facing.ordinal(), quad.getQuantizedDotProduct());
      } else {
         this.addUnalignedPlane(sectionPos, quad.getQuantizedNormal(), quad.getQuantizedDotProduct());
      }
   }

   private void prepareAndInsert(Object2ReferenceMap<Vector3fc, float[]> distancesByNormal) {
      if (this.alignedPlanes != null) {
         for (NormalPlanes normalPlanes : this.alignedPlanes) {
            if (normalPlanes != null) {
               normalPlanes.prepareAndInsert(distancesByNormal);
            }
         }
      }

      if (this.unalignedPlanes != null) {
         ObjectIterator var6 = this.unalignedPlanes.values().iterator();

         while (var6.hasNext()) {
            NormalPlanes normalPlanes = (NormalPlanes)var6.next();
            normalPlanes.prepareAndInsert(distancesByNormal);
         }
      }
   }

   public void prepareIntegration() {
      this.prepareAndInsert(null);
   }

   public Object2ReferenceMap<Vector3fc, float[]> prepareAndGetDistances() {
      Object2ReferenceOpenHashMap<Vector3fc, float[]> distancesByNormal = new Object2ReferenceOpenHashMap(10);
      this.prepareAndInsert(distancesByNormal);
      return distancesByNormal;
   }

   public static GeometryPlanes fromQuadLists(SectionPos sectionPos, TQuad[] quads) {
      GeometryPlanes geometryPlanes = new GeometryPlanes();

      for (TQuad quad : quads) {
         geometryPlanes.addQuadPlane(sectionPos, quad);
      }

      return geometryPlanes;
   }
}
