package dev.tr7zw.entityculling.access;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public interface EntityRendererInter<T extends Entity> {
   boolean shadowShouldShowName(T var1);

   boolean entityCullingIgnoresCulling(T var1);

   AABB entityCullingGetCullingBox(T var1);
}
