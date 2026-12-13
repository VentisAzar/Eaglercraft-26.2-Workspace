package dev.isxander.controlify.screenop.keyboard;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.font.BindingFontHelper;
import dev.isxander.controlify.screenop.ComponentProcessor;
import dev.isxander.controlify.screenop.ScreenControllerEventListener;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.HoldRepeatHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.NonNull;

public class KeyWidget extends AbstractWidget implements ComponentProcessor, ScreenControllerEventListener {
   public static final Identifier SPRITE = CUtil.rl("keyboard/key");
   public static final Identifier SPRITE_PRESSED = CUtil.rl("keyboard/key_pressed");
   private final KeyboardWidget keyboard;
   private final KeyboardLayout.Key key;
   private final Component regularLabel;
   private final Component shiftedLabel;
   private final boolean supportsRegular;
   private final boolean supportsShifted;
   private boolean shortcutPressed;
   private final HoldRepeatHelper holdRepeatHelper;
   private boolean buttonPressed;
   private boolean mousePressed;
   private final int renderScale;
   private final int renderWidth;
   private final int renderHeight;

   public KeyWidget(int x, int y, int width, int height, int renderScale, KeyboardLayout.Key key, KeyboardWidget keyboard) {
      super(x, y, width, height, Component.literal("Key"));
      this.keyboard = keyboard;
      this.key = key;
      this.holdRepeatHelper = new HoldRepeatHelper(10, 2);
      this.regularLabel = createLabel(key, false);
      this.shiftedLabel = createLabel(key, true);
      this.supportsRegular = this.supportsAction(false);
      this.supportsShifted = this.supportsAction(true);
      this.renderScale = renderScale;
      this.renderWidth = width / renderScale;
      this.renderHeight = height / renderScale;
   }

   public void extractKeyBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      this.active = this.supportsAction();
      if (!this.isFocused()) {
         this.buttonPressed = false;
      }

      this.doScaledExtraction(graphics, () -> {
         Identifier sprite = this.isVisuallyPressed() ? SPRITE_PRESSED : SPRITE;
         int x = this.getX() + 1;
         int y = this.getY() + 1;
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, this.renderWidth - 2, this.renderHeight - 2);
         if (this.isHoveredOrFocused()) {
            graphics.outline(this.getX() - 1, this.getY() - 1, this.renderWidth + 2, this.renderHeight + 2, -2130706433);
         } else if (!this.shortcutPressed) {
            this.holdRepeatHelper.reset();
         }

         if (!this.active) {
            graphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.renderWidth - 1, this.getY() + this.renderHeight - 1, 805306368);
         }
      });
   }

   public void extractKeyForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float deltaTick) {
      this.doScaledExtraction(
         graphics,
         () -> {
            Component label = this.keyboard.isShifted() ? this.shiftedLabel : this.regularLabel;
            graphics.centeredText(
               Minecraft.getInstance().font,
               label,
               this.getX() + this.renderWidth / 2,
               this.getY() + this.renderHeight / 2 - 4 + (this.isVisuallyPressed() ? 2 : 0),
               -1
            );
         }
      );
   }

   protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
   }

   @Override
   public boolean overrideControllerButtons(ScreenProcessor<?> screen, ControllerEntity controller) {
      InputBinding guiPress = ControlifyBindings.GUI_PRESS.on(controller);
      if (guiPress.justPressed()) {
         this.buttonPressed = true;
      } else if (guiPress.justReleased()) {
         this.buttonPressed = false;
      }

      if (this.buttonPressed && this.holdRepeatHelper.shouldAction(guiPress)) {
         this.onPress();
         this.holdRepeatHelper.onNavigate();
      }

      return false;
   }

   @Override
   public void onControllerInput(ControllerEntity controller) {
      this.key.shortcutBinding().ifPresent(supplier -> {
         InputBinding shortcutBinding = supplier.on(controller);
         this.shortcutPressed = shortcutBinding.digitalNow();
         if (this.holdRepeatHelper.shouldAction(shortcutBinding)) {
            this.onPress();
            this.holdRepeatHelper.onNavigate();
         }
      });
   }

   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean doubleClick) {
      double mouseX = mouseButtonEvent.x();
      double mouseY = mouseButtonEvent.y();
      if (this.isMouseOver(mouseX, mouseY)) {
         this.mousePressed = true;
         this.onPress();
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseReleased(@NonNull MouseButtonEvent mouseButtonEvent) {
      this.mousePressed = false;
      return super.mouseReleased(mouseButtonEvent);
   }

   private void onPress() {
      boolean wasShiftAction;
      KeyboardLayout.KeyFunction keyFunction = this.getKeyFunction();
      InputTarget inputConsumer = this.keyboard.getInputTarget();
      ScreenProcessor.playClackSound();
      wasShiftAction = false;
      label35:
      switch (keyFunction) {
         case KeyboardLayout.KeyFunction.StringFunc stringKey:
            insertText(stringKey.string(), inputConsumer);
            break;
         case KeyboardLayout.KeyFunction.CodeFunc codeKey:
            codeKey.codes().forEach(code -> inputConsumer.acceptKeyCode(code.keycode(), code.scancode(), code.modifier()));
            break;
         case KeyboardLayout.KeyFunction.SpecialFunc specialKey:
            switch (specialKey.action()) {
               case SHIFT:
                  this.toggleShift();
                  wasShiftAction = true;
                  break label35;
               case SHIFT_LOCK:
                  this.toggleShiftLock();
                  wasShiftAction = true;
                  break label35;
               case ENTER:
                  inputConsumer.acceptKeyCode(257, 0, 0);
                  break label35;
               case BACKSPACE:
                  inputConsumer.acceptKeyCode(259, 0, 0);
                  break label35;
               case TAB:
                  inputConsumer.acceptKeyCode(258, 0, 0);
                  break label35;
               case LEFT_ARROW:
                  inputConsumer.acceptKeyCode(263, 0, 0);
                  break label35;
               case RIGHT_ARROW:
                  inputConsumer.acceptKeyCode(262, 0, 0);
                  break label35;
               case UP_ARROW:
                  inputConsumer.acceptKeyCode(265, 0, 0);
                  break label35;
               case DOWN_ARROW:
                  inputConsumer.acceptKeyCode(264, 0, 0);
                  break label35;
               case PASTE:
                  String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard();
                  insertText(clipboard, inputConsumer);
                  break label35;
               case COPY_ALL:
                  inputConsumer.copy();
                  break label35;
               case PREVIOUS_LAYOUT:
                  this.keyboard.getPreviousLayoutId().ifPresent(this::changeLayout);
                  break label35;
               default:
                  CUtil.LOGGER.warn("Unhandled code action: " + specialKey.action());
                  break label35;
            }
         case KeyboardLayout.KeyFunction.ChangeLayoutFunc func:
            this.changeLayout(func.layout());
            break;
         default:
            throw new MatchException(null, null);
      }

      if (!wasShiftAction && this.keyboard.isShifted() && !this.keyboard.isShiftLocked() && this.key.regular() != this.key.shifted()) {
         this.keyboard.setShifted(false);
      }
   }

   protected void toggleShift() {
      if (!this.keyboard.isShiftLocked()) {
         this.keyboard.setShifted(!this.keyboard.isShifted());
      } else {
         this.keyboard.setShifted(false);
         this.keyboard.setShiftLocked(false);
      }
   }

   protected void toggleShiftLock() {
      boolean shiftLocked = !this.keyboard.isShiftLocked();
      this.keyboard.setShiftLocked(shiftLocked);
      this.keyboard.setShifted(shiftLocked);
   }

   public KeyboardLayout.Key getKey() {
      return this.key;
   }

   public KeyboardLayout.KeyFunction getKeyFunction() {
      return this.key.getFunction(this.keyboard.isShifted());
   }

   public boolean isVisuallyPressed() {
      return this.buttonPressed || this.shortcutPressed || this.mousePressed || this.isShiftKeyAndShifting() || this.isShiftLockKeyAndShiftLocked();
   }

   private boolean isShiftKeyAndShifting() {
      return this.keyboard.isShifted()
         && !this.keyboard.isShiftLocked()
         && this.getKeyFunction() instanceof KeyboardLayout.KeyFunction.SpecialFunc(KeyboardLayout.KeyFunction.SpecialFunc.Action action)
         && action == KeyboardLayout.KeyFunction.SpecialFunc.Action.SHIFT;
   }

   private boolean isShiftLockKeyAndShiftLocked() {
      return this.keyboard.isShiftLocked()
         && this.getKeyFunction() instanceof KeyboardLayout.KeyFunction.SpecialFunc(KeyboardLayout.KeyFunction.SpecialFunc.Action action)
         && action == KeyboardLayout.KeyFunction.SpecialFunc.Action.SHIFT_LOCK;
   }

   private boolean supportsAction(boolean shifted) {
      boolean supportsCharInput = this.keyboard.getInputTarget().supportsCharInput();
      boolean supportsKeyCodeInput = this.keyboard.getInputTarget().supportsKeyCodeInput();
      boolean supportsCopying = this.keyboard.getInputTarget().supportsCopying();

      return switch (this.getKey().getFunction(shifted)) {
         case KeyboardLayout.KeyFunction.StringFunc ignored -> supportsCharInput;
         case KeyboardLayout.KeyFunction.CodeFunc ignored -> supportsKeyCodeInput;
         case KeyboardLayout.KeyFunction.SpecialFunc specialFunc -> {
            switch (specialFunc.action()) {
               case SHIFT:
               case SHIFT_LOCK:
               case PREVIOUS_LAYOUT:
                  yield true;
               case ENTER:
               case BACKSPACE:
               case LEFT_ARROW:
               case RIGHT_ARROW:
               case UP_ARROW:
               case DOWN_ARROW:
                  yield supportsKeyCodeInput;
               case TAB:
               case PASTE:
                  yield supportsCharInput;
               case COPY_ALL:
                  yield supportsCopying;
               default:
                  throw new MatchException(null, null);
            }
         }
         case KeyboardLayout.KeyFunction.ChangeLayoutFunc ignored -> true;
         default -> throw new MatchException(null, null);
      };
   }

   private boolean supportsAction() {
      return this.keyboard.isShifted() ? this.supportsShifted : this.supportsRegular;
   }

   private void changeLayout(Identifier layoutId) {
      KeyboardLayoutWithId layoutWithId = Controlify.instance().keyboardLayoutManager().getLayout(layoutId);
      this.keyboard.updateLayout(layoutWithId);
   }

   protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
   }

   private void doScaledExtraction(GuiGraphicsExtractor graphics, Runnable runnable) {
      Matrix3x2fStack pose = graphics.pose().pushMatrix();
      pose.translate(this.getX(), this.getY());
      pose.scale(this.renderScale, this.renderScale);
      pose.translate(-this.getX(), -this.getY());
      runnable.run();
      pose.popMatrix();
   }

   private static void insertText(String text, InputTarget inputConsumer) {
      text.codePoints().forEach(codePoint -> {
         int modCapital = Character.isUpperCase(codePoint) ? 1 : 0;
         int modifiers = modCapital;
         if (Character.isBmpCodePoint(codePoint)) {
            inputConsumer.acceptChar((char)codePoint, modifiers);
         } else if (Character.isValidCodePoint(codePoint)) {
            inputConsumer.acceptChar(Character.highSurrogate(codePoint), modifiers);
            inputConsumer.acceptChar(Character.lowSurrogate(codePoint), modifiers);
         }
      });
   }

   private static Component createLabel(KeyboardLayout.Key key, boolean shift) {
      KeyboardLayout.KeyFunction keyFunction = key.getFunction(shift);
      return key.shortcutBinding()
         .map(b -> BindingFontHelper.binding(b.bindId()))
         .map(glyph -> Component.empty().append(glyph).append(" ").append(keyFunction.displayName()))
         .orElseGet(keyFunction::displayName);
   }
}
