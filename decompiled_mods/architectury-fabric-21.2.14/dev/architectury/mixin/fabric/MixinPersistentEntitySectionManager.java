package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.hooks.fabric.PersistentEntitySectionManagerHooks;
import java.lang.ref.WeakReference;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public class MixinPersistentEntitySectionManager<T extends EntityAccess> implements PersistentEntitySectionManagerHooks {
   @Unique
   private WeakReference<ServerLevel> levelRef;

   @Override
   public void architectury_attachLevel(ServerLevel level) {
      this.levelRef = new WeakReference<>(level);
   }

   @Inject(
      method = "addEntity",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;asLong(Lnet/minecraft/core/BlockPos;)J"),
      cancellable = true
   )
   private void addEntity(T entityAccess, boolean bl, CallbackInfoReturnable<Boolean> cir) {
      if (entityAccess instanceof Entity entity && this.levelRef != null) {
         ServerLevel level = this.levelRef.get();
         this.levelRef = null;
         if (level != null && EntityEvent.ADD.invoker().add(entity, level).isFalse()) {
            cir.setReturnValue(false);
         }
      }
   }
}
