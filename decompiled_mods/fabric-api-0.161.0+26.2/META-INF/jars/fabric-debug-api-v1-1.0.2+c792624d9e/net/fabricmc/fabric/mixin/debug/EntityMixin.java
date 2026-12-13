package net.fabricmc.fabric.mixin.debug;

import net.fabricmc.fabric.impl.debug.EntityDebugSubscriptionRegistryImpl;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.debug.DebugValueSource.Registration;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class, Mob.class})
abstract class EntityMixin {
   @Inject(method = "registerDebugValues", at = @At("HEAD"))
   private void addDebugValues(ServerLevel level, Registration registration, CallbackInfo ci) {
      EntityDebugSubscriptionRegistryImpl.addDebugValues(this, registration);
   }
}
