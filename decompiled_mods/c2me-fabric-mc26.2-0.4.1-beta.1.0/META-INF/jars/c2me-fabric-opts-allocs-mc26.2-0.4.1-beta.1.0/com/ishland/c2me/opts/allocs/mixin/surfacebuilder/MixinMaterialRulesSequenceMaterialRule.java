package com.ishland.c2me.opts.allocs.mixin.surfacebuilder;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.SurfaceRules.SequenceRule;
import net.minecraft.world.level.levelgen.SurfaceRules.SequenceRuleSource;
import net.minecraft.world.level.levelgen.SurfaceRules.SurfaceRule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SequenceRuleSource.class)
public class MixinMaterialRulesSequenceMaterialRule {
   private static final SurfaceRule EMPTY = new SequenceRule(List.of());
   @Shadow
   @Final
   private List<RuleSource> sequence;
   @Unique
   private RuleSource[] sequenceArray;
   @Unique
   private boolean isSingleOrNoElement;
   @Unique
   private RuleSource firstElement;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo info) {
      this.sequenceArray = this.sequence.toArray(RuleSource[]::new);
      this.isSingleOrNoElement = this.sequenceArray.length <= 1;
      this.firstElement = this.sequenceArray.length == 0 ? null : this.sequenceArray[0];
   }

   @Overwrite
   public SurfaceRule apply(Context materialRuleContext) {
      if (this.isSingleOrNoElement) {
         return this.firstElement != null ? (SurfaceRule)this.firstElement.apply(materialRuleContext) : EMPTY;
      }

      Builder<SurfaceRule> builder = ImmutableList.builderWithExpectedSize(this.sequenceArray.length);

      for (RuleSource materialRule : this.sequenceArray) {
         builder.add((SurfaceRule)materialRule.apply(materialRuleContext));
      }

      return new SequenceRule(builder.build());
   }
}
