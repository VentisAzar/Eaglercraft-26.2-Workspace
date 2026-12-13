package net.fabricmc.fabric.mixin.event.lifecycle;

import net.fabricmc.fabric.impl.event.lifecycle.EntityLoadDataSetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityType.class)
public class EntityTypeMixin {
   @Inject(
      method = "create(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/EntitySpawnRequest;)Lnet/minecraft/world/entity/Entity;",
      at = @At("RETURN")
   )
   private <T extends Entity> void setSpawnReason(Level level, EntitySpawnRequest request, CallbackInfoReturnable<T> cir) {
      T entity = (T)cir.getReturnValue();
      if (entity != null) {
         ((EntityLoadDataSetter)entity).fabric_setSpawnReason(request.reason());
      }
   }
}
