package com.noxcrew.noxesium.core.fabric.mixin.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.noxcrew.noxesium.core.util.OffsetStringFormatter;
import net.minecraft.client.gui.Font.PreparedTextBuilder;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PreparedTextBuilder.class)
public class TextOffsetMixin {
   @Shadow
   float x;

   @WrapOperation(
      method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Font$PreparedTextBuilder;x:F", opcode = 180)
   )
   public float redirectGetX(PreparedTextBuilder instance, Operation<Float> original, @Local(argsOnly = true) Style style) {
      Float offset = OffsetStringFormatter.parseX(style.getInsertion());
      return offset != null ? (Float)original.call(new Object[]{instance}) + offset : (Float)original.call(new Object[]{instance});
   }

   @Inject(method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z", at = @At("TAIL"))
   public void fixXValue(int ignoredX, Style style, BakedGlyph glyph, CallbackInfoReturnable<Boolean> cir) {
      Float offset = OffsetStringFormatter.parseX(style.getInsertion());
      if (offset != null) {
         this.x = this.x - offset;
      }
   }

   @WrapOperation(
      method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Font$PreparedTextBuilder;y:F", opcode = 180)
   )
   public float redirectGetY(PreparedTextBuilder instance, Operation<Float> original, @Local(argsOnly = true) Style style) {
      Float offset = OffsetStringFormatter.parseY(style.getInsertion());
      return offset != null ? (Float)original.call(new Object[]{instance}) + offset : (Float)original.call(new Object[]{instance});
   }
}
