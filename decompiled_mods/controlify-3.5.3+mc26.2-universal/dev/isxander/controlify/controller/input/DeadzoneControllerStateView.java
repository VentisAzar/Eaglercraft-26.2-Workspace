package dev.isxander.controlify.controller.input;

import dev.isxander.controlify.utils.ControllerUtils;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.Identifier;

public class DeadzoneControllerStateView implements ControllerStateView {
   private final ControllerStateView view;
   private final InputComponent input;

   public DeadzoneControllerStateView(ControllerStateView view, InputComponent input) {
      this.view = view;
      this.input = input;
   }

   @Override
   public boolean isButtonDown(Identifier button) {
      return this.view.isButtonDown(button);
   }

   @Override
   public Set<Identifier> getButtons() {
      return this.view.getButtons();
   }

   @Override
   public float getAxisState(Identifier axis) {
      float rawAxis = this.view.getAxisState(axis);
      Optional<Identifier> deadzoneId = this.input.getDeadzoneForAxis(axis);
      float deadzone = deadzoneId.<Float>map(id -> this.input.settings().sensitivity.getDeadzone(id)).orElse(0.0F);
      return ControllerUtils.deadzone(rawAxis, deadzone);
   }

   @Override
   public Set<Identifier> getAxes() {
      return this.view.getAxes();
   }

   @Override
   public float getAxisResting(Identifier axis) {
      return this.view.getAxisResting(axis);
   }

   @Override
   public HatState getHatState(Identifier hat) {
      return this.view.getHatState(hat);
   }

   @Override
   public Set<Identifier> getHats() {
      return this.view.getHats();
   }
}
