package com.noxcrew.noxesium.core.fabric.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBoat.class)
public abstract class BoatCollisionMixin {
   @ModifyReturnValue(method = "canCollideWith", at = @At("RETURN"))
   public boolean checkServerForBoatCollisions(boolean original) {
      return GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.DISABLE_BOAT_COLLISIONS) ? false : original;
   }
}
