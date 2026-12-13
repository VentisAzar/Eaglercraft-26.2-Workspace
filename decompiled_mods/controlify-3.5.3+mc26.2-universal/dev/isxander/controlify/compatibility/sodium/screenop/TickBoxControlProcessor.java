package dev.isxander.controlify.compatibility.sodium.screenop;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenProcessor;

public class TickBoxControlProcessor implements ComponentProcessor {
   private final Runnable toggleMethod;

   public TickBoxControlProcessor(Runnable toggleMethod) {
      this.toggleMethod = toggleMethod;
   }

   @Override
   public boolean overrideControllerButtons(ScreenProcessor<?> screen, ControllerEntity controller) {
      if (ControlifyBindings.GUI_PRESS.on(controller).guiPressed().get()) {
         this.toggleMethod.run();
         return true;
      }

      if (!ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).justPressed() && !ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).justPressed()
         )
       {
         return false;
      }

      this.toggleMethod.run();
      return true;
   }
}
