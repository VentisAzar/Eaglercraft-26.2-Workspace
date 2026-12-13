package dev.isxander.controlify.contextual;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;

public class CyclicFactDependencyException extends IllegalArgumentException {
   private final List<Identifier> cycle;

   public CyclicFactDependencyException(List<Identifier> cycle) {
      super("Cyclic contextual fact dependency: " + cycle.stream().<CharSequence>map(Identifier::toString).collect(Collectors.joining(" -> ")));
      this.cycle = List.copyOf(cycle);
   }

   public List<Identifier> cycle() {
      return this.cycle;
   }
}
