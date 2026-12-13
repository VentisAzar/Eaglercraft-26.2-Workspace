package dev.isxander.controlify.api.bind;

import com.mojang.serialization.Codec;
import dev.isxander.controlify.controller.ControllerEntity;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface InputBindingSupplier {
   Codec<InputBindingSupplier> CODEC = Identifier.CODEC.xmap(bindId -> ControlifyBindApi.get().createSupplier(bindId), InputBindingSupplier::bindId);

   default InputBinding on(@NotNull ControllerEntity controller) {
      return Objects.requireNonNull(
         this.onOrNull(controller),
         () -> "Attempted to fetch "
            + this.bindId()
            + " for controller "
            + controller.uid()
            + " but it did not exist.The binding registry callback may have a filter that did not pass for this controller."
      );
   }

   @Nullable
   InputBinding onOrNull(ControllerEntity controller);

   Identifier bindId();

   Component inputGlyph();
}
