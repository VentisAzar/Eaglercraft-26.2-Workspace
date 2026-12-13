package dev.isxander.controlify.controller.input;

import java.util.Collection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public final class Inputs {
   private Inputs() {
   }

   public static MutableComponent getInputComponent(Identifier input) {
      return Component.translatable("controlify.input." + input.getNamespace() + "." + input.getPath());
   }

   public static MutableComponent getInputComponentAnd(Collection<Identifier> inputs) {
      if (inputs.isEmpty()) {
         return Component.empty();
      }

      MutableComponent component = inputs.stream().map(Inputs::getInputComponent).reduce(Component.empty(), (a, b) -> a.append(b).append(" + "));
      component.getSiblings().remove(component.getSiblings().size() - 1);
      return component;
   }
}
