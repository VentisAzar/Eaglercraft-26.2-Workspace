package net.caffeinemc.mods.sodium.mixin.core.gui;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.multiplayer.LevelLoadTracker$WaitingForPlayerChunk")
public class LevelLoadTrackerMixin {
   @Redirect(method = "isReady", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;blockPosition()Lnet/minecraft/core/BlockPos;"))
   private BlockPos redirect$getPlayerBlockPosition(LocalPlayer instance) {
      return BlockPos.containing(instance.getX(), instance.getEyeY(), instance.getZ());
   }
}
