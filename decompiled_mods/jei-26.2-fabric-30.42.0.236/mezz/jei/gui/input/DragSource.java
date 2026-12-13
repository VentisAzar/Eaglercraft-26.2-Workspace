package mezz.jei.gui.input;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import net.minecraft.client.gui.screens.Screen;

public record DragSource(BooleanSupplier enabled, BiFunction<Screen, UserInput, Optional<IInputInteraction>> start) {
   public Optional<IInputInteraction> begin(Screen screen, UserInput input) {
      return this.enabled.getAsBoolean() ? this.start.apply(screen, input) : Optional.empty();
   }
}
