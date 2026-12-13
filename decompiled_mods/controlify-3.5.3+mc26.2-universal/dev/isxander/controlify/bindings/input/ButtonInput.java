package dev.isxander.controlify.bindings.input;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.controller.input.ControllerStateView;
import java.util.List;
import net.minecraft.resources.Identifier;

public record ButtonInput(Identifier button) implements Input {
   public static final String INPUT_ID = "button";
   public static final MapCodec<ButtonInput> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Identifier.CODEC.fieldOf("button").forGetter(ButtonInput::button)).apply(instance, ButtonInput::new)
   );

   @Override
   public float state(ControllerStateView state) {
      return state.isButtonDown(this.button) ? 1.0F : 0.0F;
   }

   @Override
   public List<Identifier> getRelevantInputs() {
      return List.of(this.button);
   }

   @Override
   public InputType<?> type() {
      return InputType.BUTTON;
   }
}
