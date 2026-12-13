package dev.tr7zw.entityculling.util;

import dev.tr7zw.entityculling.access.EntityRendererInter;
import dev.tr7zw.transition.mc.GeneralUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NMSCullingHelper {
   private static final Minecraft MC = Minecraft.getInstance();

   public static boolean ignoresCulling(Entity entity) {
      if (entity == GeneralUtil.getPlayer()) {
         return true;
      }

      EntityRenderer<Entity, ?> renderer = MC.getEntityRenderDispatcher().getRenderer(entity);
      return renderer == null ? true : ((EntityRendererInter)renderer).entityCullingIgnoresCulling(entity);
   }

   public static AABB getCullingBox(Entity entity) {
      if (entity instanceof ArmorStand armorStand && armorStand.isMarker()) {
         return EntityTypes.ARMOR_STAND.getDimensions().makeBoundingBox(entity.position());
      } else {
         EntityRenderer<Entity, ?> renderer = MC.getEntityRenderDispatcher().getRenderer(entity);
         return renderer == null ? null : ((EntityRendererInter)renderer).entityCullingGetCullingBox(entity);
      }
   }

   public static Vec3 getRenderOffset(EntityRenderer entityRenderer, Entity entity, float tickDelta) {
      return entityRenderer.getRenderOffset(entityRenderer.createRenderState(entity, tickDelta));
   }
}
