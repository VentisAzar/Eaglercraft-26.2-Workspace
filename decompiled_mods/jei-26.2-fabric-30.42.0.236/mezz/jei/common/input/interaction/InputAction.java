package mezz.jei.common.input.interaction;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import mezz.jei.common.input.IMouseOverable;
import mezz.jei.common.input.UserInput;

public record InputAction(Consumer<UserInput> action, Predicate<UserInput> canExecute) implements IInputInteraction {
   public InputAction(Consumer<UserInput> action) {
      this(action, input -> true);
   }

   public static InputAction run(Runnable action) {
      return new InputAction(input -> action.run());
   }

   public InputAction within(IMouseOverable area) {
      return new InputAction(this.action, input -> this.canExecute.test(input) && area.isMouseOver(input.getMouseX(), input.getMouseY()));
   }

   public InputAction when(BooleanSupplier available) {
      return new InputAction(this.action, input -> this.canExecute.test(input) && available.getAsBoolean());
   }

   @Override
   public void complete(UserInput input) {
      if (this.canExecute.test(input)) {
         this.action.accept(input);
      }
   }
}
