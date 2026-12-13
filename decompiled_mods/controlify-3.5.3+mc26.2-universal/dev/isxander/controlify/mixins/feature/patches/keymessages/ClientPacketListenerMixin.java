package dev.isxander.controlify.mixins.feature.patches.keymessages;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.font.BindingFontHelper;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
   @ModifyExpressionValue(method = "handleSetEntityPassengersPacket", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyShift", field = "Lnet/minecraft/client/Options;keyShift:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyShift.getTranslatedKeyMessage()")
   private Component useControllerTextForSneakTip(Component original) {
      return ControlifyApi.get()
         .getCurrentController()
         .flatMap(c -> ControlifyApi.get().currentInputMode().isController() ? Optional.of((ControllerEntity)c) : Optional.empty())
         .flatMap(c -> Optional.ofNullable(ControlifyBindings.SNEAK.on(c)))
         .map(InputBinding::inputGlyph)
         .orElse(original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyUp", field = "Lnet/minecraft/client/Options;keyUp:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyUp.getTranslatedKeyMessage()")
   private Component useTutorialUpGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.WALK_FORWARD.bindId(), original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyLeft", field = "Lnet/minecraft/client/Options;keyLeft:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyLeft.getTranslatedKeyMessage()")
   private Component useTutorialLeftGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.WALK_LEFT.bindId(), original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyDown", field = "Lnet/minecraft/client/Options;keyDown:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyDown.getTranslatedKeyMessage()")
   private Component useTutorialDownGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.WALK_BACKWARD.bindId(), original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyRight", field = "Lnet/minecraft/client/Options;keyRight:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyRight.getTranslatedKeyMessage()")
   private Component useTutorialRightGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.WALK_RIGHT.bindId(), original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyJump", field = "Lnet/minecraft/client/Options;keyJump:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyJump.getTranslatedKeyMessage()")
   private Component useTutorialJumpGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.JUMP.bindId(), original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyInventory", field = "Lnet/minecraft/client/Options;keyInventory:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyInventory.getTranslatedKeyMessage()")
   private Component useTutorialInventoryGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.INVENTORY.bindId(), original);
   }

   @ModifyExpressionValue(method = "handleGameEvent", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "keyScreenshot", field = "Lnet/minecraft/client/Options;keyScreenshot:Lnet/minecraft/client/KeyMapping;"),
            @Definition(
               id = "getTranslatedKeyMessage",
               method = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"
            )
      }
   )
   @Expression("?.keyScreenshot.getTranslatedKeyMessage()")
   private Component useTutorialScreenshotGlyph(Component original) {
      return BindingFontHelper.bindingWithActiveFallback(ControlifyBindings.TAKE_SCREENSHOT.bindId(), original);
   }
}
