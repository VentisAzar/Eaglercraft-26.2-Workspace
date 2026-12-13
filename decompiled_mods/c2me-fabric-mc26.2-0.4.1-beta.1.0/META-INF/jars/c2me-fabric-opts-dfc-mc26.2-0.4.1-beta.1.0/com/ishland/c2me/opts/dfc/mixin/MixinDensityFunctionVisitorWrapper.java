package com.ishland.c2me.opts.dfc.mixin;

import com.ishland.c2me.opts.dfc.common.ducks.IBlendingAwareVisitor;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net/minecraft/world/level/levelgen/DensityFunction$1RecursiveVisitor")
public class MixinDensityFunctionVisitorWrapper implements IBlendingAwareVisitor {
   @Shadow
   private Visitor val$visitor;

   @Override
   public boolean c2me$isBlendingEnabled() {
      return this.val$visitor instanceof IBlendingAwareVisitor blendingAwareVisitor ? blendingAwareVisitor.c2me$isBlendingEnabled() : false;
   }
}
