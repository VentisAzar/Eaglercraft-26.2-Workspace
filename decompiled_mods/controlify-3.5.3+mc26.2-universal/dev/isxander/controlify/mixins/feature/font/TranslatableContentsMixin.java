package dev.isxander.controlify.mixins.feature.font;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.api.ControlifyApi;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TranslatableContents.class)
public class TranslatableContentsMixin {
   @ModifyExpressionValue(
      method = "decompose",
      at = @At(value = "FIELD", target = "Lnet/minecraft/network/chat/contents/TranslatableContents;key:Ljava/lang/String;", opcode = 180)
   )
   private String replaceControllerActiveKey(String originalKey) {
      if ("controlify.placeholder.controller_active".equals(originalKey)) {
         return ControlifyApi.get().currentInputMode().isController() ? "controlify.placeholder" : originalKey;
      } else {
         return originalKey;
      }
   }
}
