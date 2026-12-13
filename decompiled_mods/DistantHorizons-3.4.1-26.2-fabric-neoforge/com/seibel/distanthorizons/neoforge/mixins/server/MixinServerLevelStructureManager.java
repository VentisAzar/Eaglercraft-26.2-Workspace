package com.seibel.distanthorizons.neoforge.mixins.server;

import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.WorldGenStructFeatManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.StructureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class MixinServerLevelStructureManager {
   @Inject(method = "structureManager", at = @At("HEAD"), cancellable = true)
   private void overrideStructureManager(CallbackInfoReturnable<StructureManager> cir) {
      WorldGenStructFeatManager override = WorldGenStructFeatManager.getThreadOverride((ServerLevel)this);
      if (override != null) {
         cir.setReturnValue(override);
      }
   }
}
