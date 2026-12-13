package com.noxcrew.noxesium.core.fabric.mixin.feature.qib;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.core.fabric.feature.qib.QibBehaviorModule;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class SpatialEntityMixin {
   @Shadow
   public abstract AABB getBoundingBox();

   @Inject(method = "setBoundingBox", at = @At("HEAD"))
   public void onUpdateBoundingBox(AABB aABB, CallbackInfo ci) {
      if (this instanceof Interaction interaction
         && interaction.noxesium$hasComponent(CommonEntityComponentTypes.QIB_BEHAVIOR)
         && !aABB.equals(this.getBoundingBox())) {
         NoxesiumApi.getInstance().getFeatureOptional(QibBehaviorModule.class).ifPresent(it -> it.getSpatialTree().update(interaction));
      }
   }

   @Inject(method = "setRemoved", at = @At("RETURN"))
   public void onRemoved(RemovalReason removalReason, CallbackInfo ci) {
      if (this instanceof Interaction interaction && interaction.noxesium$hasComponent(CommonEntityComponentTypes.QIB_BEHAVIOR)) {
         NoxesiumApi.getInstance().getFeatureOptional(QibBehaviorModule.class).ifPresent(it -> it.getSpatialTree().remove(interaction));
      }
   }
}
