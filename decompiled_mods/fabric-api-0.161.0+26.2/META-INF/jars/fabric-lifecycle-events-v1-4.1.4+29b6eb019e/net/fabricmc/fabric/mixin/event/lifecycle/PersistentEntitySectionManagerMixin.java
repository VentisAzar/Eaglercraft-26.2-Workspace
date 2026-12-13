package net.fabricmc.fabric.mixin.event.lifecycle;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.impl.event.lifecycle.EntityLoadDataSetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public class PersistentEntitySectionManagerMixin {
   @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
   private <T extends EntityAccess> void beforeAddEntity(T entityAccess, boolean loaded, CallbackInfoReturnable<Boolean> cir) {
      Entity entity = (Entity)entityAccess;
      ((EntityLoadDataSetter)entity).fabric_setLoadedFromDisk(loaded);
      if (!((ServerEntityEvents.AllowLoad)ServerEntityEvents.ALLOW_LOAD.invoker())
         .onAllowLoad(entity, (ServerLevel)entity.level(), entity.spawnReason(), loaded)) {
         cir.cancel();
      }
   }
}
