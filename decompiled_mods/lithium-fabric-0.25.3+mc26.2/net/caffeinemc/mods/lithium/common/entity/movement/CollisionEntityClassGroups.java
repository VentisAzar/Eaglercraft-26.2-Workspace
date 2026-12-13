package net.caffeinemc.mods.lithium.common.entity.movement;

import java.util.logging.Logger;
import net.caffeinemc.mods.lithium.common.entity.EntityClassGroup;
import net.caffeinemc.mods.lithium.common.reflection.ReflectionUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.vehicle.minecart.Minecart;

public class CollisionEntityClassGroups {
   public static final EntityClassGroup CUSTOM_COLLIDE_LIKE_MINECART_BOAT_WINDCHARGE = new EntityClassGroup(
      (entityClass, var1) -> ReflectionUtil.hasMethodOverride(entityClass, Entity.class, true, "canCollideWith", Entity.class)
   );
   public static final EntityClassGroup BOAT_SHULKER_LIKE_COLLISION;

   static {
      if (!CUSTOM_COLLIDE_LIKE_MINECART_BOAT_WINDCHARGE.contains(Minecart.class, EntityTypes.MINECART)) {
         throw new AssertionError();
      }

      if (CUSTOM_COLLIDE_LIKE_MINECART_BOAT_WINDCHARGE.contains(WindCharge.class, EntityTypes.WIND_CHARGE)
         && CUSTOM_COLLIDE_LIKE_MINECART_BOAT_WINDCHARGE.contains(BreezeWindCharge.class, EntityTypes.BREEZE_WIND_CHARGE)) {
         if (CUSTOM_COLLIDE_LIKE_MINECART_BOAT_WINDCHARGE.contains(Shulker.class, EntityTypes.SHULKER)) {
            Logger.getLogger("Lithium EntityClassGroup")
               .warning("Either Lithium EntityClassGroup is broken or something else gave Shulkers the minecart-like collision behavior.");
         }

         CUSTOM_COLLIDE_LIKE_MINECART_BOAT_WINDCHARGE.clear();
         BOAT_SHULKER_LIKE_COLLISION = new EntityClassGroup(
            (entityClass, var1) -> ReflectionUtil.hasMethodOverride(entityClass, Entity.class, true, "canBeCollidedWith", Entity.class)
         );
         if (!BOAT_SHULKER_LIKE_COLLISION.contains(Shulker.class, EntityTypes.SHULKER)) {
            throw new AssertionError();
         }

         BOAT_SHULKER_LIKE_COLLISION.clear();
      } else {
         throw new AssertionError();
      }
   }
}
