package dev.isxander.controlify.screenop.keyboard;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.utils.MinecraftUtil;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.NonNull;

public class KeyboardOverlayScreen extends Screen {
   private final Screen backgroundScreen;
   private final KeyboardLayoutWithId initialKeyboardLayout;
   private final InputTarget inputTarget;
   private final KeyboardOverlayScreen.KeyboardPositioner keyboardPositioner;
   private KeyboardWidget keyboardWidget;

   public KeyboardOverlayScreen(
      Screen backgroundScreen, KeyboardLayoutWithId initialKeyboardLayout, InputTarget inputTarget, KeyboardOverlayScreen.KeyboardPositioner keyboardPositioner
   ) {
      super(backgroundScreen.getTitle());
      this.backgroundScreen = backgroundScreen;
      this.initialKeyboardLayout = initialKeyboardLayout;
      this.inputTarget = new KeyboardOverlayScreen.WrappedInputTarget(inputTarget);
      this.keyboardPositioner = keyboardPositioner;
   }

   protected void init() {
      KeyboardLayoutWithId layout = this.keyboardWidget != null
         ? Controlify.instance().keyboardLayoutManager().getLayout(this.keyboardWidget.getCurrentLayoutId())
         : this.initialKeyboardLayout;
      ScreenRectangle keyboardRect = this.keyboardPositioner.positionKeyboard(this.width, this.height);
      this.keyboardWidget = (KeyboardWidget)this.addRenderableWidget(
         new KeyboardWidget(keyboardRect.left(), keyboardRect.top(), keyboardRect.width(), keyboardRect.height(), layout, this.inputTarget)
      );
   }

   protected void repositionElements() {
      super.repositionElements();
      this.backgroundScreen.init(this.width, this.height);
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      this.backgroundScreen.extractRenderState(graphics, mouseX, mouseY, a);
      graphics.nextStratum();
      super.extractRenderState(graphics, mouseX, mouseY, a);
   }

   public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      this.backgroundScreen.extractBackground(graphics, mouseX, mouseY, a);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY) ? true : this.backgroundScreen.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   public boolean mouseClicked(@NonNull MouseButtonEvent mouseButtonEvent, boolean doubleClick) {
      if (super.mouseClicked(mouseButtonEvent, doubleClick)) {
         return true;
      } else if (this.backgroundScreen.mouseClicked(mouseButtonEvent, doubleClick)) {
         this.onClose();
         return true;
      } else {
         return false;
      }
   }

   public void tick() {
      this.backgroundScreen.tick();
      super.tick();
   }

   public void onClose() {
      MinecraftUtil.forceSetScreen(this.backgroundScreen);
      Controlify.instance().virtualMouseHandler().onScreenChanged();
   }

   public static KeyboardOverlayScreen.KeyboardPositioner aboveOrBelowWidgetPositioner(
      int desiredKeyboardWidth, int desiredKeyboardHeight, int padding, Supplier<ScreenRectangle> widgetRectSupplier
   ) {
      return (screenWidth, screenHeight) -> {
         ScreenRectangle widgetRect = widgetRectSupplier.get();
         int keyboardWidth = Math.min(desiredKeyboardWidth, screenWidth);
         int keyboardLeft = Math.clamp(widgetRect.getCenterInAxis(ScreenAxis.HORIZONTAL) - keyboardWidth / 2, 0, screenWidth - keyboardWidth);
         int spaceBelow = screenHeight - widgetRect.bottom() - padding;
         int spaceAbove = widgetRect.top() - padding;
         int keyboardHeight;
         boolean above;
         if (spaceBelow >= desiredKeyboardHeight) {
            keyboardHeight = desiredKeyboardHeight;
            above = false;
         } else if (spaceAbove >= desiredKeyboardHeight) {
            keyboardHeight = desiredKeyboardHeight;
            above = true;
         } else if (spaceBelow >= spaceAbove) {
            keyboardHeight = spaceBelow;
            above = false;
         } else {
            keyboardHeight = spaceAbove;
            above = true;
         }

         int keyboardTop = above ? widgetRect.top() - keyboardHeight - padding : widgetRect.bottom() + padding;
         return new ScreenRectangle(keyboardLeft, keyboardTop, keyboardWidth, keyboardHeight);
      };
   }

   @FunctionalInterface
   public interface KeyboardPositioner {
      ScreenRectangle positionKeyboard(int screenWidth, int screenHeight);
   }

   private class WrappedInputTarget extends InputTarget.Delegated {
      public WrappedInputTarget(InputTarget target) {
         super(target);
      }

      @Override
      public boolean acceptKeyCode(int keycode, int scancode, int modifiers) {
         if (keycode != 257 && keycode != 256) {
            return super.acceptKeyCode(keycode, scancode, modifiers);
         }

         KeyboardOverlayScreen.this.onClose();
         return true;
      }
   }
}
