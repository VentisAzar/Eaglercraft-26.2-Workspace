package dev.isxander.controlify.gui.screen;

import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.gui.controllers.BindController;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class BindConsumerScreen extends Screen implements ScreenProcessorProvider {
   private final BindConsumerScreen.BindConsumer bindConsumer;
   private final Option<Input> option;
   private final Screen backgroundScreen;
   private final BindController.BindControllerElement widgetToFocus;
   private final BindConsumerScreen.ScreenProcessorImpl screenProcessor = new BindConsumerScreen.ScreenProcessorImpl(this);
   private int ticksTillClose;
   private int ticksTillInput;

   public BindConsumerScreen(
      BindConsumerScreen.BindConsumer bindConsumer, Option<Input> option, BindController.BindControllerElement widgetToFocus, Screen backgroundScreen
   ) {
      super(Component.empty());
      this.bindConsumer = bindConsumer;
      this.option = option;
      this.widgetToFocus = widgetToFocus;
      this.backgroundScreen = backgroundScreen;
      this.ticksTillInput = 5;
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      Dimension<Integer> dim = this.widgetToFocus.getDimension();
      this.backgroundScreen.extractRenderStateWithTooltipAndSubtitles(graphics, (Integer)dim.centerX(), (Integer)dim.centerY(), a);
      graphics.nextStratum();
      graphics.fill(0, 0, this.width, (Integer)dim.y() - 1, Integer.MIN_VALUE);
      graphics.fill(0, (Integer)dim.y(), (Integer)dim.x() - 1, this.height, Integer.MIN_VALUE);
      graphics.fill((Integer)dim.xLimit() + 1, (Integer)dim.y() - 1, this.width, this.height, Integer.MIN_VALUE);
      graphics.fill((Integer)dim.x(), (Integer)dim.yLimit() + 1, (Integer)dim.xLimit(), this.height, Integer.MIN_VALUE);
      super.extractRenderState(graphics, mouseX, mouseY, a);
   }

   public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
   }

   public void tick() {
      if (this.ticksTillClose > 0) {
         this.ticksTillClose--;
         if (this.ticksTillClose == 0) {
            this.widgetToFocus.awaitingControllerInput = false;
            MinecraftUtil.forceSetScreen(this.backgroundScreen);
         }
      }

      if (this.ticksTillInput > 0) {
         this.ticksTillInput--;
         if (this.ticksTillInput > 0) {
            return;
         }
      }

      Optional<Input> pressedBind = this.bindConsumer.getPressedBind();
      if (pressedBind.isPresent()) {
         this.option.requestSet(pressedBind.get());
         this.returnToBackground();
      }
   }

   public boolean keyPressed(@NonNull KeyEvent keyEvent) {
      boolean consumed = super.keyPressed(keyEvent);
      if (consumed) {
         return true;
      }

      if (this.ticksTillInput > 0) {
         return false;
      }

      this.returnToBackground();
      return true;
   }

   public boolean mouseClicked(@NonNull MouseButtonEvent mouseButtonEvent, boolean doubleClick) {
      boolean consumed = super.mouseClicked(mouseButtonEvent, doubleClick);
      if (consumed) {
         return true;
      }

      if (this.ticksTillInput > 0) {
         return false;
      }

      this.returnToBackground();
      return true;
   }

   public boolean mouseDragged(@NonNull MouseButtonEvent mouseButtonEvent, double dx, double dy) {
      boolean consumed = super.mouseDragged(mouseButtonEvent, dx, dy);
      if (consumed) {
         return true;
      }

      if (this.ticksTillInput > 0) {
         return false;
      }

      this.returnToBackground();
      return true;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double amount, double d) {
      boolean consumed = super.mouseScrolled(mouseX, mouseY, amount, d);
      if (consumed) {
         return true;
      }

      if (this.ticksTillInput > 0) {
         return false;
      }

      this.returnToBackground();
      return true;
   }

   private void returnToBackground() {
      this.ticksTillClose = 5;
   }

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.screenProcessor;
   }

   public interface BindConsumer {
      Optional<Input> getPressedBind();
   }

   private static class ScreenProcessorImpl extends ScreenProcessor<BindConsumerScreen> {
      public ScreenProcessorImpl(BindConsumerScreen screen) {
         super(screen);
      }

      @Override
      public void onControllerUpdate(ControllerEntity controller) {
      }
   }
}
