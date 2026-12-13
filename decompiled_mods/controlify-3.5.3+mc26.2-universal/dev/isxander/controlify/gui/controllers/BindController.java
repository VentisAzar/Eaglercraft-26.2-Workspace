package dev.isxander.controlify.gui.controllers;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.bindings.input.AxisInput;
import dev.isxander.controlify.bindings.input.ButtonInput;
import dev.isxander.controlify.bindings.input.EmptyInput;
import dev.isxander.controlify.bindings.input.HatInput;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.HatState;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.gui.screen.BindConsumerScreen;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class BindController implements Controller<Input> {
   private final Option<Input> option;
   public final ControllerEntity controller;
   private boolean conflicting;

   public BindController(Option<Input> option, ControllerEntity controller) {
      this.option = option;
      this.controller = controller;
   }

   public Option<Input> option() {
      return this.option;
   }

   public Component formatValue() {
      return Component.empty();
   }

   public void setConflicting(boolean conflicting) {
      this.conflicting = conflicting;
   }

   public boolean getConflicting() {
      return this.conflicting;
   }

   public BindController.BindControllerElement provideWidget(YACLScreen yaclScreen, Dimension<Integer> dimension) {
      return new BindController.BindControllerElement(this, yaclScreen, dimension);
   }

   public static class BindControllerElement extends ControllerWidget<BindController> implements ComponentProcessor {
      public boolean awaitingControllerInput = false;
      private final Component awaitingText = Component.translatable("controlify.gui.bind_input_awaiting").withStyle(ChatFormatting.ITALIC);

      public BindControllerElement(BindController control, YACLScreen screen, Dimension<Integer> dim) {
         super(control, screen, dim);
      }

      protected void extractValueText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         if (this.awaitingControllerInput) {
            graphics.text(
               this.textRenderer,
               this.awaitingText,
               (Integer)this.getDimension().xLimit() - this.textRenderer.width(this.awaitingText) - this.getXPadding(),
               (int)(((Integer)this.getDimension().centerY()).intValue() - 9.0F / 2.0F),
               -1,
               true
            );
         } else {
            Input bind = (Input)((BindController)this.control).option().pendingValue();
            if (EmptyInput.equals(bind)) {
               return;
            }

            Component text = Controlify.instance()
               .inputFontMapper()
               .getComponentFromBind(((BindController)this.control).controller.info().type().namespace(), bind);
            int width = this.textRenderer.width(text);
            graphics.text(
               this.textRenderer,
               text,
               (Integer)this.getDimension().xLimit() - width - 1,
               (int)(((Integer)this.getDimension().centerY()).intValue() - 9.0F / 2.0F + 1.0F),
               -1,
               false
            );
         }
      }

      public boolean keyPressed(KeyEvent keyEvent) {
         if (this.isFocused() && keyEvent.key() == 257) {
            this.openConsumerScreen();
            return true;
         } else {
            return false;
         }
      }

      public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean doubleClick) {
         if (this.getDimension().isPointInside((int)mouseButtonEvent.x(), (int)mouseButtonEvent.y())) {
            this.openConsumerScreen();
            return true;
         } else {
            return false;
         }
      }

      private void openConsumerScreen() {
         this.awaitingControllerInput = true;
         MinecraftUtil.setScreen(new BindConsumerScreen(this::getPressedBind, ((BindController)this.control).option(), this, MinecraftUtil.getScreen()));
      }

      @Override
      public boolean overrideControllerButtons(ScreenProcessor<?> screen, ControllerEntity controller) {
         if (controller != ((BindController)this.control).controller) {
            return true;
         } else if (ControlifyBindings.GUI_PRESS.on(controller).justPressed()) {
            this.openConsumerScreen();
            return true;
         } else {
            return false;
         }
      }

      protected int getHoveredControlWidth() {
         return this.getUnhoveredControlWidth();
      }

      protected int getUnhoveredControlWidth() {
         if (this.awaitingControllerInput) {
            return this.textRenderer.width(this.awaitingText);
         }

         Component text = Controlify.instance()
            .inputFontMapper()
            .getComponentFromBind(
               ((BindController)this.control).controller.info().type().namespace(), (Input)((BindController)this.control).option().pendingValue()
            );
         return this.textRenderer.width(text);
      }

      protected int getValueColor() {
         return ((BindController)this.control).conflicting ? -43691 : super.getValueColor();
      }

      public Optional<Input> getPressedBind() {
         InputComponent input = ((BindController)this.control).controller.input().orElseThrow();
         ControllerStateView state = input.stateNow();
         ControllerStateView prevState = input.stateThen();

         for (Identifier button : state.getButtons()) {
            if (state.isButtonDown(button) && !prevState.isButtonDown(button)) {
               return Optional.of(new ButtonInput(button));
            }
         }

         for (Identifier axis : state.getAxes()) {
            if (state.getAxisState(axis) > 0.5F && prevState.getAxisState(axis) <= 0.5F) {
               return Optional.of(new AxisInput(axis));
            }
         }

         for (Identifier hat : state.getHats()) {
            HatState hatState = state.getHatState(hat);
            if (hatState != HatState.CENTERED && prevState.getHatState(hat) == HatState.CENTERED) {
               return Optional.of(new HatInput(hat, hatState));
            }
         }

         return Optional.empty();
      }
   }
}
