package com.ishland.c2me.notickvd.mixin;

import com.ishland.c2me.base.mixin.access.IChunkLevelManagerDistanceFromNearestPlayerTracker;
import net.minecraft.server.level.DistanceManager.PlayerTicketTracker;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerTicketTracker.class)
public abstract class MixinChunkLevelManagerNearbyChunkTicketUpdater {
   @ModifyVariable(method = "updateViewDistance", at = @At("HEAD"), argsOnly = true)
   private int clampViewDistance(int watchDistance) {
      return Mth.clamp(watchDistance, 0, ((IChunkLevelManagerDistanceFromNearestPlayerTracker)this).getMaxDistance());
   }
}
