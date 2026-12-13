package dev.isxander.controlify.api.bind;

import dev.isxander.controlify.bindings.BindContext;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.controller.ControllerEntity;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface InputBindingBuilder {
   InputBindingBuilder id(@NotNull Identifier rl);

   InputBindingBuilder id(@NotNull String namespace, @NotNull String path);

   InputBindingBuilder name(@NotNull Component text);

   InputBindingBuilder description(@NotNull Component text);

   InputBindingBuilder category(@NotNull Component text);

   InputBindingBuilder allowedContexts(@NotNull BindContext @Nullable ... contexts);

   InputBindingBuilder addKeyCorrelation(@NotNull KeyMapping keyMapping);

   InputBindingBuilder keyEmulation(@NotNull KeyMapping keyMapping);

   InputBindingBuilder keyEmulation(@NotNull KeyMapping keyMapping, @Nullable Function<ControllerEntity, Boolean> toggleCondition);

   @Deprecated
   InputBindingBuilder defaultInput(@Nullable Input input);

   @Deprecated(forRemoval = true)
   default InputBindingBuilder radialCandidate(@Nullable Identifier icon) {
      return this.radialCandidate(icon != null);
   }

   @Deprecated(forRemoval = true)
   InputBindingBuilder radialCandidate(boolean isCandidate);
}
