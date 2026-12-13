package dev.isxander.controlify.mixins.feature.screenop.impl.outofgame;

import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ComponentProcessorProvider;
import dev.isxander.controlify.screenop.compat.vanilla.LanguageSelectionListComponentProcessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.minecraft.client.gui.screens.options.LanguageSelectScreen$LanguageSelectionList$Entry")
public class LanguageSelectionListEntryMixin implements ComponentProcessorProvider {
   @Shadow
   @Final
   String code;
   @Unique
   private LanguageSelectionListComponentProcessor controlify$componentProcessor = null;

   @Override
   public ComponentProcessor componentProcessor() {
      if (this.controlify$componentProcessor == null) {
         this.controlify$componentProcessor = new LanguageSelectionListComponentProcessor(this.code);
      }

      return this.controlify$componentProcessor;
   }
}
