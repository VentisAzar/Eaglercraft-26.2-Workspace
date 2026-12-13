package dev.isxander.controlify.controller.input;

import java.util.Set;
import net.minecraft.resources.Identifier;

public interface ControllerStateView {
   boolean isButtonDown(Identifier button);

   Set<Identifier> getButtons();

   float getAxisState(Identifier axis);

   Set<Identifier> getAxes();

   float getAxisResting(Identifier axis);

   HatState getHatState(Identifier hat);

   Set<Identifier> getHats();

   default boolean isGivingInput() {
      return this.getButtons().stream().anyMatch(this::isButtonDown)
         || this.getAxes().stream().map(this::getAxisState).anyMatch(axis -> Math.abs(axis) > 0.5F)
         || this.getHats().stream().map(this::getHatState).anyMatch(hat -> hat != HatState.CENTERED);
   }
}
