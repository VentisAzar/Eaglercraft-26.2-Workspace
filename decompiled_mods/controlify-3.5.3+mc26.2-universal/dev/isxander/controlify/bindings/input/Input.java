package dev.isxander.controlify.bindings.input;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.isxander.controlify.controller.input.ControllerStateView;
import java.util.List;
import net.minecraft.resources.Identifier;

public interface Input {
   MapCodec<Input> MAP_CODEC = InputType.createCodec(InputType.TYPES, InputType::codec, Input::type, "type");
   Codec<Input> CODEC = MAP_CODEC.codec();

   float state(ControllerStateView state);

   List<Identifier> getRelevantInputs();

   InputType<?> type();
}
