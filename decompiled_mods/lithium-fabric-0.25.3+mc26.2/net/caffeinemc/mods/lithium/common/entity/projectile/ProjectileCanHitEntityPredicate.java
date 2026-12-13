package net.caffeinemc.mods.lithium.common.entity.projectile;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;

public record ProjectileCanHitEntityPredicate(Predicate<Entity> originalPredicate) implements Predicate<Entity> {
   public boolean test(Entity entity) {
      return this.originalPredicate.test(entity);
   }
}
