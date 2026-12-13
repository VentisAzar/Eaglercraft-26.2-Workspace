package mezz.jei.common.input;

import java.util.Optional;
import mezz.jei.common.input.interaction.IInputInteraction;
import net.minecraft.client.gui.screens.Screen;

public interface IInputTarget {
   Optional<IInputInteraction> beginInput(Screen var1, UserInput var2, IInternalKeyMappings var3);

   default boolean scroll(double mouseX, double mouseY, double scrollX, double scrollY) {
      return false;
   }

   default void resetInput() {
   }
}
