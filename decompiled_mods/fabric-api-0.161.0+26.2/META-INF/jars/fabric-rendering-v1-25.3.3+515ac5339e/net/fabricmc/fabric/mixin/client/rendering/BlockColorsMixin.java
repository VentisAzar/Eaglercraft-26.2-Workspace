package net.fabricmc.fabric.mixin.client.rendering;

import net.fabricmc.fabric.impl.client.rendering.BlockColorRegistryImpl;
import net.minecraft.client.color.block.BlockColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockColors.class)
abstract class BlockColorsMixin {
   @Inject(method = "createDefault", at = @At("RETURN"))
   private static void create(CallbackInfoReturnable<BlockColors> ci) {
      BlockColorRegistryImpl.initialize((BlockColors)ci.getReturnValue());
   }
}
