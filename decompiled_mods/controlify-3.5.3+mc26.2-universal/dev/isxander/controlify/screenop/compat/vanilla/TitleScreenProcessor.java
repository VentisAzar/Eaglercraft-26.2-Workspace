package dev.isxander.controlify.screenop.compat.vanilla;

import dev.isxander.controlify.api.buttonguide.ButtonGuideApi;
import dev.isxander.controlify.api.buttonguide.ButtonGuidePredicate;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;

public class TitleScreenProcessor extends ScreenProcessor<TitleScreen> {
   public TitleScreenProcessor(TitleScreen screen) {
      super(screen);
   }

   @Override
   protected void handleButtons(ControllerEntity controller) {
      if (ControlifyBindings.GUI_BACK.on(controller).justPressed()) {
         this.getWidget("menu.quit").ifPresent(widget -> {
            this.screen.setFocused(widget);
            playClackSound();
         });
      }

      super.handleButtons(controller);
      if (ControlifyBindings.GUI_ABSTRACT_ACTION_1.on(controller).justPressed() && this.getWidget("menu.options").isPresent()) {
         MinecraftUtil.setScreen(new OptionsScreen(this.screen, minecraft.options, false));
         playClackSound();
      }
   }

   @Override
   public void onWidgetRebuild() {
      super.onWidgetRebuild();
      this.getWidget("menu.quit")
         .ifPresent(
            widget -> {
               AbstractButton button = (AbstractButton)widget;
               ButtonGuideApi.addGuideToButton(
                  button, () -> button.isFocused() ? ControlifyBindings.GUI_PRESS : ControlifyBindings.GUI_BACK, ButtonGuidePredicate.always()
               );
            }
         );
      this.getWidget("menu.options").ifPresent(widget -> {
         AbstractButton button = (AbstractButton)widget;
         ButtonGuideApi.addGuideToButton(button, ControlifyBindings.GUI_ABSTRACT_ACTION_1, ButtonGuidePredicate.always());
      });
   }
}
