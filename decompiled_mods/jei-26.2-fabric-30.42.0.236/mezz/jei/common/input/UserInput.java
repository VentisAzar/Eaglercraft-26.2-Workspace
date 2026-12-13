package mezz.jei.common.input;

import java.util.Optional;
import java.util.function.Predicate;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.platform.IPlatformInputHelper;
import mezz.jei.common.platform.Services;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public abstract class UserInput implements IJeiUserInput {
   public static UserInput fromVanilla(KeyEvent keyEvent) {
      return new KeyUserInput(keyEvent);
   }

   public static Optional<UserInput> fromVanilla(MouseButtonEvent mouseButtonEvent, boolean doubleClick, InputPhase phase) {
      int mouseButton = mouseButtonEvent.button();
      if (mouseButton < 0) {
         return Optional.empty();
      }

      UserInput userInput = new MouseUserInput(mouseButtonEvent, doubleClick, phase);
      return Optional.of(userInput);
   }

   public abstract double getMouseX();

   public abstract double getMouseY();

   public abstract UserInput withMousePosition(double var1, double var3);

   public abstract InputPhase getPhase();

   public abstract boolean isAllowedChatCharacter();

   @Override
   public final boolean isSimulate() {
      return this.isMouseInput() && this.getPhase() == InputPhase.PRESS;
   }

   @Override
   public final boolean is(IJeiKeyMapping keyMapping) {
      return keyMapping.isActiveAndMatches(this.getKey());
   }

   @Override
   public final boolean is(KeyMapping keyMapping) {
      IPlatformInputHelper inputHelper = Services.PLATFORM.getInputHelper();
      return inputHelper.isActiveAndMatches(keyMapping, this);
   }

   public final boolean isKeyboardInput() {
      return this.getInputWithModifiers() instanceof KeyEvent;
   }

   public final boolean isMouseInput() {
      return this.getInputWithModifiers() instanceof MouseButtonEvent;
   }

   public boolean ifKeyboardEvent(Predicate<KeyEvent> handler) {
      return false;
   }

   public boolean ifMouseEvent(UserInput.IMouseClickable handler) {
      return false;
   }

   @FunctionalInterface
   public interface IMouseClickable {
      boolean mouseClicked(MouseButtonEvent var1, boolean var2);
   }
}
