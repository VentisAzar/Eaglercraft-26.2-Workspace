package net.fabricmc.fabric.mixin.dimension;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.impl.dimension.TaggedChoiceExtension;
import net.fabricmc.fabric.impl.dimension.TaggedChoiceTypeExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TaggedChoice.class)
public class TaggedChoiceMixin implements TaggedChoiceExtension {
   @Unique
   boolean failSoft = false;

   @Override
   public void fabric$setFailSoft(boolean cond) {
      this.failSoft = cond;
   }

   @Inject(method = "lambda$apply$0", at = @At("RETURN"))
   private void onApply(Pair key, CallbackInfoReturnable<Type> cir) {
      if (this.failSoft) {
         Type returnValue = (Type)cir.getReturnValue();
         if (returnValue instanceof TaggedChoiceType<?> taggedChoiceType) {
            ((TaggedChoiceTypeExtension)taggedChoiceType).fabric$setFailSoft(true);
         }
      }
   }
}
