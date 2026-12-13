package dev.tr7zw.entityculling.mixin;

import dev.tr7zw.entityculling.access.EntityRendererInter;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> implements EntityRendererInter<T> {
   @Override
   public boolean shadowShouldShowName(T entity) {
      return ((EntityRenderer)this).createRenderState(entity, 0.0F).nameTag != null;
   }

   @Override
   public boolean entityCullingIgnoresCulling(T entity) {
      return !this.affectedByCulling(entity);
   }

   @Override
   public AABB entityCullingGetCullingBox(T entity) {
      return this.getBoundingBoxForCulling(entity);
   }

   @Shadow
   abstract boolean affectedByCulling(T var1);

   @Shadow
   abstract AABB getBoundingBoxForCulling(T var1);
}
