package com.noxcrew.noxesium.core.fabric.mixin.feature.debugoptions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumSettingsScreen;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyboardHandler.class)
public abstract class RestrictDebugHotkeysMixin {
   @Final
   @Shadow
   private Minecraft minecraft;
   @Shadow
   private long debugCrashKeyTime;

   @ModifyReturnValue(method = "handleDebugKeys", at = @At("TAIL"))
   public boolean openSettingsMenu(boolean original, @Local(argsOnly = true) KeyEvent event) {
      if (this.debugCrashKeyTime > 0L && this.debugCrashKeyTime < Util.getMillis() - 100L) {
         return original;
      } else if (NoxesiumMod.getInstance().getKeybinds().keyDebugNoxesium.matches(event)) {
         Minecraft.getInstance().gui.setScreen(new NoxesiumSettingsScreen(null));
         return true;
      } else {
         return original;
      }
   }

   @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true)
   private void interceptDebugKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
      List<Integer> restrictedOptions = (List<Integer>)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.RESTRICT_DEBUG_OPTIONS);
      if (restrictedOptions != null && restrictedOptions.contains(event.key())) {
         if (this.minecraft != null) {
            this.minecraft.gui.hud.getChat().addClientSystemMessage(Component.translatable("debug.warning.option.disabled").withStyle(ChatFormatting.RED));
         }

         cir.setReturnValue(true);
      }
   }

   @Inject(method = "handleChunkDebugKeys", at = @At("HEAD"), cancellable = true)
   private void onHandleChunkDebugKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
      List<Integer> restrictedOptions = (List<Integer>)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.RESTRICT_DEBUG_OPTIONS);
      if (restrictedOptions != null && restrictedOptions.contains(event.key())) {
         if (this.minecraft != null) {
            this.minecraft.gui.hud.getChat().addClientSystemMessage(Component.translatable("debug.warning.option.disabled").withStyle(ChatFormatting.RED));
         }

         cir.setReturnValue(true);
      }
   }
}
