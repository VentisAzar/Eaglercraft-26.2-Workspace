package com.noxcrew.noxesium.core.fabric.mixin.fix;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockStateBase.class)
public abstract class FixMovingPistonFlickeringMixin {
   @Shadow
   public abstract Block getBlock();

   @ModifyReturnValue(method = "isCollisionShapeFullBlock", at = @At("RETURN"))
   private boolean movingPistonsAreNotFullBlocks(boolean original) {
      return this.getBlock() instanceof MovingPistonBlock ? false : original;
   }
}
