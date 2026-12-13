package dev.isxander.controlify.mixins.feature.screenop.impl.chat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.screenop.compat.vanilla.ChatScreenProcessor;
import dev.isxander.controlify.screenop.keyboard.ChatKeyboardDucky;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.CommandSuggestions.SuggestionsList;
import net.minecraft.client.gui.screens.ChatScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CommandSuggestions.class)
public class CommandSuggestionsMixin implements ChatScreenProcessor.CmdSuggestionsController {
   @Shadow
   @Final
   Minecraft minecraft;
   @Shadow
   @Nullable
   private SuggestionsList/* @Nullable */ suggestions;

   @ModifyExpressionValue(
      method = {"extractUsage", "showSuggestions"},
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/Screen;height:I", opcode = 180)
   )
   private int modifyUsageHeight(int height) {
      return MinecraftUtil.getScreen() instanceof ChatScreen chat ? (int)(height * (1.0F - ChatKeyboardDucky.getKeyboardShiftAmount(chat))) : height;
   }

   @Override
   public boolean controlify$cycle(int amount) {
      if (this.suggestions == null) {
         return false;
      }

      this.suggestions.cycle(amount);
      return true;
   }

   @Override
   public boolean controlify$useSuggestion() {
      if (this.suggestions == null) {
         return false;
      }

      this.suggestions.useSuggestion();
      return true;
   }

   @Override
   public boolean controlify$hasAvailableSuggestions() {
      return this.suggestions != null;
   }
}
