package net.caffeinemc.mods.lithium.mixin.chunk.no_locking;

import net.minecraft.util.ThreadingDetector;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PalettedContainer.class)
public class PalettedContainerMixin {
   @Shadow
   @Final
   @Mutable
   private ThreadingDetector threadingDetector;

   @Inject(
      method = {
            "<init>(Ljava/lang/Object;Lnet/minecraft/world/level/chunk/Strategy;)V",
            "<init>(Lnet/minecraft/world/level/chunk/PalettedContainer;)V",
            "<init>(Lnet/minecraft/world/level/chunk/Strategy;Lnet/minecraft/world/level/chunk/Configuration;Lnet/minecraft/util/BitStorage;Lnet/minecraft/world/level/chunk/Palette;)V"
      },
      at = @At("RETURN")
   )
   public void removeLockHelper(CallbackInfo ci) {
      this.threadingDetector = null;
   }

   @Overwrite
   public void acquire() {
   }

   @Overwrite
   public void release() {
   }
}
