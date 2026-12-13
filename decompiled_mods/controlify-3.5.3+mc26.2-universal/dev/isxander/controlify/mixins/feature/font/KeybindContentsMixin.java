package dev.isxander.controlify.mixins.feature.font;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.font.BindingFontHelper;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FontDescription.Resource;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeybindContents.class)
public class KeybindContentsMixin {
   @Shadow
   @Final
   private String name;

   @WrapOperation(
      method = "visit(Lnet/minecraft/network/chat/FormattedText$StyledContentConsumer;Lnet/minecraft/network/chat/Style;)Ljava/util/Optional;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/contents/KeybindContents;getNestedComponent()Lnet/minecraft/network/chat/Component;")
   )
   private Component testVisitWithStyle(KeybindContents instance, Operation<Component> original, @Local(argsOnly = true) Style style) {
      boolean var12;
      label26: {
         if (style.getFont() instanceof Resource var6) {
            Resource var10000 = var6;

            try {
               var11 = var10000.id();
            } catch (Throwable var9) {
               throw new MatchException(var9.toString(), var9);
            }

            Identifier var8 = var11;
            Identifier font = var8;
            if (BindingFontHelper.WRAPPER_FONT.equals(font)) {
               var12 = true;
               break label26;
            }
         }

         var12 = false;
      }

      boolean wrapperFont = var12;
      if (wrapperFont) {
         Optional<Component> inputText = ControlifyApi.get()
            .getCurrentController()
            .filter(c -> c.input().isPresent())
            .map(
               c -> Controlify.instance()
                  .inputFontMapper()
                  .getComponentFromBinding(c.info().type().namespace(), c.input().get().getBinding(Identifier.tryParse(this.name)))
            );
         if (inputText.isPresent()) {
            return inputText.get();
         }
      }

      return (Component)original.call(new Object[]{instance});
   }
}
