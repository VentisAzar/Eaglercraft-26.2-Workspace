package dev.isxander.controlify.screenop.compat.vanilla;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.haptic.HapticEffects;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.input.KeyEvent;

public class AbstractButtonComponentProcessor implements ComponentProcessor {
   private final AbstractButton button;

   public AbstractButtonComponentProcessor(AbstractButton button) {
      this.button = button;
   }

   @Override
   public boolean overrideControllerButtons(ScreenProcessor<?> screen, ControllerEntity controller) {
      if (ControlifyBindings.GUI_PRESS.on(controller).guiPressed().get()) {
         controller.hdHaptics().ifPresent(hh -> hh.playHaptic(HapticEffects.NAVIGATE));
         this.button.playDownSound(Minecraft.getInstance().getSoundManager());
         this.button.onPress(new KeyEvent(257, 0, 0));
         return true;
      } else {
         return false;
      }
   }
}
