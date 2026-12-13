package dev.isxander.controlify.compatibility.yacl.screenop;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.compatibility.yacl.mixins.ControllerWidgetAccessor;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.utils.HoldRepeatHelper;
import dev.isxander.yacl3.gui.controllers.slider.SliderControllerElement;

public class SliderControllerElementComponentProcessor implements ComponentProcessor {
   private final SliderControllerElement slider;
   private final HoldRepeatHelper holdRepeatHelper = new HoldRepeatHelper(15, 3);

   public SliderControllerElementComponentProcessor(SliderControllerElement element) {
      this.slider = element;
   }

   @Override
   public boolean overrideControllerButtons(ScreenProcessor<?> screen, ControllerEntity controller) {
      boolean left = ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).digitalNow();
      boolean leftPrev = ControlifyBindings.GUI_SECONDARY_NAVI_LEFT.on(controller).digitalPrev();
      boolean right = ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).digitalNow();
      boolean rightPrev = ControlifyBindings.GUI_SECONDARY_NAVI_RIGHT.on(controller).digitalPrev();
      if (!((ControllerWidgetAccessor)this.slider).getControl().option().available()) {
         return false;
      }

      boolean repeatEventAvailable = this.holdRepeatHelper.canNavigate();
      if (!left || !repeatEventAvailable && leftPrev) {
         if (!right || !repeatEventAvailable && rightPrev) {
            return false;
         }

         this.slider.incrementValue(1.0);
         if (!rightPrev) {
            this.holdRepeatHelper.reset();
         }
      } else {
         this.slider.incrementValue(-1.0);
         if (!leftPrev) {
            this.holdRepeatHelper.reset();
         }
      }

      this.holdRepeatHelper.onNavigate();
      return true;
   }
}
