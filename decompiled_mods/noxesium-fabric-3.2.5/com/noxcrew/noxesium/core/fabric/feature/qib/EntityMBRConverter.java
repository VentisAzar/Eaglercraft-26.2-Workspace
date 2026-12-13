package com.noxcrew.noxesium.core.fabric.feature.qib;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.khelekore.prtree.MBRConverter;

public class EntityMBRConverter implements MBRConverter<Entity> {
   public int getDimensions() {
      return 3;
   }

   public double getMin(int i, Entity entity) {
      AABB aabb = entity.getBoundingBox();
      return i == 0 ? aabb.minX : (i == 1 ? aabb.minY : aabb.minZ);
   }

   public double getMax(int i, Entity entity) {
      AABB aabb = entity.getBoundingBox();
      return i == 0 ? aabb.maxX : (i == 1 ? aabb.maxY : aabb.maxZ);
   }
}
