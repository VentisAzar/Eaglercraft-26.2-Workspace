package dev.isxander.controlify.bindings.input;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.controller.input.ControllerStateView;
import java.util.List;
import net.minecraft.resources.Identifier;

public record AxisInput(Identifier axis) implements Input {
   public static final String INPUT_ID = "axis";
   public static final MapCodec<AxisInput> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Identifier.CODEC.fieldOf("axis").forGetter(AxisInput::axis)).apply(instance, AxisInput::new)
   );

   @Override
   public float state(ControllerStateView state) {
      return state.getAxisState(this.axis);
   }

   @Override
   public List<Identifier> getRelevantInputs() {
      return List.of(this.axis);
   }

   @Override
   public InputType<?> type() {
      return InputType.AXIS;
   }
}
