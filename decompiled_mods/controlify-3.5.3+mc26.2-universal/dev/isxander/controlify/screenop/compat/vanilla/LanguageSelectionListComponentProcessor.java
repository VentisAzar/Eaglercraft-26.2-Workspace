package dev.isxander.controlify.screenop.compat.vanilla;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.mixins.feature.screenop.impl.outofgame.OptionsSubScreenAccessor;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.LanguageManager;

public class LanguageSelectionListComponentProcessor implements ComponentProcessor {
   private final String code;

   public LanguageSelectionListComponentProcessor(String code) {
      this.code = code;
   }

   @Override
   public boolean overrideControllerButtons(ScreenProcessor<?> screen, ControllerEntity controller) {
      if (ControlifyBindings.GUI_PRESS.on(controller).justPressed()) {
         Minecraft minecraft = Minecraft.getInstance();
         LanguageManager languageManager = minecraft.getLanguageManager();
         if (!this.code.equals(languageManager.getSelected())) {
            languageManager.setSelected(this.code);
            minecraft.options.languageCode = this.code;
            minecraft.reloadResourcePacks();
            minecraft.options.save();
         }

         MinecraftUtil.setScreen(((OptionsSubScreenAccessor)screen.screen).controlify$getLastScreen());
         return true;
      } else {
         return false;
      }
   }
}
