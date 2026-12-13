package mezz.jei.gui.input;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.config.DebugConfig;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import net.minecraft.client.gui.screens.Screen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class InputCommands {
   private static final Logger LOGGER = LogManager.getLogger();
   private final List<InputCommands.Command> commands = new ArrayList<>();
   private final Predicate<Screen> available;

   public InputCommands() {
      this(screen -> true);
   }

   public InputCommands(Predicate<Screen> available) {
      this.available = available;
   }

   public void add(String name, Predicate<UserInput> matches, BiFunction<Screen, UserInput, Optional<IInputInteraction>> prepare) {
      this.add(InputCommands.Scope.SCREEN, name, matches, prepare);
   }

   public void add(InputCommands.Scope scope, String name, Predicate<UserInput> matches, BiFunction<Screen, UserInput, Optional<IInputInteraction>> prepare) {
      this.commands.add(new InputCommands.Command(scope, name, matches, prepare));
   }

   public void add(String name, IJeiKeyMapping key, BooleanSupplier enabled, Runnable action) {
      this.add(name, input -> input.is(key) && enabled.getAsBoolean(), (screen, input) -> Optional.of(InputAction.run(action).when(enabled)));
   }

   public Optional<IInputInteraction> resolve(Screen screen, UserInput input, boolean hovered) {
      if (!this.available.test(screen)) {
         return Optional.empty();
      }

      for (InputCommands.Command command : this.commands) {
         if ((hovered || command.scope() == InputCommands.Scope.SCREEN) && command.matches().test(input)) {
            Optional<IInputInteraction> action = command.prepare().apply(screen, input);
            if (action.isPresent()) {
               if (DebugConfig.isDebugInputsEnabled()) {
                  LOGGER.debug("JEI command {} ({})", command.name(), command.scope());
               }

               return action;
            }
         }
      }

      return Optional.empty();
   }

   private record Command(
      InputCommands.Scope scope, String name, Predicate<UserInput> matches, BiFunction<Screen, UserInput, Optional<IInputInteraction>> prepare
   ) {
   }

   public enum Scope {
      SCREEN,
      HOVERED;
   }
}
