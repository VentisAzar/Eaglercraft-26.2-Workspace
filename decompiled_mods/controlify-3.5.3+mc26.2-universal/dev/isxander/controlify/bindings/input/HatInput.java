package dev.isxander.controlify.bindings.input;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.HatState;
import java.util.List;
import net.minecraft.resources.Identifier;

public record HatInput(Identifier hat, HatState targetState) implements Input {
   public static final String INPUT_ID = "hat";
   public static final MapCodec<HatInput> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Identifier.CODEC.fieldOf("hat").forGetter(HatInput::hat), HatState.CODEC.fieldOf("target_state").forGetter(HatInput::targetState)
         )
         .apply(instance, HatInput::new)
   );

   @Override
   public float state(ControllerStateView state) {
      return state.getHatState(this.hat) == this.targetState ? 1.0F : 0.0F;
   }

   @Override
   public List<Identifier> getRelevantInputs() {
      return List.of(this.hat);
   }

   @Override
   public InputType<?> type() {
      return InputType.HAT;
   }
}
