package dev.isxander.controlify.screenop.compat;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.utils.HoldRepeatHelper;

public abstract class AbstractSliderComponentProcessor implements ComponentProcessor {
   private final HoldRepeatHelper holdRepeatHelper = new HoldRepeatHelper(15, 3);

   @Override
   public boolean overrideControllerNavigation(ScreenProcessor<?> screen, ControllerEntity controller) {
      boolean left = ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).digitalNow();
      boolean leftPrev = ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).digitalPrev();
      boolean right = ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).digitalNow();
      boolean rightPrev = ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).digitalPrev();
      boolean repeatEventAvailable = this.holdRepeatHelper.canNavigate();
      if (!left || !repeatEventAvailable && leftPrev) {
         if (!right || !repeatEventAvailable && rightPrev) {
            return false;
         }

         this.incrementSlider(false);
         if (!rightPrev) {
            this.holdRepeatHelper.reset();
         }
      } else {
         this.incrementSlider(true);
         if (!leftPrev) {
            this.holdRepeatHelper.reset();
         }
      }

      this.holdRepeatHelper.onNavigate();
      return true;
   }

   protected abstract void incrementSlider(boolean reverse);
}
