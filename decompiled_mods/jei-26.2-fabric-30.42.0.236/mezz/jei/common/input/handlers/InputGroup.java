package mezz.jei.common.input.handlers;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import net.minecraft.client.gui.screens.Screen;

public class InputGroup implements IInputTarget {
   private final String name;
   private final List<InputGroup.Child> children;

   public InputGroup(String name) {
      this(name, List.of());
   }

   public InputGroup(String name, InputGroup.Child... children) {
      this.name = name;
      this.children = List.of(children);
   }

   public InputGroup(String name, IInputTarget... children) {
      this(name, List.of(children));
   }

   public InputGroup(String name, List<IInputTarget> children) {
      this.name = name;
      this.children = children.stream().map(child -> new InputGroup.Child(() -> true, child)).toList();
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys) {
      for (InputGroup.Child child : this.children) {
         if (child.visible().getAsBoolean()) {
            Optional<IInputInteraction> interaction = child.target().beginInput(screen, input, keys);
            if (interaction.isPresent()) {
               return interaction;
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public boolean scroll(double mouseX, double mouseY, double scrollX, double scrollY) {
      for (InputGroup.Child child : this.children) {
         if (child.visible().getAsBoolean() && child.target().scroll(mouseX, mouseY, scrollX, scrollY)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void resetInput() {
      this.children.forEach(child -> child.target().resetInput());
   }

   @Override
   public String toString() {
      return this.name + this.children;
   }

   public record Child(BooleanSupplier visible, IInputTarget target) {
   }
}
