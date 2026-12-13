package com.ishland.c2me.opts.allocs.mixin.surfacebuilder;

import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SurfaceRules.SequenceRule;
import net.minecraft.world.level.levelgen.SurfaceRules.SurfaceRule;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SequenceRule.class)
public class MixinMaterialRulesSequenceBlockStateRule {
   @Shadow
   @Final
   private List<SurfaceRule> rules;
   @Unique
   private SurfaceRule[] rulesArray;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      this.rulesArray = this.rules.toArray(SurfaceRule[]::new);
   }

   @Overwrite
   @Nullable
   public BlockState tryApply(int i, int j, int k) {
      for (SurfaceRule blockStateRule : this.rulesArray) {
         BlockState blockState = blockStateRule.tryApply(i, j, k);
         if (blockState != null) {
            return blockState;
         }
      }

      return null;
   }
}
