package com.noxcrew.noxesium.core.fabric.feature.qib;

import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public class HitboxHelper {
   public static AABB getBoundingBox(Entity entity, Vec3 position) {
      Vector3fc override = (Vector3fc)entity.noxesium$getComponent(CommonEntityComponentTypes.HITBOX_OVERRIDE);
      if (override != null) {
         float halfX = override.x() / 2.0F;
         float halfZ = override.z() / 2.0F;
         return new AABB(position.x - halfX, position.y, position.z - halfZ, position.x + halfX, position.y + override.y(), position.z + halfZ);
      } else {
         return null;
      }
   }
}
